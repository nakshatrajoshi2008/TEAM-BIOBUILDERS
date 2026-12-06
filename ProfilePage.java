package com.healthcare.ui;

import com.healthcare.model.Patient;
import com.healthcare.model.User;
import com.healthcare.service.AuthService;
import com.healthcare.service.PatientService;
import com.healthcare.util.Validator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/** A patient's own profile and password. */
public class ProfilePage extends Page {
    private final User user;
    private final PatientService patientService = new PatientService();
    private final AuthService authService = new AuthService();
    private final JPanel card = Ui.card();
    private PatientForm form;

    public ProfilePage(User user) {
        this.user = user;
        add(Ui.title("My profile"), BorderLayout.NORTH);
        JPanel holder = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        holder.add(card);
        javax.swing.JScrollPane scroll = Ui.scroll(wrap(holder));
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel wrap(JPanel content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);
        panel.add(content, BorderLayout.NORTH);
        return panel;
    }

    @Override
    public void refresh() {
        Ui.attempt(this, () -> {
            Patient patient = patientService.ownProfile(user);
            form = new PatientForm(patient);
            JButton save = Ui.primaryButton("Save profile");
            save.addActionListener(e -> save(patient));
            JButton password = Ui.button("Change password");
            password.addActionListener(e -> changePassword());
            JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            buttons.add(password);
            buttons.add(save);

            card.removeAll();
            card.add(form, BorderLayout.CENTER);
            card.add(buttons, BorderLayout.SOUTH);
            card.revalidate();
            card.repaint();
        });
    }

    private void save(Patient original) {
        if (Ui.attempt(this, () -> {
            Patient changed = new Patient();
            changed.setPatientId(original.getPatientId());
            form.copyInto(changed);
            patientService.update(user, changed);
            user.setFullName(changed.getFullName());
        })) {
            Ui.info(this, "Profile saved.");
            refresh();
        }
    }

    private void changePassword() {
        FormPanel fields = new FormPanel();
        JPasswordField current = fields.password("Current password");
        JPasswordField next = fields.password("New password");
        JPasswordField repeat = fields.password("Confirm new password");
        if (FormDialog.show(this, "Change password", fields, "Change", () -> {
            String value = new String(next.getPassword());
            Validator.check(value.equals(new String(repeat.getPassword())), "The new passwords do not match.");
            authService.changePassword(user, new String(current.getPassword()), value);
        })) {
            Ui.info(this, "Password changed.");
        }
    }
}
