package com.healthcare.util;

import java.sql.Connection;

/** Run this class first to check your MySQL settings. */
public class ConnectionTest {
    public static void main(String[] args) {
        try (Connection connection = DBConnection.getConnection()) {
            System.out.println("MySQL connection successful.");
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
