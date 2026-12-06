package com.healthcare.model;

public class Doctor extends User {
    private int doctorId;
    private String specialization;

    public Doctor() {
        super(Role.DOCTOR);
    }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    /** Shown in combo boxes. */
    @Override
    public String toString() {
        return getFullName() + " - " + specialization;
    }
}
