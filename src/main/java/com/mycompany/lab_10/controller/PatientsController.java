package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.Patient;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import java.util.List;

/**
 * Patient directory and registration for a receptionist's own clinic.
 *
 * @author syedahmed
 * @version 1.0
 */
public class PatientsController {

    private final Services services;
    private final User user;

    /**
     * @param services services
     * @param user     signed-in Receptionist
     */
    public PatientsController(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    /** @return rows {patient id, name, date of birth, phone, action} */
    public TableData rows() {
        List<Patient> list = services.patients.list(user);
        Object[][] rows = list.stream().map(p -> new Object[] {"PT-" + (3000 + p.id()), p.name(),
            p.dateOfBirth().toString(), p.phone(), "Book Slot"}).toArray(Object[][]::new);
        return new TableData(rows, list.stream().mapToLong(Patient::id).toArray());
    }

    /** Registers a patient. */
    public void register(String name, String dob, String phone, String insuranceId) {
        services.patients.register(user, name, Formats.date(dob, "Date of birth"), phone, insuranceId);
    }
}
