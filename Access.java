package com.healthcare.service;

import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.util.ValidationException;

/** Role checks. They live in the service layer, so hiding a button is not the only protection. */
final class Access {
    private Access() { }

    static void require(User actor, Role... allowed) {
        for (Role role : allowed) {
            if (actor != null && actor.getRole() == role) {
                return;
            }
        }
        throw new ValidationException("You do not have permission to do this.");
    }

    static int doctorId(User actor) {
        require(actor, Role.DOCTOR);
        return ((Doctor) actor).getDoctorId();
    }

    static int patientId(User actor) {
        require(actor, Role.PATIENT);
        return ((Patient) actor).getPatientId();
    }
}
