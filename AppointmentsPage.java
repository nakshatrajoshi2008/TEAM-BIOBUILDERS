package com.healthcare.ui;

import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.service.AppointmentService;
import java.sql.SQLException;
import java.util.List;

public class AppointmentsPage extends TablePage<Appointment> {
    private final User user;
    private final AppointmentService service = new AppointmentService();

    public AppointmentsPage(User user) {
        super("Appointments", "Select a row, then choose an action.",
                "ID", "Patient", "Doctor", "Date & time", "Department", "Reason", "Status");
        this.user = user;
        if (user.getRole() != Role.DOCTOR) {
            toolbarButton(Ui.primaryButton("+ New appointment"), () -> {
                if (BookingForm.open(this, user)) {
                    refresh();
                }
            });
        }
        if (user.getRole() != Role.PATIENT) {
            rowButton(Ui.button("Confirm"), a -> change(a, AppointmentStatus.CONFIRMED));
            rowButton(Ui.button("Mark completed"), a -> change(a, AppointmentStatus.COMPLETED));
        }
        rowButton(Ui.dangerButton("Cancel appointment"), a -> {
            if (Ui.confirm(this, "Cancel appointment #" + a.getAppointmentId() + "?")) {
                change(a, AppointmentStatus.CANCELLED);
            }
        });
    }

    private void change(Appointment appointment, AppointmentStatus status) {
        perform(() -> service.changeStatus(user, appointment.getAppointmentId(), status));
    }

    @Override
    protected List<Appointment> load() throws SQLException {
        return service.list(user);
    }

    @Override
    protected Object[] toRow(Appointment a) {
        return new Object[] {a.getAppointmentId(), a.getPatientName(), a.getDoctorName(),
                a.getDateTime().format(Ui.DATE_TIME), a.getDepartment(), a.getReason(),
                a.getStatus().toString()};
    }
}
