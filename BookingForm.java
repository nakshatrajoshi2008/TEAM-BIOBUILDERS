package com.healthcare.ui;

import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.DoctorService;
import com.healthcare.service.PatientService;
import com.healthcare.util.Validator;
import java.awt.Component;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** "New appointment": pick a department, doctor, date and one of the free time slots. */
public class BookingForm extends FormPanel {
    private static final int DAYS_AHEAD = 60;
    private static final String ALL = "All departments";

    private final User actor;
    private final AppointmentService appointmentService = new AppointmentService();
    private final List<Doctor> doctors;
    private JComboBox<Patient> patientBox;
    private final JComboBox<String> departmentBox;
    private final JComboBox<Doctor> doctorBox;
    private final JComboBox<LocalDate> dateBox;
    private final JComboBox<LocalTime> timeBox;
    private final JTextField reason;

    public BookingForm(User actor) throws SQLException {
        this.actor = actor;
        doctors = new DoctorService().list(actor).stream().filter(Doctor::isActive)
                .collect(java.util.stream.Collectors.toList());
        if (actor.getRole() == Role.ADMIN) {
            patientBox = combo("Patient", new PatientService().list(actor).stream()
                    .filter(Patient::isActive).toArray(Patient[]::new));
        }
        departmentBox = combo("Department", ALL);
        doctors.stream().map(Doctor::getSpecialization).distinct().sorted().forEach(departmentBox::addItem);
        doctorBox = combo("Doctor", doctors.toArray(new Doctor[0]));
        dateBox = combo("Date");
        for (int day = 0; day < DAYS_AHEAD; day++) {
            dateBox.addItem(LocalDate.now().plusDays(day));
        }
        timeBox = combo("Free time slot");
        reason = text("Reason for visit", "");
        addRow("", Ui.muted("An empty slot list means the doctor has no free time on that date."));

        departmentBox.addActionListener(e -> filterDoctors());
        doctorBox.addActionListener(e -> loadSlots(this));
        dateBox.addActionListener(e -> loadSlots(this));
        loadSlots(null);
    }

    private void filterDoctors() {
        Object department = departmentBox.getSelectedItem();
        doctorBox.removeAllItems();
        doctors.stream()
                .filter(d -> ALL.equals(department) || d.getSpecialization().equals(department))
                .forEach(doctorBox::addItem);
    }

    private void loadSlots(Component parent) {
        timeBox.removeAllItems();
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        LocalDate date = (LocalDate) dateBox.getSelectedItem();
        if (doctor != null && date != null) {
            Ui.attempt(parent, () -> appointmentService.availableSlots(doctor.getDoctorId(), date)
                    .forEach(timeBox::addItem));
        }
    }

    public void save() throws SQLException {
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        Validator.check(doctor != null, "Select a doctor.");
        Patient patient = patientBox == null ? (Patient) actor : (Patient) patientBox.getSelectedItem();
        Validator.check(patient != null, "Select a patient.");
        appointmentService.book(actor, patient.getPatientId(), doctor.getDoctorId(),
                (LocalDate) dateBox.getSelectedItem(), (LocalTime) timeBox.getSelectedItem(),
                reason.getText());
    }

    /** Opens the booking dialog. Returns true if an appointment was saved. */
    public static boolean open(Component parent, User actor) {
        BookingForm[] form = new BookingForm[1];
        if (!Ui.attempt(parent, () -> form[0] = new BookingForm(actor))) {
            return false;
        }
        boolean saved = FormDialog.show(parent, "New appointment", form[0], "Book appointment",
                form[0]::save);
        if (saved) {
            Ui.info(parent, "Appointment booked. It is Pending until it is confirmed.");
        }
        return saved;
    }
}
