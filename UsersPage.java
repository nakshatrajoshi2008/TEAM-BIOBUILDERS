package com.healthcare.ui;

import com.healthcare.model.User;
import com.healthcare.service.UserService;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Admin: manage all login accounts. */
public class UsersPage extends TablePage<User> {
    private final User admin;
    private final UserService service = new UserService();

    public UsersPage(User admin) {
        super("System users", "Activate, deactivate and secure login accounts.",
                "ID", "Username", "Full name", "Role", "Email", "Account");
        this.admin = admin;
        toolbarButton(Ui.primaryButton("+ Add administrator"), this::addAdmin);
        rowButton(Ui.button("Activate / deactivate"), u ->
                perform(() -> service.setActive(admin, u.getUserId(), !u.isActive())));
        rowButton(Ui.button("Reset password"), this::resetPassword);
        rowButton(Ui.dangerButton("Delete admin"), u -> {
            if (Ui.confirm(this, "Permanently delete " + u.getUsername() + "?")) {
                perform(() -> service.deleteAdmin(admin, u.getUserId()));
            }
        });
    }

    private void addAdmin() {
        FormPanel form = new FormPanel();
        JTextField username = form.text("Username *", "");
        JPasswordField password = form.password("Password *");
        JTextField name = form.text("Full name *", "");
        JTextField email = form.text("Email *", "");
        JTextField phone = form.text("Phone *", "");
        if (FormDialog.show(this, "Add administrator", form, "Save", () -> {
            User user = new User();
            user.setUsername(username.getText());
            user.setFullName(name.getText());
            user.setEmail(email.getText());
            user.setPhone(phone.getText());
            service.addAdmin(admin, user, new String(password.getPassword()));
        })) {
            refresh();
        }
    }

    private void resetPassword(User user) {
        FormPanel form = new FormPanel();
        JPasswordField password = form.password("New password");
        if (FormDialog.show(this, "Reset password: " + user.getUsername(), form, "Reset",
                () -> service.resetPassword(admin, user.getUserId(), new String(password.getPassword())))) {
            Ui.info(this, "Password updated.");
        }
    }

    @Override
    protected List<User> load() throws SQLException {
        return service.list(admin);
    }

    @Override
    protected Object[] toRow(User u) {
        return new Object[] {u.getUserId(), u.getUsername(), u.getFullName(), u.getRole(), u.getEmail(),
                u.isActive() ? "Active" : "Inactive"};
    }
}
