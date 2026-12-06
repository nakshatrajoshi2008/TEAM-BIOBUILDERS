package com.healthcare.ui;

import com.healthcare.model.User;

public class PatientDashboard extends BaseDashboard {
    public PatientDashboard(User user) {
        super(user, "Patient");
        addPage("Overview", new OverviewPage(user, this));
        addPage("Appointments", new AppointmentsPage(user));
        addPage("Doctors", new DoctorsPage(user));
        addPage("Medical history", new MedicalRecordsPage(user));
        addPage("My profile", new ProfilePage(user));
        showPage("Overview");
    }
}
