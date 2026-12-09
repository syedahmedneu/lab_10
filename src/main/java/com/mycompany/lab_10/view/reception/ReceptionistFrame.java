package com.mycompany.lab_10.view.reception;

import com.mycompany.lab_10.controller.NotificationController;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppFrame;
import com.mycompany.lab_10.view.component.Icons.Glyph;

/**
 * Workspace window for clinic receptionists.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ReceptionistFrame extends AppFrame {

    /**
     * @param services   application services
     * @param user       signed-in receptionist
     * @param clinicName the receptionist's clinic
     */
    public ReceptionistFrame(Services services, User user, String clinicName) {
        super("CareLink — Receptionist", user.name(), Role.RECEPTIONIST.label(), clinicName,
                "Search practitioner or slot ID...");
        addPage("slots", "Open Slots", Glyph.CALENDAR_CHECK, "Live Open Slots", "Live Sync Active",
                new OpenSlotsPanel(services, user));
        addPage("patients", "Patients", Glyph.USERS, "Patients & Clinic Appointments", null,
                new PatientsPanel(services, user, clinicName));
        addPage("appointments", "Appointments", Glyph.CALENDAR, "Appointments — Reschedule / Cancel", null,
                new AppointmentsPanel(services, user));
        setNotifications(new NotificationController(services, user));
    }
}
