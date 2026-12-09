package com.mycompany.lab_10.view.clinic;

import com.mycompany.lab_10.controller.NotificationController;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppFrame;
import com.mycompany.lab_10.view.component.Icons.Glyph;

/**
 * Workspace window for a partner clinic's administrator.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ClinicAdminFrame extends AppFrame {

    /**
     * @param services   application services
     * @param user       signed-in Clinic Admin
     * @param clinicName the clinic being administered
     */
    public ClinicAdminFrame(Services services, User user, String clinicName) {
        super("CareLink — Clinic Admin", user.name(), Role.CLINIC_ADMIN.label(), clinicName,
                "Search equipment, staff...");
        addPage("dashboard", "Clinic Dashboard", Glyph.DASHBOARD, clinicName + " — Clinic Operations", null,
                new ClinicDashboardPanel(services, user));
        addPage("equipment", "Equipment & Faults", Glyph.WRENCH, "Equipment Inventory & Faults", null,
                new EquipmentPanel(services, user));
        addPage("staff", "Receptionists", Glyph.USERS, "Receptionist Accounts", null,
                new ReceptionistsPanel(services, user));
        addPage("reports", "Clinic Reports", Glyph.CHART, "Clinic Reports", null,
                new ClinicReportsPanel(services, user));
        setNotifications(new NotificationController(services, user));
    }
}
