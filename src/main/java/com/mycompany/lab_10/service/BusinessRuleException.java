package com.mycompany.lab_10.service;

/**
 * Raised when an action breaks a business rule; the message is safe to show to the user.
 *
 * @author syedahmed
 * @version 1.0
 */
public class BusinessRuleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message explanation for the user
     */
    public BusinessRuleException(String message) {
        super(message);
    }
}
