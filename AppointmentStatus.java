package com.healthcare.model;

/** Life cycle of an appointment. COMPLETED and CANCELLED are final. */
public enum AppointmentStatus {
    PENDING, CONFIRMED, COMPLETED, CANCELLED;

    public boolean canChangeTo(AppointmentStatus next) {
        switch (this) {
            case PENDING:
                return next == CONFIRMED || next == CANCELLED;
            case CONFIRMED:
                return next == COMPLETED || next == CANCELLED;
            default:
                return false;
        }
    }

    public boolean isOpen() {
        return this == PENDING || this == CONFIRMED;
    }

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
