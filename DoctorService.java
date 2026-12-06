package com.healthcare.service;

import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.UserDAO;
import com.healthcare.model.Doctor;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.util.Validator;
import java.sql.SQLException;
import java.util.List;

public class DoctorService {
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final UserDAO userDAO = new UserDAO();

    /** Admins see every doctor. Everyone else sees only active doctors. */
    public List<Doctor> list(User actor) throws SQLException {
        Access.require(actor, Role.values());
        return actor.getRole() == Role.ADMIN ? doctorDAO.findAll() : doctorDAO.findActive();
    }

    public int add(User actor, Doctor doctor, String password) throws SQLException {
        Access.require(actor, Role.ADMIN);
        checkSpecialization(doctor);
        AccountRules.prepareNewAccount(doctor, password);
        return doctorDAO.add(doctor);
    }

    public void update(User actor, Doctor doctor) throws SQLException {
        Access.require(actor, Role.ADMIN);
        checkSpecialization(doctor);
        AccountRules.checkContact(doctor);
        doctorDAO.update(doctor);
    }

    public void delete(User actor, int doctorId) throws SQLException {
        Access.require(actor, Role.ADMIN);
        Doctor doctor = doctorDAO.findById(doctorId);
        Validator.check(doctor != null, "Doctor not found.");
        Validator.check(!doctorDAO.hasHistory(doctorId),
                "This doctor has appointments or medical records, which must be kept. "
                + "Deactivate the account instead.");
        userDAO.delete(doctor.getUserId());
    }

    private void checkSpecialization(Doctor doctor) {
        doctor.setSpecialization(Validator.required(doctor.getSpecialization(), "Specialization", 100));
    }
}
