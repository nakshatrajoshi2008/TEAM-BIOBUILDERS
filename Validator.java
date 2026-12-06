package com.healthcare.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Reusable input checks. */
public final class Validator {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private Validator() { }

    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new ValidationException(message);
        }
    }

    /** Returns the trimmed text, or fails if it is empty or too long. */
    public static String required(String value, String field, int maxLength) {
        String text = optional(value, field, maxLength);
        check(text != null, field + " is required.");
        return text;
    }

    /** Returns the trimmed text, or null if it is empty. */
    public static String optional(String value, String field, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String text = value.trim();
        check(text.length() <= maxLength, field + " must be at most " + maxLength + " characters.");
        return text;
    }

    public static String username(String value) {
        String text = required(value, "Username", 50).toLowerCase(java.util.Locale.ROOT);
        check(text.matches("[a-z0-9._]{3,50}"),
                "Username needs 3-50 characters: letters, digits, dot or underscore.");
        return text;
    }

    public static String email(String value) {
        String text = required(value, "Email", 120);
        check(text.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"), "Enter a valid email address.");
        return text;
    }

    public static String phone(String value) {
        String text = required(value, "Phone", 20);
        check(text.matches("\\+?[0-9 -]{7,20}"), "Enter a valid phone number (at least 7 digits).");
        return text;
    }

    public static String password(String value) {
        check(value != null && value.length() >= 8 && value.length() <= 100,
                "Password must be 8-100 characters.");
        check(value.matches(".*[A-Za-z].*") && value.matches(".*[0-9].*"),
                "Password needs at least one letter and one digit.");
        return value;
    }

    public static LocalDate parseDate(String value, String field) {
        try {
            return LocalDate.parse(required(value, field, 10), DATE);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " must be a real date in YYYY-MM-DD format.");
        }
    }

    public static LocalTime parseTime(String value, String field) {
        try {
            return LocalTime.parse(required(value, field, 5), TIME);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " must be a time in 24-hour HH:MM format.");
        }
    }
}
