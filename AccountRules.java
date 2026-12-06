package com.healthcare.service;

import com.healthcare.dao.UserDAO;
import com.healthcare.model.User;
import com.healthcare.util.PasswordUtil;
import com.healthcare.util.Validator;
import java.sql.SQLException;

/** Validation shared by every kind of account. */
final class AccountRules {
    private static final UserDAO USERS = new UserDAO();

    private AccountRules() { }

    /** Validates and tidies name, email and phone. */
    static void checkContact(User user) throws SQLException {
        user.setFullName(Validator.required(user.getFullName(), "Full name", 100));
        user.setEmail(Validator.email(user.getEmail()));
        user.setPhone(Validator.phone(user.getPhone()));
        Validator.check(!USERS.emailExists(user.getEmail(), user.getUserId()),
                "That email address is already in use.");
    }

    /** Extra checks for a new account. Also stores the password hash on the object. */
    static void prepareNewAccount(User user, String password) throws SQLException {
        user.setUsername(Validator.username(user.getUsername()));
        Validator.check(!USERS.usernameExists(user.getUsername()), "That username is already taken.");
        checkContact(user);
        user.setPasswordHash(PasswordUtil.hash(Validator.password(password)));
    }
}
