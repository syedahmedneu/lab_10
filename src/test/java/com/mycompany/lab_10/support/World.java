package com.mycompany.lab_10.support;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.dao.memory.MemoryDaos;
import com.mycompany.lab_10.dao.memory.SampleData;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Fresh in-memory application with demo data and a frozen clock (Monday 2 March 2026, 08:00),
 * so every test starts from the same known state.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class World {

    /** The frozen "now" used by every test. */
    public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-02T08:00:00Z"), ZoneOffset.UTC);

    public final Services services;
    public final Repositories repos;
    public final User agencyAdmin;
    public final User practitioner;
    public final User otherPractitioner;
    public final User riversideReceptionist;
    public final User riversideAdmin;
    public final User northgateReceptionist;
    public final User northgateAdmin;

    /** Builds a new world. */
    public World() {
        MemoryDaos daos = new MemoryDaos();
        repos = daos.repositories();
        SampleData.load(repos, CLOCK);
        services = new Services(repos, CLOCK);
        agencyAdmin = user(SampleData.AGENCY_ADMIN_EMAIL);
        practitioner = user(SampleData.PRACTITIONER_EMAIL);
        otherPractitioner = user("elena.rostova@carelink.org");
        riversideReceptionist = user(SampleData.RECEPTIONIST_EMAIL);
        riversideAdmin = user("owen.price@riversideclinic.org");
        northgateReceptionist = user("maya.lin@northgatephysio.org");
        northgateAdmin = user(SampleData.CLINIC_ADMIN_EMAIL);
    }

    /**
     * @param email address of a demo account
     * @return that account
     */
    public User user(String email) {
        return repos.users().findByEmail(email).orElseThrow();
    }

    /**
     * @return the frozen current time
     */
    public LocalDateTime now() {
        return LocalDateTime.now(CLOCK);
    }

    /**
     * @param minHours least number of hours between now and the slot start
     * @return open slots at least that far ahead, soonest first
     */
    public List<Slot> openSlotsAtLeast(long minHours) {
        return repos.slots().findByStatus(SlotStatus.OPEN).stream()
                .filter(s -> Duration.between(now(), s.start()).toHours() >= minHours).toList();
    }

    /**
     * @return an open slot more than a day ahead
     */
    public Slot farSlot() {
        return openSlotsAtLeast(30).get(0);
    }

    /**
     * @return an open slot starting within the next 24 hours
     */
    public Slot nearSlot() {
        return repos.slots().findByStatus(SlotStatus.OPEN).stream()
                .filter(s -> s.start().isAfter(now()) && Duration.between(now(), s.start()).toHours() < 24)
                .findFirst().orElseThrow();
    }
}
