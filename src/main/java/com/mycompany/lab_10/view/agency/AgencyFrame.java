package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.controller.NotificationController;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppFrame;
import com.mycompany.lab_10.view.component.Icons.Glyph;

/**
 * Workspace window for the Agency Admin role.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AgencyFrame extends AppFrame {

    /**
     * @param services   application services
     * @param user       signed-in admin
     * @param enterprise agency name
     */
    public AgencyFrame(Services services, User user, String enterprise) {
        super("CareLink — Agency Admin", user.name(), Role.AGENCY_ADMIN.label(), enterprise,
                "Search practitioners, clinics...");
        addPage("dashboard", "Dashboard", Glyph.DASHBOARD, "Agency Dashboard & Utilisation", null,
                new AgencyDashboardPanel(services, user));
        addPage("schedule", "Weekly Schedule", Glyph.CALENDAR, "Weekly Schedule Builder", null,
                new ScheduleBuilderPanel(services, user));
        addPage("practitioners", "Practitioners", Glyph.PULSE, "Practitioners Roster", null,
                new PractitionersPanel(services, user));
        addPage("clinics", "Partner Clinics", Glyph.BUILDING, "Partner Clinics", null,
                new PartnerClinicsPanel(services, user));
        addPage("reports", "Utilisation Reports", Glyph.CHART, "Utilisation Reports", null,
                new UtilisationReportsPanel(services, user));
        setNotifications(new NotificationController(services, user));
    }
}
