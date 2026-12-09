package com.mycompany.lab_10.model;

import java.time.LocalDate;

/**
 * A period during which a practitioner cannot work.
 *
 * @param id             primary key
 * @param practitionerId the practitioner on leave
 * @param from           first day, inclusive
 * @param to             last day, inclusive
 * @param reason         free text reason
 * @author syedahmed
 * @version 1.0
 */
public record Leave(long id, long practitionerId, LocalDate from, LocalDate to, String reason) {

    /**
     * @param newId assigned key
     * @return copy with the id set
     */
    public Leave withId(long newId) {
        return new Leave(newId, practitionerId, from, to, reason);
    }
}
