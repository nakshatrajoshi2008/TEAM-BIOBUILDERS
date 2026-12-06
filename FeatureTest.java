package com.healthcare;

import com.healthcare.dao.AppointmentDAO;
import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;
import com.healthcare.model.Doctor;
import com.healthcare.model.DoctorSchedule;
import com.healthcare.model.MedicalRecord;
import com.healthcare.model.Patient;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.AuthService;
import com.healthcare.service.DoctorService;
import com.healthcare.service.MedicalRecordService;
import com.healthcare.service.PatientService;
import com.healthcare.service.ScheduleService;
import com.healthcare.service.StatsService;
import com.healthcare.service.UserService;
import com.healthcare.util.DBConnection;
import com.healthcare.util.ValidationException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Basic feature tests that use a real database. No test library is needed.
 * They CHANGE data, so they only run against a database named healthcare_db_test.
 * Run with: -Ddb.config=db.test.properties   (see README.md)
 */
public class FeatureTest {
    private static final AuthService AUTH = new AuthService();
    private static final DoctorService DOCTORS = new DoctorService();
    private static final PatientService PATIENTS = new PatientService();
    private static final UserService USERS = new UserService();
    private static final AppointmentService APPOINTMENTS = new AppointmentService();
    private static final ScheduleService SCHEDULES = new ScheduleService();
    private static final MedicalRecordService RECORDS = new MedicalRecordService();
    private static final String PASSWORD = "Testing123";

    private static int passed;
    private static int failed;

    // Shared between the tests, which run in order.
    private static User admin;
    private static Doctor doctor;
    private static Doctor otherDoctor;
    private static Patient patient;
    private static Patient otherPatient;
    private static int appointmentId;
    private static int blockId;
    private static int recordId;

    @FunctionalInterface
    private interface Step {
        void run() throws Exception;
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            String url = connection.getMetaData().getURL();
            if (!url.matches(".*healthcare_db_test(\\?.*)?$")) {
                System.out.println("Refusing to run: db.url must point to healthcare_db_test, not " + url);
                System.exit(2);
            }
        }
        String tag = Long.toString(System.currentTimeMillis() % 100_000_000L);
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        test("Admin login with the seeded account", () -> {
            admin = AUTH.login("admin", "Admin@123");
            equal(Role.ADMIN, admin.getRole());
        });
        if (admin == null) {
            System.out.println("Cannot continue without the admin account.");
            System.exit(1);
        }
        test("Seeded doctor and patient logins return the right types", () -> {
            check(AUTH.login("dr.mehta", "Doctor@123") instanceof Doctor);
            check(AUTH.login("riya", "Patient@123") instanceof Patient);
        });
        test("Wrong password, unknown user and blank fields are rejected", () -> {
            rejected(() -> AUTH.login("admin", "wrong-pass1"));
            rejected(() -> AUTH.login("nobody" + tag, PASSWORD));
            rejected(() -> AUTH.login("", ""));
        });
        test("SQL injection text cannot log in", () ->
                rejected(() -> AUTH.login("admin' OR '1'='1", "x")));
        test("Patient registration, then login", () -> {
            PATIENTS.register(newPatient("pa" + tag), PASSWORD);
            patient = (Patient) AUTH.login("pa" + tag, PASSWORD);
            equal("Test Patient", patient.getFullName());
            check(!patient.getPasswordHash().contains(PASSWORD));
            PATIENTS.register(newPatient("pb" + tag), PASSWORD);
            otherPatient = (Patient) AUTH.login("pb" + tag, PASSWORD);
        });
        test("Registration validation: duplicates, weak password, bad email, future birth date", () -> {
            rejected(() -> PATIENTS.register(newPatient("pa" + tag), PASSWORD));
            rejected(() -> PATIENTS.register(newPatient("pc" + tag), "short"));
            Patient badEmail = newPatient("pd" + tag);
            badEmail.setEmail("not-an-email");
            rejected(() -> PATIENTS.register(badEmail, PASSWORD));
            Patient sameEmail = newPatient("pe" + tag);
            sameEmail.setEmail(patient.getEmail());
            rejected(() -> PATIENTS.register(sameEmail, PASSWORD));
            Patient future = newPatient("pf" + tag);
            future.setDateOfBirth(LocalDate.now().plusDays(2));
            rejected(() -> PATIENTS.register(future, PASSWORD));
        });
        test("Admin adds doctors; non-admin cannot", () -> {
            DOCTORS.add(admin, newDoctor("da" + tag), PASSWORD);
            DOCTORS.add(admin, newDoctor("db" + tag), PASSWORD);
            doctor = (Doctor) AUTH.login("da" + tag, PASSWORD);
            otherDoctor = (Doctor) AUTH.login("db" + tag, PASSWORD);
            rejected(() -> DOCTORS.add(patient, newDoctor("dx" + tag), PASSWORD));
        });
        test("Admin updates a doctor", () -> {
            doctor.setSpecialization("Neurology");
            DOCTORS.update(admin, doctor);
            equal("Neurology", ((Doctor) AUTH.login("da" + tag, PASSWORD)).getSpecialization());
        });
        test("Admin deletes a doctor who has no history", () -> {
            int id = DOCTORS.add(admin, newDoctor("dz" + tag), PASSWORD);
            DOCTORS.delete(admin, id);
            rejected(() -> AUTH.login("dz" + tag, PASSWORD));
        });
        test("Admin adds, updates and deletes a patient", () -> {
            int id = PATIENTS.add(admin, newPatient("pz" + tag), PASSWORD);
            Patient temp = (Patient) AUTH.login("pz" + tag, PASSWORD);
            temp.setAddress("Changed by admin");
            PATIENTS.update(admin, temp);
            equal("Changed by admin", PATIENTS.ownProfile(temp).getAddress());
            PATIENTS.delete(admin, id);
            rejected(() -> AUTH.login("pz" + tag, PASSWORD));
        });
        test("Patient updates own profile, but not another patient's", () -> {
            patient.setPhone("9123456780");
            PATIENTS.update(patient, patient);
            equal("9123456780", PATIENTS.ownProfile(patient).getPhone());
            rejected(() -> PATIENTS.update(patient, otherPatient));
        });
        test("Doctor adds availability; overlaps, past dates and bad ranges are rejected", () -> {
            blockId = SCHEDULES.add(doctor, tomorrow, LocalTime.of(9, 0), LocalTime.of(11, 0));
            rejected(() -> SCHEDULES.add(doctor, tomorrow, LocalTime.of(10, 0), LocalTime.of(12, 0)));
            rejected(() -> SCHEDULES.add(doctor, LocalDate.now().minusDays(1),
                    LocalTime.of(9, 0), LocalTime.of(11, 0)));
            rejected(() -> SCHEDULES.add(doctor, tomorrow, LocalTime.of(15, 0), LocalTime.of(14, 0)));
            equal(4, APPOINTMENTS.availableSlots(doctor.getDoctorId(), tomorrow).size());
        });
        test("Closing a block hides its slots; opening restores them", () -> {
            SCHEDULES.setAvailable(doctor, blockId, false);
            equal(0, APPOINTMENTS.availableSlots(doctor.getDoctorId(), tomorrow).size());
            rejected(() -> SCHEDULES.setAvailable(otherDoctor, blockId, true));
            SCHEDULES.setAvailable(doctor, blockId, true);
            equal(4, APPOINTMENTS.availableSlots(doctor.getDoctorId(), tomorrow).size());
        });
        test("Patient books an appointment and can view it", () -> {
            appointmentId = book(patient, patient, tomorrow, LocalTime.of(9, 0));
            equal(1, APPOINTMENTS.list(patient).size());
            equal(AppointmentStatus.PENDING, APPOINTMENTS.list(patient).get(0).getStatus());
            equal(3, APPOINTMENTS.availableSlots(doctor.getDoctorId(), tomorrow).size());
        });
        test("Double booking, off-schedule times and booking for others are rejected", () -> {
            rejected(() -> book(otherPatient, otherPatient, tomorrow, LocalTime.of(9, 0)));
            rejected(() -> book(patient, patient, tomorrow, LocalTime.of(18, 0)));
            rejected(() -> book(patient, otherPatient, tomorrow, LocalTime.of(9, 30)));
        });
        test("Database constraint blocks a duplicate slot even without the service check", () -> {
            try {
                new AppointmentDAO().add(appointment(otherPatient, tomorrow, LocalTime.of(9, 0)));
                throw new AssertionError("duplicate row was accepted");
            } catch (SQLException expected) {
                check(String.valueOf(expected.getSQLState()).startsWith("23"));
            }
        });
        test("Admin books for a patient and views all appointments", () -> {
            book(admin, otherPatient, tomorrow, LocalTime.of(9, 30));
            check(APPOINTMENTS.list(admin).size() >= 2);
        });
        test("Doctor sees own appointments and assigned patients only", () -> {
            equal(2, APPOINTMENTS.list(doctor).size());
            equal(2, PATIENTS.list(doctor).size());
            equal(0, APPOINTMENTS.list(otherDoctor).size());
            equal(0, PATIENTS.list(otherDoctor).size());
        });
        test("Doctor confirms; another doctor and early completion are rejected", () -> {
            rejected(() -> APPOINTMENTS.changeStatus(otherDoctor, appointmentId, AppointmentStatus.CONFIRMED));
            rejected(() -> APPOINTMENTS.changeStatus(patient, appointmentId, AppointmentStatus.CONFIRMED));
            APPOINTMENTS.changeStatus(doctor, appointmentId, AppointmentStatus.CONFIRMED);
            rejected(() -> APPOINTMENTS.changeStatus(doctor, appointmentId, AppointmentStatus.COMPLETED));
        });
        test("Doctor completes a past appointment, which is then final", () -> {
            int past = new AppointmentDAO().add(
                    appointment(patient, LocalDate.now().minusDays(2), LocalTime.of(9, 0)));
            APPOINTMENTS.changeStatus(admin, past, AppointmentStatus.CANCELLED);
            rejected(() -> APPOINTMENTS.changeStatus(doctor, past, AppointmentStatus.CONFIRMED));
            int second = new AppointmentDAO().add(
                    appointment(patient, LocalDate.now().minusDays(3), LocalTime.of(9, 0)));
            rejected(() -> APPOINTMENTS.cancel(patient, second));
            rejected(() -> APPOINTMENTS.changeStatus(doctor, second, AppointmentStatus.CONFIRMED));
            new AppointmentDAO().changeStatus(second, AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED);
            APPOINTMENTS.changeStatus(doctor, second, AppointmentStatus.COMPLETED);
            rejected(() -> APPOINTMENTS.cancel(admin, second));
        });
        test("A block with appointments cannot be deleted", () ->
                rejected(() -> SCHEDULES.delete(doctor, blockId)));
        test("An unused block can be deleted", () -> {
            int id = SCHEDULES.add(doctor, tomorrow.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0));
            SCHEDULES.delete(doctor, id);
            check(SCHEDULES.upcoming(doctor).stream().noneMatch((DoctorSchedule s) -> s.getScheduleId() == id));
        });
        test("Users with upcoming appointments cannot be deactivated", () -> {
            rejected(() -> USERS.setActive(admin, patient.getUserId(), false));
            rejected(() -> USERS.setActive(admin, doctor.getUserId(), false));
        });
        test("Patient cancels own appointment; the slot becomes free and can be rebooked", () -> {
            rejected(() -> APPOINTMENTS.cancel(otherPatient, appointmentId));
            APPOINTMENTS.cancel(patient, appointmentId);
            check(APPOINTMENTS.availableSlots(doctor.getDoctorId(), tomorrow).contains(LocalTime.of(9, 0)));
            int again = book(patient, patient, tomorrow, LocalTime.of(9, 0));
            APPOINTMENTS.cancel(patient, again);
        });
        test("Doctor adds, reads and updates a medical record", () -> {
            MedicalRecord record = new MedicalRecord();
            record.setPatientId(patient.getPatientId());
            record.setDiagnosis("Test diagnosis, with 'quotes'");
            recordId = RECORDS.add(doctor, record);
            record.setRecordId(recordId);
            record.setPrescription("Test prescription");
            RECORDS.update(doctor, record);
            equal("Test prescription", RECORDS.patientHistory(doctor, patient.getPatientId())
                    .get(0).getPrescription());
        });
        test("Medical record access rules", () -> {
            equal(1, RECORDS.list(patient).size());
            equal(0, RECORDS.list(otherPatient).size());
            check(RECORDS.list(admin).size() >= 1);
            rejected(() -> RECORDS.delete(otherDoctor, recordId));
            rejected(() -> RECORDS.delete(patient, recordId));
            rejected(() -> RECORDS.patientHistory(otherDoctor, patient.getPatientId()));
            MedicalRecord blank = new MedicalRecord();
            blank.setPatientId(patient.getPatientId());
            rejected(() -> RECORDS.add(doctor, blank));
        });
        test("Doctor deletes own medical record", () -> {
            RECORDS.delete(doctor, recordId);
            equal(0, RECORDS.list(patient).size());
        });
        test("Doctor and patient with history cannot be deleted", () -> {
            rejected(() -> DOCTORS.delete(admin, doctor.getDoctorId()));
            rejected(() -> PATIENTS.delete(admin, patient.getPatientId()));
        });
        test("Admin manages users: deactivate, activate, reset password", () -> {
            USERS.setActive(admin, otherDoctor.getUserId(), false);
            rejected(() -> AUTH.login("db" + tag, PASSWORD));
            check(DOCTORS.list(patient).stream().noneMatch(d -> d.getUserId() == otherDoctor.getUserId()));
            USERS.setActive(admin, otherDoctor.getUserId(), true);
            USERS.resetPassword(admin, otherDoctor.getUserId(), "Changed456");
            AUTH.login("db" + tag, "Changed456");
            rejected(() -> USERS.setActive(admin, admin.getUserId(), false));
            rejected(() -> USERS.list(doctor));
        });
        test("Admin adds and deletes another administrator", () -> {
            User extra = new User();
            extra.setUsername("ad" + tag);
            extra.setFullName("Second Admin");
            extra.setEmail("ad" + tag + "@example.com");
            extra.setPhone("9000011111");
            int id = USERS.addAdmin(admin, extra, PASSWORD);
            equal(Role.ADMIN, AUTH.login("ad" + tag, PASSWORD).getRole());
            USERS.deleteAdmin(admin, id);
            rejected(() -> AUTH.login("ad" + tag, PASSWORD));
        });
        test("User changes own password", () -> {
            rejected(() -> AUTH.changePassword(patient, "wrong-old1", "NewPass789"));
            AUTH.changePassword(patient, PASSWORD, "NewPass789");
            AUTH.login("pa" + tag, "NewPass789");
        });
        test("Dashboard statistics load for all three roles", () -> {
            StatsService stats = new StatsService();
            for (User user : new User[] {admin, doctor, patient}) {
                equal(4, stats.load(user).getStats().size());
            }
        });

        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void test(String name, Step step) {
        try {
            step.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Exception | AssertionError e) {
            failed++;
            System.out.println("FAIL  " + name + "  ->  " + e);
        }
    }

    private static void check(boolean condition) {
        if (!condition) {
            throw new AssertionError("condition was false");
        }
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    /** Passes only if the step is refused by a validation rule. */
    private static void rejected(Step step) throws Exception {
        try {
            step.run();
        } catch (ValidationException expected) {
            return;
        }
        throw new AssertionError("the action should have been rejected");
    }

    private static Patient newPatient(String username) {
        Patient p = new Patient();
        p.setUsername(username);
        p.setFullName("Test Patient");
        p.setEmail(username + "@example.com");
        p.setPhone("9876543210");
        p.setDateOfBirth(LocalDate.of(1995, 5, 20));
        p.setGender("Other");
        return p;
    }

    private static Doctor newDoctor(String username) {
        Doctor d = new Doctor();
        d.setUsername(username);
        d.setFullName("Dr. Test");
        d.setEmail(username + "@example.com");
        d.setPhone("9876500000");
        d.setSpecialization("General");
        return d;
    }

    private static int book(User actor, Patient who, LocalDate date, LocalTime time) throws SQLException {
        return APPOINTMENTS.book(actor, who.getPatientId(), doctor.getDoctorId(), date, time, "Test visit");
    }

    /** Builds a row directly, for cases the booking rules do not allow (such as past dates). */
    private static Appointment appointment(Patient who, LocalDate date, LocalTime time) {
        Appointment a = new Appointment();
        a.setPatientId(who.getPatientId());
        a.setDoctorId(doctor.getDoctorId());
        a.setDate(date);
        a.setTime(time);
        a.setReason("Direct test row");
        return a;
    }
}
