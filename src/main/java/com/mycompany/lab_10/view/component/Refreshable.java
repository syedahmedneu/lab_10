package com.mycompany.lab_10.view.component;

/**
 * Implemented by pages that reload their data whenever they are shown.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface Refreshable {

    /** Reloads data from the controller and repaints. */
    void refresh();
}
