package com.mycompany.lab_10.service;

/**
 * Raised when a slot was taken by another clinic before this booking completed.
 *
 * @author syedahmed
 * @version 1.0
 */
public class SlotTakenException extends BusinessRuleException {

    private static final long serialVersionUID = 1L;

    /** Creates the exception with the standard message. */
    public SlotTakenException() {
        super("That slot has just been booked by another clinic. Please select another open time.");
    }
}
