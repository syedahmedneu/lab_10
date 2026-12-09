package com.mycompany.lab_10.dao.jdbc;

import java.sql.SQLException;

/**
 * Unchecked wrapper for failures raised by the database layer.
 *
 * @author syedahmed
 * @version 1.0
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private static final int MYSQL_DUPLICATE_KEY = 1062;

    private final int errorCode;

    /**
     * @param message what was being attempted
     * @param cause   the driver's exception
     */
    public DataAccessException(String message, SQLException cause) {
        super(message + ": " + cause.getMessage(), cause);
        this.errorCode = cause.getErrorCode();
    }

    /**
     * @param message explanation
     */
    public DataAccessException(String message) {
        super(message);
        this.errorCode = 0;
    }

    /**
     * @return true when a unique constraint rejected the statement
     */
    public boolean isDuplicateKey() {
        return errorCode == MYSQL_DUPLICATE_KEY;
    }
}
