package com.mycompany.lab_10.view.clinic;

import com.mycompany.lab_10.controller.EquipmentController;
import com.mycompany.lab_10.controller.TableData;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.TableButtonColumn;
import javax.swing.SwingUtilities;

/**
 * Fault report table with a Resolve button, shared by the dashboard and equipment pages.
 *
 * @author syedahmed
 * @version 1.0
 */
final class FaultTable extends DataTable {

    private static final long serialVersionUID = 1L;

    private final transient EquipmentController controller;
    private transient TableData data = new TableData(new Object[0][], new long[0]);
    private final transient Runnable onChange;

    FaultTable(EquipmentController controller, Runnable onChange) {
        super(new String[] {"Equipment / Detail", "Reported By", "Status", "Update"}, new Object[0][]);
        this.controller = controller;
        this.onChange = onChange;
        bold(0).muted(1).chips(2);
        setRowHeight(52);
        width(2, 130).width(3, 100);
        TableButtonColumn.install(this, 3, AppButton.Kind.SECONDARY, r -> (String) getValueAt(r, 3), r -> {
            if (AppDialog.attempt(SwingUtilities.getWindowAncestor(this), () -> controller.resolve(data.idAt(r)))) {
                onChange.run();
            }
        });
    }

    void reload() {
        data = controller.faults();
        setRows(data.rows());
    }
}
