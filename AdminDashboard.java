package com.healthcare.ui;

import com.healthcare.model.User;

public class AdminDashboard extends BaseDashboard {
    public AdminDashboard(User user) {
        super(user, "Administrator");
        addPage("Overview", new OverviewPage(user, this));
        addPage("Appointments", new AppointmentsPage(user));
        addPage("Doctors", new DoctorsPage(user));
        addPage("Patients", new PatientsPage(user));
        addPage("Medical records", new MedicalRecordsPage(user));
        addPage("System users", new UsersPage(user));
        showPage("Overview");
    }
}
