package com.healthcare.ui;

import com.healthcare.model.Patient;
import com.healthcare.util.Validator;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Patient fields, reused for registration, the admin screen and "My profile". */
public class PatientForm extends FormPanel {
    private final boolean newAccount;
    private JTextField username;
    private JPasswordField password;
    private JPasswordField repeat;
    private final JTextField fullName;
    private final JTextField email;
    private final JTextField phone;
    private final JTextField birthDate;
    private final JComboBox<String> gender;
    private final JComboBox<String> bloodGroup;
    private final JTextArea address;

    /** Pass null to create a new account. */
    public PatientForm(Patient patient) {
        newAccount = patient == null;
        Patient p = newAccount ? new Patient() : patient;
        if (newAccount) {
            username = text("Username *", "");
            password = password("Password *");
            repeat = password("Confirm password *");
        }
        fullName = text("Full name *", p.getFullName());
        email = text("Email *", p.getEmail());
        phone = text("Phone *", p.getPhone());
        birthDate = text("Date of birth * (YYYY-MM-DD)",
                p.getDateOfBirth() == null ? "" : p.getDateOfBirth().toString());
        gender = combo("Gender *", "Female", "Male", "Other");
        bloodGroup = combo("Blood group", "", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
        if (p.getGender() != null) {
            gender.setSelectedItem(p.getGender());
        }
        if (p.getBloodGroup() != null) {
            bloodGroup.setSelectedItem(p.getBloodGroup());
        }
        address = area("Address", p.getAddress());
    }

    /** Copies the typed values into the object. The service validates them. */
    public void copyInto(Patient patient) {
        if (newAccount) {
            patient.setUsername(username.getText());
        }
        patient.setFullName(fullName.getText());
        patient.setEmail(email.getText());
        patient.setPhone(phone.getText());
        patient.setDateOfBirth(Validator.parseDate(birthDate.getText(), "Date of birth"));
        patient.setGender((String) gender.getSelectedItem());
        patient.setBloodGroup((String) bloodGroup.getSelectedItem());
        patient.setAddress(address.getText());
    }

    /** The new password, after checking that both boxes match. */
    public String newPassword() {
        String first = new String(password.getPassword());
        Validator.check(first.equals(new String(repeat.getPassword())), "The two passwords do not match.");
        return first;
    }
}
