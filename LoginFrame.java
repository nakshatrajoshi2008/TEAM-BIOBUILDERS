package com.healthcare.ui;

import com.healthcare.model.User;
import com.healthcare.service.AuthService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Font;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);

    public LoginFrame() {
        super("Online Healthcare Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(brandPanel());
        add(formPanel());
    }

    private JPanel brandPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BLUE);
        JPanel text = Ui.transparent(new GridLayout(0, 1, 0, 10));
        text.add(Ui.label("+ CarePoint", Font.BOLD, 34, Color.WHITE));
        text.add(Ui.label("Online Healthcare Management System", Font.BOLD, 16, Color.WHITE));
        text.add(Ui.label("Appointments, doctors, patients and records", Font.PLAIN, 13, Color.WHITE));
        text.add(Ui.label("Academic project. Not for real patient data.", Font.PLAIN, 11, Color.WHITE));
        panel.add(text);
        return panel;
    }

    private JPanel formPanel() {
        Ui.styleField(username);
        Ui.styleField(password);
        JButton login = Ui.primaryButton("Login");
        login.addActionListener(e -> login());
        JButton register = Ui.button("New patient? Register");
        register.addActionListener(e -> new RegisterFrame(this).setVisible(true));
        getRootPane().setDefaultButton(login);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        panel.add(Ui.title("Sign in"), c);
        panel.add(Ui.muted("Use your username and password."), c);
        c.insets = new Insets(18, 0, 4, 0);
        panel.add(Ui.label("Username", Font.BOLD, 12, Theme.INK), c);
        c.insets = new Insets(0, 0, 4, 0);
        panel.add(username, c);
        c.insets = new Insets(10, 0, 4, 0);
        panel.add(Ui.label("Password", Font.BOLD, 12, Theme.INK), c);
        c.insets = new Insets(0, 0, 4, 0);
        panel.add(password, c);
        c.insets = new Insets(20, 0, 8, 0);
        panel.add(login, c);
        c.insets = new Insets(0, 0, 0, 0);
        panel.add(register, c);
        return panel;
    }

    private void login() {
        char[] typed = password.getPassword();
        Ui.attempt(this, () -> {
            User user = authService.login(username.getText(), new String(typed));
            openDashboard(user).setVisible(true);
            dispose();
        });
        Arrays.fill(typed, '\0');
        password.setText("");
    }

    /** Role-based navigation. */
    static BaseDashboard openDashboard(User user) {
        switch (user.getRole()) {
            case ADMIN:
                return new AdminDashboard(user);
            case DOCTOR:
                return new DoctorDashboard(user);
            default:
                return new PatientDashboard(user);
        }
    }
}
