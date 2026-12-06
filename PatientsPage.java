package com.healthcare.ui;

import com.healthcare.model.MedicalRecord;
import com.healthcare.model.Patient;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.service.MedicalRecordService;
import com.healthcare.service.PatientService;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;

/** Admin: manage all patients. Doctor: view assigned patients. */
public class PatientsPage extends TablePage<Patient> {
    private final User user;
    private final PatientService service = new PatientService();
    private final MedicalRecordService recordService = new MedicalRecordService();

    public PatientsPage(User user) {
        super(user.getRole() == Role.ADMIN ? "Patients" : "My patients",
                user.getRole() == Role.ADMIN ? "All registered patients"
                        : "Patients who have an appointment with you",
                "Patient ID", "Name", "Date of birth", "Gender", "Blood group", "Phone", "Account");
        this.user = user;
        if (user.getRole() == Role.ADMIN) {
            toolbarButton(Ui.primaryButton("+ Add patient"), this::addPatient);
            rowButton(Ui.button("Edit"), this::editPatient);
            rowButton(Ui.dangerButton("Delete"), patient -> {
                if (Ui.confirm(this, "Permanently delete " + patient.getFullName() + "?")) {
                    perform(() -> service.delete(user, patient.getPatientId()));
                }
            });
        } else {
            rowButton(Ui.primaryButton("View details & history"), this::showDetails);
        }
    }

    private void addPatient() {
        PatientForm form = new PatientForm(null);
        if (FormDialog.show(this, "Add patient", form, "Save", () -> {
            Patient patient = new Patient();
            form.copyInto(patient);
            service.add(user, patient, form.newPassword());
        })) {
            refresh();
        }
    }

    private void editPatient(Patient existing) {
        PatientForm form = new PatientForm(existing);
        if (FormDialog.show(this, "Edit patient", form, "Save", () -> {
            Patient changed = new Patient();
            changed.setPatientId(existing.getPatientId());
            form.copyInto(changed);
            service.update(user, changed);
        })) {
            refresh();
        }
    }

    private void showDetails(Patient p) {
        Ui.attempt(this, () -> {
            StringBuilder text = new StringBuilder()
                    .append(p.getFullName()).append("  (").append(p.getCode()).append(")\n")
                    .append("Born: ").append(p.getDateOfBirth()).append("   Gender: ").append(p.getGender())
                    .append("   Blood group: ").append(orDash(p.getBloodGroup())).append('\n')
                    .append("Phone: ").append(p.getPhone()).append("   Email: ").append(p.getEmail()).append('\n')
                    .append("Address: ").append(orDash(p.getAddress())).append("\n\nMEDICAL HISTORY\n");
            List<MedicalRecord> history = recordService.patientHistory(user, p.getPatientId());
            if (history.isEmpty()) {
                text.append("No medical records yet.\n");
            }
            for (MedicalRecord r : history) {
                text.append('\n').append(MedicalRecordsPage.describe(r));
            }
            JTextArea area = new JTextArea(text.toString(), 18, 52);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, Ui.scroll(area), "Patient information",
                    JOptionPane.PLAIN_MESSAGE);
        });
    }

    private static String orDash(String value) {
        return value == null ? "-" : value;
    }

    @Override
    protected List<Patient> load() throws SQLException {
        return service.list(user);
    }

    @Override
    protected Object[] toRow(Patient p) {
        return new Object[] {p.getCode(), p.getFullName(), p.getDateOfBirth(), p.getGender(),
                p.getBloodGroup() == null ? "-" : p.getBloodGroup(), p.getPhone(),
                p.isActive() ? "Active" : "Inactive"};
    }
}
