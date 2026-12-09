package com.mycompany.lab_10.view;

import com.mycompany.lab_10.AppContext;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.agency.AgencyFrame;
import com.mycompany.lab_10.view.clinic.ClinicAdminFrame;
import com.mycompany.lab_10.view.practitioner.PractitionerFrame;
import com.mycompany.lab_10.view.reception.ReceptionistFrame;

/**
 * Opens the workspace window that matches a signed-in user's role.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class Navigator {

    private Navigator() {
    }

    /**
     * Shows the workspace for a user.
     *
     * @param user       the signed-in user
     * @param enterprise name of the user's enterprise
     */
    public static void openWorkspace(User user, String enterprise) {
        Services s = AppContext.services();
        switch (user.role()) {
            case AGENCY_ADMIN -> new AgencyFrame(s, user, enterprise).setVisible(true);
            case PRACTITIONER -> new PractitionerFrame(s, user, enterprise).setVisible(true);
            case CLINIC_ADMIN -> new ClinicAdminFrame(s, user, enterprise).setVisible(true);
            case RECEPTIONIST -> new ReceptionistFrame(s, user, enterprise).setVisible(true);
        }
    }
}
