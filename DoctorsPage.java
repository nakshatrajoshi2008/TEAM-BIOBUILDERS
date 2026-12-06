package com.healthcare.ui;

import com.healthcare.model.Doctor;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.service.DoctorService;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class DoctorsPage extends TablePage<Doctor> {
    private final User user;
    private final DoctorService service = new DoctorService();

    public DoctorsPage(User user) {
        super("Doctors", "Doctor directory", "Name", "Specialization", "Username", "Email", "Phone", "Account");
        this.user = user;
        if (user.getRole() == Role.ADMIN) {
            toolbarButton(Ui.primaryButton("+ Add doctor"), () -> edit(null));
            rowButton(Ui.button("Edit"), this::edit);
            rowButton(Ui.dangerButton("Delete"), doctor -> {
                if (Ui.confirm(this, "Permanently delete " + doctor.getFullName() + "?")) {
                    perform(() -> service.delete(user, doctor.getDoctorId()));
                }
            });
        }
    }

    private void edit(Doctor existing) {
        boolean adding = existing == null;
        // Work on a fresh object, so a failed save never changes what the table holds.
        Doctor doctor = new Doctor();
        FormPanel form = new FormPanel();
        JTextField username = adding ? form.text("Username *", "") : null;
        JPasswordField password = adding ? form.password("Password *") : null;
        JTextField name = form.text("Full name *", adding ? "" : existing.getFullName());
        JTextField specialization = form.text("Specialization *", adding ? "" : existing.getSpecialization());
        JTextField email = form.text("Email *", adding ? "" : existing.getEmail());
        JTextField phone = form.text("Phone *", adding ? "" : existing.getPhone());

        boolean saved = FormDialog.show(this, adding ? "Add doctor" : "Edit doctor", form, "Save", () -> {
            doctor.setFullName(name.getText());
            doctor.setSpecialization(specialization.getText());
            doctor.setEmail(email.getText());
            doctor.setPhone(phone.getText());
            if (adding) {
                doctor.setUsername(username.getText());
                service.add(user, doctor, new String(password.getPassword()));
            } else {
                doctor.setDoctorId(existing.getDoctorId());
                doctor.setUserId(existing.getUserId());
                service.update(user, doctor);
            }
        });
        if (saved) {
            refresh();
        }
    }

    @Override
    protected List<Doctor> load() throws SQLException {
        return service.list(user);
    }

    @Override
    protected Object[] toRow(Doctor d) {
        return new Object[] {d.getFullName(), d.getSpecialization(), d.getUsername(), d.getEmail(),
                d.getPhone(), d.isActive() ? "Active" : "Inactive"};
    }
}
