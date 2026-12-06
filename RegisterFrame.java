package com.healthcare.ui;

import com.healthcare.model.Patient;
import com.healthcare.service.PatientService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** Patient self-registration. */
public class RegisterFrame extends JFrame {
    private final PatientForm form = new PatientForm(null);

    public RegisterFrame(Component parent) {
        super("Patient registration");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JButton close = Ui.button("Back to login");
        close.addActionListener(e -> dispose());
        JButton register = Ui.primaryButton("Create account");
        register.addActionListener(e -> register());
        JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(close);
        buttons.add(register);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 28, 18, 28));
        content.add(Ui.title("Create your patient account"), BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        getRootPane().setDefaultButton(register);
        pack();
        setLocationRelativeTo(parent);
    }

    private void register() {
        if (Ui.attempt(this, () -> {
            Patient patient = new Patient();
            form.copyInto(patient);
            new PatientService().register(patient, form.newPassword());
        })) {
            Ui.info(this, "Registration successful. You can now log in.");
            dispose();
        }
    }
}
