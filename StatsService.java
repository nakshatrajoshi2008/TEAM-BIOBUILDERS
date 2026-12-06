package com.healthcare.service;

import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;
import com.healthcare.model.DashboardData;
import com.healthcare.model.DashboardData.Stat;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Builds the numbers and lists for each role's Overview page. */
public class StatsService {
    private final AppointmentService appointmentService = new AppointmentService();
    private final DoctorService doctorService = new DoctorService();
    private final PatientService patientService = new PatientService();
    private final MedicalRecordService recordService = new MedicalRecordService();

    public DashboardData load(User actor) throws SQLException {
        List<Appointment> all = appointmentService.list(actor);
        DashboardData data = new DashboardData();
        int pending = countStatus(all, AppointmentStatus.PENDING);
        int upcoming = (int) all.stream()
                .filter(a -> a.getStatus().isOpen() && a.getDateTime().isAfter(LocalDateTime.now()))
                .count();

        if (actor.getRole() == Role.ADMIN) {
            data.getStats().add(new Stat("Total patients", patientService.list(actor).size(),
                    "Registered patient profiles"));
            data.getStats().add(new Stat("Doctors", doctorService.list(actor).size(),
                    "Active and inactive"));
            data.getStats().add(new Stat("Appointments", all.size(),
                    countStatus(all, AppointmentStatus.COMPLETED) + " completed, "
                    + countStatus(all, AppointmentStatus.CANCELLED) + " cancelled"));
        } else if (actor.getRole() == Role.DOCTOR) {
            data.getStats().add(new Stat("My patients", patientService.list(actor).size(),
                    "Assigned through appointments"));
            data.getStats().add(new Stat("Appointments", all.size(), "All time"));
            data.getStats().add(new Stat("Upcoming", upcoming, "Pending or confirmed"));
        } else {
            data.getStats().add(new Stat("Appointments", all.size(), "All time"));
            data.getStats().add(new Stat("Upcoming", upcoming, "Pending or confirmed"));
            data.getStats().add(new Stat("Medical records", recordService.list(actor).size(),
                    "In your history"));
        }
        data.getStats().add(new Stat("Pending requests", pending, "Awaiting confirmation"));

        data.getRecent().addAll(all.stream().limit(8).collect(Collectors.toList()));
        data.getToday().addAll(all.stream()
                .filter(a -> a.getDate().equals(LocalDate.now()))
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .sorted(Comparator.comparing(Appointment::getTime))
                .collect(Collectors.toList()));
        return data;
    }

    private int countStatus(List<Appointment> list, AppointmentStatus status) {
        return (int) list.stream().filter(a -> a.getStatus() == status).count();
    }
}
