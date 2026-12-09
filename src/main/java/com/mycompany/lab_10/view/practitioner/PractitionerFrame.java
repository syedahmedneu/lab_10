package com.mycompany.lab_10.view.practitioner;

import com.mycompany.lab_10.controller.NotificationController;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppFrame;
import com.mycompany.lab_10.view.component.Icons.Glyph;

/**
 * Workspace window for practitioners.
 *
 * @author syedahmed
 * @version 1.0
 */
public class PractitionerFrame extends AppFrame {

    /**
     * @param services   application services
     * @param user       signed-in practitioner
     * @param enterprise agency name
     */
    public PractitionerFrame(Services services, User user, String enterprise) {
        super("CareLink — Practitioner", user.name(), Role.PRACTITIONER.label(), enterprise,
                "Search patient or clinic...");
        addPage("appointments", "My Appointments", Glyph.CALENDAR_CHECK, "My Appointments Across Clinics", null,
                new MyAppointmentsPanel(services, user, this::openFaultReport));
        addPage("fault", "Report Equipment Fault", Glyph.WRENCH, "Report Equipment Fault", null,
                new ReportFaultPanel(services, user));
        setNotifications(new NotificationController(services, user));
    }

    private void openFaultReport() {
        showPage("fault");
    }
}
