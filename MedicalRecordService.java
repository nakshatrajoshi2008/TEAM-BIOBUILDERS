package com.healthcare.service;

import com.healthcare.dao.MedicalRecordDAO;
import com.healthcare.dao.PatientDAO;
import com.healthcare.model.MedicalRecord;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.util.Validator;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MedicalRecordService {
    private final MedicalRecordDAO recordDAO = new MedicalRecordDAO();
    private final PatientDAO patientDAO = new PatientDAO();

    /** Admin: all records (read only). Doctor: records they wrote. Patient: their own history. */
    public List<MedicalRecord> list(User actor) throws SQLException {
        Access.require(actor, Role.values());
        switch (actor.getRole()) {
            case DOCTOR:
                return recordDAO.findByDoctor(Access.doctorId(actor));
            case PATIENT:
                return recordDAO.findByPatient(Access.patientId(actor));
            default:
                return recordDAO.findAll();
        }
    }

    /** A doctor viewing patient information sees that assigned patient's full history. */
    public List<MedicalRecord> patientHistory(User actor, int patientId) throws SQLException {
        checkAssigned(actor, patientId);
        return recordDAO.findByPatient(patientId);
    }

    public int add(User actor, MedicalRecord record) throws SQLException {
        checkAssigned(actor, record.getPatientId());
        checkText(record);
        record.setDoctorId(Access.doctorId(actor));
        record.setRecordDate(LocalDate.now());
        return recordDAO.add(record);
    }

    public void update(User actor, MedicalRecord record) throws SQLException {
        checkAuthor(actor, record.getRecordId());
        checkText(record);
        recordDAO.update(record);
    }

    public void delete(User actor, int recordId) throws SQLException {
        checkAuthor(actor, recordId);
        recordDAO.delete(recordId);
    }

    private void checkAssigned(User actor, int patientId) throws SQLException {
        Validator.check(patientDAO.isAssigned(patientId, Access.doctorId(actor)),
                "This patient is not assigned to you.");
    }

    private void checkAuthor(User actor, int recordId) throws SQLException {
        int doctorId = Access.doctorId(actor);
        MedicalRecord stored = recordDAO.findById(recordId);
        Validator.check(stored != null && stored.getDoctorId() == doctorId,
                "You can change only records that you wrote.");
    }

    private void checkText(MedicalRecord record) {
        record.setDiagnosis(Validator.required(record.getDiagnosis(), "Diagnosis", 2000));
        record.setPrescription(Validator.optional(record.getPrescription(), "Prescription", 2000));
        record.setNotes(Validator.optional(record.getNotes(), "Notes", 2000));
    }
}
