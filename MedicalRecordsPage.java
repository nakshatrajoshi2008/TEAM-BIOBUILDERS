package com.healthcare.ui;

import com.healthcare.model.MedicalRecord;
import com.healthcare.model.Patient;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.service.MedicalRecordService;
import com.healthcare.service.PatientService;
import com.healthcare.util.Validator;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;

public class MedicalRecordsPage extends TablePage<MedicalRecord> {
    private final User user;
    private final MedicalRecordService service = new MedicalRecordService();

    public MedicalRecordsPage(User user) {
        super(user.getRole() == Role.PATIENT ? "Medical history" : "Medical records",
                "Select a record to read it in full.",
                "ID", "Date", "Patient", "Doctor", "Diagnosis", "Prescription");
        this.user = user;
        rowButton(Ui.button("View"), this::view);
        if (user.getRole() == Role.DOCTOR) {
            toolbarButton(Ui.primaryButton("+ Add record"), () -> edit(null));
            rowButton(Ui.button("Edit"), this::edit);
            rowButton(Ui.dangerButton("Delete"), record -> {
                if (Ui.confirm(this, "Permanently delete record #" + record.getRecordId() + "?")) {
                    perform(() -> service.delete(user, record.getRecordId()));
                }
            });
        }
    }

    static String describe(MedicalRecord r) {
        return r.getRecordDate() + "  -  " + r.getDoctorName() + "\n"
                + "Diagnosis: " + r.getDiagnosis() + "\n"
                + "Prescription: " + (r.getPrescription() == null ? "-" : r.getPrescription()) + "\n"
                + "Notes: " + (r.getNotes() == null ? "-" : r.getNotes()) + "\n";
    }

    private void view(MedicalRecord record) {
        JTextArea area = new JTextArea("Patient: " + record.getPatientName() + "\n\n" + describe(record), 12, 46);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, Ui.scroll(area), "Medical record", JOptionPane.PLAIN_MESSAGE);
    }

    private void edit(MedicalRecord existing) {
        boolean adding = existing == null;
        FormPanel form = new FormPanel();
        JComboBox<Patient> patientBox = null;
        if (adding) {
            Patient[][] patients = new Patient[1][];
            if (!Ui.attempt(this, () -> patients[0] =
                    new PatientService().list(user).toArray(new Patient[0]))) {
                return;
            }
            patientBox = form.combo("Patient *", patients[0]);
        } else {
            form.addRow("Patient", Ui.muted(existing.getPatientName()));
        }
        JTextArea diagnosis = form.area("Diagnosis *", adding ? "" : existing.getDiagnosis());
        JTextArea prescription = form.area("Prescription", adding ? "" : existing.getPrescription());
        JTextArea notes = form.area("Notes", adding ? "" : existing.getNotes());
        JComboBox<Patient> chosen = patientBox;

        boolean saved = FormDialog.show(this, adding ? "Add medical record" : "Edit medical record",
                form, "Save record", () -> {
            MedicalRecord record = new MedicalRecord();
            record.setDiagnosis(diagnosis.getText());
            record.setPrescription(prescription.getText());
            record.setNotes(notes.getText());
            if (adding) {
                Patient patient = (Patient) chosen.getSelectedItem();
                Validator.check(patient != null, "You have no assigned patients yet.");
                record.setPatientId(patient.getPatientId());
                service.add(user, record);
            } else {
                record.setRecordId(existing.getRecordId());
                service.update(user, record);
            }
        });
        if (saved) {
            refresh();
        }
    }

    @Override
    protected List<MedicalRecord> load() throws SQLException {
        return service.list(user);
    }

    @Override
    protected Object[] toRow(MedicalRecord r) {
        return new Object[] {r.getRecordId(), r.getRecordDate(), r.getPatientName(), r.getDoctorName(),
                r.getDiagnosis(), r.getPrescription() == null ? "-" : r.getPrescription()};
    }
}
