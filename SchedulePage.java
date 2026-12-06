package com.healthcare.ui;

import com.healthcare.model.DoctorSchedule;
import com.healthcare.model.User;
import com.healthcare.service.ScheduleService;
import com.healthcare.util.Validator;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JTextField;

/** Doctor availability. */
public class SchedulePage extends TablePage<DoctorSchedule> {
    private final User user;
    private final ScheduleService service = new ScheduleService();

    public SchedulePage(User user) {
        super("My availability", "Patients can book 30-minute slots inside your open blocks.",
                "Date", "Day", "From", "To", "New bookings");
        this.user = user;
        toolbarButton(Ui.primaryButton("+ Add availability"), this::addBlock);
        rowButton(Ui.button("Open / close"), block ->
                perform(() -> service.setAvailable(user, block.getScheduleId(), !block.isAvailable())));
        rowButton(Ui.dangerButton("Delete"), block -> {
            if (Ui.confirm(this, "Delete this availability block?")) {
                perform(() -> service.delete(user, block.getScheduleId()));
            }
        });
    }

    private void addBlock() {
        FormPanel form = new FormPanel();
        JTextField date = form.text("Date (YYYY-MM-DD)", LocalDate.now().plusDays(1).toString());
        JTextField from = form.text("From (HH:MM)", "09:00");
        JTextField to = form.text("To (HH:MM)", "17:00");
        if (FormDialog.show(this, "Add availability", form, "Save", () -> service.add(user,
                Validator.parseDate(date.getText(), "Date"),
                Validator.parseTime(from.getText(), "From"),
                Validator.parseTime(to.getText(), "To")))) {
            refresh();
        }
    }

    @Override
    protected List<DoctorSchedule> load() throws SQLException {
        return service.upcoming(user);
    }

    @Override
    protected Object[] toRow(DoctorSchedule s) {
        String day = s.getDate().getDayOfWeek().getDisplayName(
                java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH);
        return new Object[] {s.getDate(), day, s.getStartTime(), s.getEndTime(),
                s.isAvailable() ? "Open" : "Closed"};
    }
}
