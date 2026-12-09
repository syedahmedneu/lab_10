package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import javax.swing.AbstractCellEditor;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;

/**
 * Renders a button in a table column and reports clicks with the row index.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class TableButtonColumn extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {

    private final JTable table;
    private final AppButton.Kind kind;
    private final IntFunction<String> text;
    private final IntConsumer action;
    private int editingRow;

    private TableButtonColumn(JTable table, AppButton.Kind kind, IntFunction<String> text, IntConsumer action) {
        this.table = table;
        this.kind = kind;
        this.text = text;
        this.action = action;
    }

    /**
     * Installs a button column.
     *
     * @param table  target table
     * @param column column index
     * @param kind   button style
     * @param text   returns the label for a row; a {@code null} label shows an empty cell
     * @param action invoked with the row index (view coordinates) when clicked
     */
    public static void install(JTable table, int column, AppButton.Kind kind,
            IntFunction<String> text, IntConsumer action) {
        TableButtonColumn c = new TableButtonColumn(table, kind, text, action);
        table.getColumnModel().getColumn(column).setCellRenderer(c);
        table.getColumnModel().getColumn(column).setCellEditor(c);
    }

    private Component build(int row, boolean selected) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        p.setBackground(selected ? Theme.SELECTION : Theme.SURFACE);
        String label = text.apply(row);
        if (label != null) {
            p.add(new AppButton(label, kind).small());
        }
        return p;
    }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
        return build(row, sel);
    }

    @Override
    public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
        editingRow = row;
        JPanel p = (JPanel) build(row, true);
        for (Component c : p.getComponents()) {
            ((AppButton) c).addActionListener(e -> {
                fireEditingStopped();
                action.accept(editingRow);
            });
        }
        return p;
    }

    @Override
    public Object getCellEditorValue() {
        return "";
    }
}
