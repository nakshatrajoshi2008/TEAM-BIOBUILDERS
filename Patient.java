package com.healthcare.model;

import java.time.LocalDate;

public class Patient extends User {
    private int patientId;
    private LocalDate dateOfBirth;
    private String gender;
    private String bloodGroup;
    private String address;

    public Patient() {
        super(Role.PATIENT);
    }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    /** Patient number in the same style as the original prototype (PT-1024). */
    public String getCode() {
        return "PT-" + (1000 + patientId);
    }

    @Override
    public String toString() {
        return getFullName() + " (" + getCode() + ")";
    }
}
