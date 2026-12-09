package com.mycompany.lab_10.model;

/**
 * A piece of clinic equipment that practitioners use.
 *
 * @param id       primary key
 * @param clinicId owning clinic
 * @param tag      asset tag such as EQ-104
 * @param name     equipment name
 * @param location room or area
 * @param faulty   true while a fault is open; faulty equipment cannot be used
 * @author syedahmed
 * @version 1.0
 */
public record Equipment(long id, long clinicId, String tag, String name, String location, boolean faulty) {

    /**
     * @param value new faulty flag
     * @return copy with the flag changed
     */
    public Equipment withFaulty(boolean value) {
        return new Equipment(id, clinicId, tag, name, location, value);
    }

    /**
     * @param newId assigned key
     * @return copy with the id set
     */
    public Equipment withId(long newId) {
        return new Equipment(newId, clinicId, tag, name, location, faulty);
    }
}
