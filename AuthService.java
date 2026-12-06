package com.healthcare.service;

import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.PatientDAO;
import com.healthcare.dao.UserDAO;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.util.PasswordUtil;
import com.healthcare.util.ValidationException;
import com.healthcare.util.Validator;
import java.sql.SQLException;
import java.util.Locale;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final PatientDAO patientDAO = new PatientDAO();

    /** Returns a User, Doctor or Patient object depending on the account's role. */
    public User login(String username, String password) throws SQLException {
        String name = Validator.required(username, "Username", 50).toLowerCase(Locale.ROOT);
        Validator.check(password != null && !password.isEmpty(), "Password is required.");
        User user = userDAO.findByUsername(name);
        if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
            // One message for both cases, so that usernames cannot be guessed.
            throw new ValidationException("Wrong username or password.");
        }
        Validator.check(user.isActive(), "This account is deactivated. Contact the administrator.");
        User profile = user;
        if (user.getRole() == Role.DOCTOR) {
            profile = doctorDAO.findByUserId(user.getUserId());
        } else if (user.getRole() == Role.PATIENT) {
            profile = patientDAO.findByUserId(user.getUserId());
        }
        Validator.check(profile != null, "This account has no profile. Contact the administrator.");
        return profile;
    }

    public void changePassword(User actor, String oldPassword, String newPassword) throws SQLException {
        User stored = userDAO.findById(actor.getUserId());
        Validator.check(stored != null && oldPassword != null
                && PasswordUtil.matches(oldPassword, stored.getPasswordHash()),
                "Current password is not correct.");
        userDAO.setPassword(actor.getUserId(), PasswordUtil.hash(Validator.password(newPassword)));
    }
}
