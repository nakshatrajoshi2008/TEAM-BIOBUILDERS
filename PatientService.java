package com.healthcare.service;

import com.healthcare.dao.PatientDAO;
import com.healthcare.dao.UserDAO;
import com.healthcare.model.Patient;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.util.Validator;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PatientService {
    private final PatientDAO patientDAO = new PatientDAO();
    private final UserDAO userDAO = new UserDAO();

    /** Self-registration from the login screen (no user is logged in yet). */
    public int register(Patient patient, String password) throws SQLException {
        patient.setRole(Role.PATIENT);
        checkDetails(patient);
        AccountRules.prepareNewAccount(patient, password);
        return patientDAO.add(patient);
    }

    /** Admins see all patients. Doctors see only the patients assigned to them. */
    public List<Patient> list(User actor) throws SQLException {
        Access.require(actor, Role.ADMIN, Role.DOCTOR);
        return actor.getRole() == Role.ADMIN
                ? patientDAO.findAll()
                : patientDAO.findAssignedToDoctor(Access.doctorId(actor));
    }

    public int add(User actor, Patient patient, String password) throws SQLException {
        Access.require(actor, Role.ADMIN);
        return register(patient, password);
    }

    /** An admin may edit any patient; a patient may edit only their own profile. */
    public void update(User actor, Patient patient) throws SQLException {
        Access.require(actor, Role.ADMIN, Role.PATIENT);
        Patient stored = patientDAO.findById(patient.getPatientId());
        Validator.check(stored != null, "Patient not found.");
        if (actor.getRole() == Role.PATIENT) {
            Validator.check(stored.getUserId() == actor.getUserId(), "You can edit only your own profile.");
        }
        patient.setUserId(stored.getUserId());
        checkDetails(patient);
        AccountRules.checkContact(patient);
        patientDAO.update(patient);
    }

    /** Reads a fresh copy of the logged-in patient's own profile. */
    public Patient ownProfile(User actor) throws SQLException {
        return patientDAO.findById(Access.patientId(actor));
    }

    public void delete(User actor, int patientId) throws SQLException {
        Access.require(actor, Role.ADMIN);
        Patient patient = patientDAO.findById(patientId);
        Validator.check(patient != null, "Patient not found.");
        Validator.check(!patientDAO.hasHistory(patientId),
                "This patient has appointments or medical records, which must be kept. "
                + "Deactivate the account instead.");
        userDAO.delete(patient.getUserId());
    }

    private void checkDetails(Patient patient) {
        LocalDate birth = patient.getDateOfBirth();
        Validator.check(birth != null, "Date of birth is required.");
        Validator.check(!birth.isAfter(LocalDate.now()) && birth.isAfter(LocalDate.now().minusYears(130)),
                "Enter a realistic date of birth that is not in the future.");
        Validator.check(patient.getGender() != null && patient.getGender().matches("Female|Male|Other"),
                "Select a gender.");
        patient.setBloodGroup(Validator.optional(patient.getBloodGroup(), "Blood group", 5));
        patient.setAddress(Validator.optional(patient.getAddress(), "Address", 255));
    }
}
