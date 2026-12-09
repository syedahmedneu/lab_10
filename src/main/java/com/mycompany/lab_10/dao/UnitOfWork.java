package com.mycompany.lab_10.dao;

import java.util.function.Supplier;

/**
 * Runs several data changes as one atomic step. A JDBC implementation commits on success and
 * rolls back when the work throws.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface UnitOfWork {

    /**
     * Runs the work atomically.
     *
     * @param work the work to run
     * @param <T>  result type
     * @return the work's result
     */
    <T> T run(Supplier<T> work);
}
