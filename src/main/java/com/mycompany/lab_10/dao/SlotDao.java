package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data access for slots.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface SlotDao {
    /** @param s slot without id @return saved slot */
    Slot insert(Slot s);

    /** @param s changed slot */
    void update(Slot s);

    /** @param id key @return the slot if present */
    Optional<Slot> findById(long id);

    /**
     * @param practitionerId practitioner
     * @param from           window start, inclusive
     * @param to             window end, exclusive
     * @return slots that start inside the window, ordered by start
     */
    List<Slot> findByPractitioner(long practitionerId, LocalDateTime from, LocalDateTime to);

    /** @param status status @return all slots in that status ordered by start */
    List<Slot> findByStatus(SlotStatus status);
}
