package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.Leave;
import java.util.List;

/**
 * Data access for practitioner leave.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface LeaveDao {
    /** @param l leave without id @return saved leave */
    Leave insert(Leave l);

    /** @param practitionerId practitioner @return that practitioner's leave */
    List<Leave> findByPractitioner(long practitionerId);
}
