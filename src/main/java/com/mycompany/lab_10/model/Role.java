package com.mycompany.lab_10.model;

/**
 * The four roles that can sign in to CareLink.
 *
 * @author syedahmed
 * @version 1.0
 */
public enum Role {
    /** Agency administrator: manages practitioners, clinics and schedules. */
    AGENCY_ADMIN("Agency Admin"),
    /** Agency practitioner: doctor or therapist who treats patients. */
    PRACTITIONER("Practitioner"),
    /** Partner clinic administrator: manages staff and equipment. */
    CLINIC_ADMIN("Clinic Admin"),
    /** Partner clinic receptionist: registers patients and books slots. */
    RECEPTIONIST("Receptionist");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    /**
     * Returns the human readable role name.
     *
     * @return display label such as "Agency Admin"
     */
    public String label() {
        return label;
    }
}
