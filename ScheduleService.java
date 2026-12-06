package com.healthcare.service;

import com.healthcare.dao.AppointmentDAO;
import com.healthcare.dao.ScheduleDAO;
import com.healthcare.model.DoctorSchedule;
import com.healthcare.model.User;
import com.healthcare.util.Validator;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Doctors manage their own availability. */
public class ScheduleService {
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    public List<DoctorSchedule> upcoming(User actor) throws SQLException {
        return scheduleDAO.findFrom(Access.doctorId(actor), LocalDate.now());
    }

    public int add(User actor, LocalDate date, LocalTime start, LocalTime end) throws SQLException {
        int doctorId = Access.doctorId(actor);
        Validator.check(date != null && start != null && end != null, "Date and times are required.");
        Validator.check(!date.isBefore(LocalDate.now()), "Availability cannot be added for a past date.");
        Validator.check(end.isAfter(start)
                && Duration.between(start, end).toMinutes() >= AppointmentService.SLOT_MINUTES,
                "End time must be at least 30 minutes after start time.");
        for (DoctorSchedule other : scheduleDAO.findOn(doctorId, date)) {
            Validator.check(!(start.isBefore(other.getEndTime()) && end.isAfter(other.getStartTime())),
                    "This overlaps an existing block on that date.");
        }
        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setDoctorId(doctorId);
        schedule.setDate(date);
        schedule.setStartTime(start);
        schedule.setEndTime(end);
        return scheduleDAO.add(schedule);
    }

    /** Closing a block stops new bookings. Existing appointments are not changed. */
    public void setAvailable(User actor, int scheduleId, boolean available) throws SQLException {
        findOwn(actor, scheduleId);
        scheduleDAO.setAvailable(scheduleId, available);
    }

    public void delete(User actor, int scheduleId) throws SQLException {
        DoctorSchedule schedule = findOwn(actor, scheduleId);
        boolean used = appointmentDAO.bookedTimes(schedule.getDoctorId(), schedule.getDate())
                .stream().anyMatch(schedule::covers);
        Validator.check(!used,
                "This block contains appointments, so it cannot be deleted. You can mark it unavailable.");
        scheduleDAO.delete(scheduleId);
    }

    private DoctorSchedule findOwn(User actor, int scheduleId) throws SQLException {
        int doctorId = Access.doctorId(actor);
        DoctorSchedule schedule = scheduleDAO.findById(scheduleId);
        Validator.check(schedule != null && schedule.getDoctorId() == doctorId, "Schedule block not found.");
        return schedule;
    }
}
