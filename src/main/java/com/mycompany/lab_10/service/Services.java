package com.mycompany.lab_10.service;

import com.mycompany.lab_10.dao.Repositories;
import java.time.Clock;

/**
 * Wires every service to one set of repositories and one clock.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class Services {

    public final AuthService auth;
    public final ScheduleService schedule;
    public final BookingService booking;
    public final PatientService patients;
    public final EquipmentService equipment;
    public final AccountService accounts;
    public final ReportService reports;
    public final NotificationService notifications;
    public final Repositories repositories;
    public final Clock clock;

    /**
     * @param repos data access
     * @param clock time source
     */
    public Services(Repositories repos, Clock clock) {
        this.repositories = repos;
        this.clock = clock;
        this.notifications = new NotificationService(repos, clock);
        this.auth = new AuthService(repos);
        this.schedule = new ScheduleService(repos, clock, notifications);
        this.booking = new BookingService(repos, clock, notifications);
        this.patients = new PatientService(repos, clock);
        this.equipment = new EquipmentService(repos, clock, notifications);
        this.accounts = new AccountService(repos);
        this.reports = new ReportService(repos);
    }
}
