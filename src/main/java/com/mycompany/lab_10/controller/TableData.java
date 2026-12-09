package com.mycompany.lab_10.controller;

/**
 * Table rows plus the database key of each row, so a view can act on the selected row.
 *
 * @param rows cell values
 * @param ids  key of each row, same order as {@code rows}
 * @author syedahmed
 * @version 1.0
 */
public record TableData(Object[][] rows, long[] ids) {

    /**
     * @param row row index
     * @return the key of that row
     */
    public long idAt(int row) {
        return ids[row];
    }
}
