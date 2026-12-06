package com.healthcare.service;

import com.healthcare.dao.AppointmentDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.PatientDAO;
import com.healthcare.dao.UserDAO;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.util.PasswordUtil;
import com.healthcare.util.Validator;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** "Manage system users": admin-only account operations. */
public class UserService {
    private final UserDAO userDAO = new UserDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    public List<User> list(User actor) throws SQLException {
        Access.require(actor, Role.ADMIN);
        return userDAO.findAll();
    }

    public int addAdmin(User actor, User admin, String password) throws SQLException {
        Access.require(actor, Role.ADMIN);
        admin.setRole(Role.ADMIN);
        AccountRules.prepareNewAccount(admin, password);
        return userDAO.add(admin);
    }

    public void setActive(User actor, int userId, boolean active) throws SQLException {
        Access.require(actor, Role.ADMIN);
        User target = find(userId);
        if (!active) {
            // Since you cannot deactivate yourself, one active admin always remains.
            Validator.check(userId != actor.getUserId(), "You cannot deactivate your own account.");
            Validator.check(upcomingAppointments(target) == 0,
                    "This user still has upcoming appointments. Cancel them first.");
        }
        userDAO.setActive(userId, active);
    }

    public void resetPassword(User actor, int userId, String newPassword) throws SQLException {
        Access.require(actor, Role.ADMIN);
        find(userId);
        userDAO.setPassword(userId, PasswordUtil.hash(Validator.password(newPassword)));
    }

    /** Only admin accounts are deleted here. Doctors and patients have their own screens. */
    public void deleteAdmin(User actor, int userId) throws SQLException {
        Access.require(actor, Role.ADMIN);
        User target = find(userId);
        Validator.check(target.getRole() == Role.ADMIN,
                "Delete doctors and patients from the Doctors or Patients page.");
        Validator.check(userId != actor.getUserId(), "You cannot delete your own account.");
        userDAO.delete(userId);
    }

    private User find(int userId) throws SQLException {
        User user = userDAO.findById(userId);
        Validator.check(user != null, "User not found.");
        return user;
    }

    private int upcomingAppointments(User user) throws SQLException {
        if (user.getRole() == Role.DOCTOR) {
            return appointmentDAO.countUpcomingForDoctor(
                    doctorDAO.findByUserId(user.getUserId()).getDoctorId(), LocalDateTime.now());
        }
        if (user.getRole() == Role.PATIENT) {
            return appointmentDAO.countUpcomingForPatient(
                    patientDAO.findByUserId(user.getUserId()).getPatientId(), LocalDateTime.now());
        }
        return 0;
    }
}
