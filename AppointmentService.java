package com.healthcare.service;

import com.healthcare.dao.AppointmentDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.PatientDAO;
import com.healthcare.dao.ScheduleDAO;
import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;
import com.healthcare.model.Doctor;
import com.healthcare.model.DoctorSchedule;
import com.healthcare.model.Patient;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.util.ValidationException;
import com.healthcare.util.Validator;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AppointmentService {
    public static final int SLOT_MINUTES = 30;

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final PatientDAO patientDAO = new PatientDAO();

    /** Each role gets only the appointments it is allowed to see (newest first). */
    public List<Appointment> list(User actor) throws SQLException {
        Access.require(actor, Role.values());
        switch (actor.getRole()) {
            case DOCTOR:
                return appointmentDAO.findByDoctor(Access.doctorId(actor));
            case PATIENT:
                return appointmentDAO.findByPatient(Access.patientId(actor));
            default:
                return appointmentDAO.findAll();
        }
    }

    /** Free 30-minute slots inside the doctor's open working blocks. */
    public List<LocalTime> availableSlots(int doctorId, LocalDate date) throws SQLException {
        List<LocalTime> booked = appointmentDAO.bookedTimes(doctorId, date);
        List<LocalTime> free = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (DoctorSchedule block : scheduleDAO.findOn(doctorId, date)) {
            if (!block.isAvailable()) {
                continue;
            }
            int end = block.getEndTime().toSecondOfDay() / 60;
            for (int minute = block.getStartTime().toSecondOfDay() / 60;
                    minute + SLOT_MINUTES <= end; minute += SLOT_MINUTES) {
                LocalTime slot = LocalTime.ofSecondOfDay(minute * 60L);
                if (!booked.contains(slot) && LocalDateTime.of(date, slot).isAfter(now)) {
                    free.add(slot);
                }
            }
        }
        Collections.sort(free);
        return free;
    }

    /** A patient books for themselves. An admin can book for any patient. */
    public int book(User actor, int patientId, int doctorId, LocalDate date, LocalTime time, String reason)
            throws SQLException {
        Access.require(actor, Role.PATIENT, Role.ADMIN);
        if (actor.getRole() == Role.PATIENT) {
            Validator.check(patientId == Access.patientId(actor),
                    "You can book appointments only for yourself.");
        }
        Validator.check(date != null && time != null, "Select a date and a free time slot.");
        String cleanReason = Validator.required(reason, "Reason for visit", 255);
        Patient patient = patientDAO.findById(patientId);
        Validator.check(patient != null && patient.isActive(), "Select an active patient.");
        Doctor doctor = doctorDAO.findById(doctorId);
        Validator.check(doctor != null && doctor.isActive(), "Select an active doctor.");
        Validator.check(availableSlots(doctorId, date).contains(time),
                "That time slot is not available. Pick another one.");
        Validator.check(!appointmentDAO.patientBookedAt(patientId, date, time),
                "This patient already has an appointment at that time.");

        Appointment appointment = new Appointment();
        appointment.setPatientId(patientId);
        appointment.setDoctorId(doctorId);
        appointment.setDate(date);
        appointment.setTime(time);
        appointment.setReason(cleanReason);
        try {
            return appointmentDAO.add(appointment);
        } catch (SQLException e) {
            // SQLState 23xxx = a constraint failed: someone else booked the slot a moment ago.
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new ValidationException("That time slot has just been booked. Pick another one.");
            }
            throw e;
        }
    }

    public void changeStatus(User actor, int appointmentId, AppointmentStatus newStatus) throws SQLException {
        Access.require(actor, Role.values());
        Appointment appointment = appointmentDAO.findById(appointmentId);
        Validator.check(appointment != null, "Appointment not found.");
        if (actor.getRole() == Role.DOCTOR) {
            Validator.check(appointment.getDoctorId() == Access.doctorId(actor),
                    "This appointment belongs to another doctor.");
        }
        if (actor.getRole() == Role.PATIENT) {
            Validator.check(appointment.getPatientId() == Access.patientId(actor),
                    "This appointment belongs to another patient.");
            Validator.check(newStatus == AppointmentStatus.CANCELLED, "Patients can only cancel.");
            Validator.check(appointment.getDateTime().isAfter(LocalDateTime.now()),
                    "A past appointment cannot be cancelled.");
        }
        AppointmentStatus current = appointment.getStatus();
        Validator.check(current.canChangeTo(newStatus),
                "An appointment that is " + current + " cannot be changed to " + newStatus + ".");
        if (newStatus == AppointmentStatus.CONFIRMED) {
            Validator.check(!appointment.getDate().isBefore(LocalDate.now()),
                    "A past appointment cannot be confirmed.");
        }
        if (newStatus == AppointmentStatus.COMPLETED) {
            Validator.check(!appointment.getDateTime().isAfter(LocalDateTime.now()),
                    "An appointment cannot be completed before its time.");
        }
        Validator.check(appointmentDAO.changeStatus(appointmentId, current, newStatus),
                "The appointment was changed by someone else. Refresh and try again.");
    }

    public void cancel(User actor, int appointmentId) throws SQLException {
        changeStatus(actor, appointmentId, AppointmentStatus.CANCELLED);
    }
}
