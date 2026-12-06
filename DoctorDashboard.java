package com.healthcare.ui;

import com.healthcare.model.User;

public class DoctorDashboard extends BaseDashboard {
    public DoctorDashboard(User user) {
        super(user, "Doctor");
        addPage("Overview", new OverviewPage(user, this));
        addPage("Appointments", new AppointmentsPage(user));
        addPage("My patients", new PatientsPage(user));
        addPage("Medical records", new MedicalRecordsPage(user));
        addPage("My availability", new SchedulePage(user));
        showPage("Overview");
    }
}
