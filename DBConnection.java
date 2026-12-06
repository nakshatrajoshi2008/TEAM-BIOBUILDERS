package com.healthcare.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens JDBC connections to MySQL.
 * Settings are read from db.properties in the project folder, so that
 * your password never has to be written into the source code.
 */
public class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/healthcare_db?connectTimeout=5000&socketTimeout=30000";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        Properties settings = loadSettings();
        return DriverManager.getConnection(
                settings.getProperty("db.url", DEFAULT_URL),
                settings.getProperty("db.user", "root"),
                settings.getProperty("db.password", ""));
    }

    private static Properties loadSettings() throws SQLException {
        // The file can be changed with -Ddb.config=somefile (the tests use this).
        Path file = Path.of(System.getProperty("db.config", "db.properties"));
        Properties settings = new Properties();
        if (!Files.exists(file)) {
            throw new SQLException("Settings file not found: " + file.toAbsolutePath()
                    + ". Copy db.properties.example to db.properties and set your MySQL password.");
        }
        try (InputStream in = Files.newInputStream(file)) {
            settings.load(in);
        } catch (IOException e) {
            throw new SQLException("Could not read " + file.toAbsolutePath(), e);
        }
        return settings;
    }
}
