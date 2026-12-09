package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Read-only, flat-styled table with per-column formats (mono, right aligned, chip, accent).
 *
 * @author syedahmed
 * @version 1.0
 */
public class DataTable extends JTable {

    private enum Style { MONO, RIGHT, CHIP, ACCENT, BOLD, MUTED }

    private final Map<Integer, Set<Style>> styles = new HashMap<>();

    /**
     * @param columns column titles
     * @param rows    initial rows
     */
    public DataTable(String[] columns, Object[][] rows) {
        super(new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        setRowHeight(44);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(Theme.OUTLINE_VARIANT);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setSelectionBackground(Theme.SELECTION);
        setSelectionForeground(Theme.TEXT);
        setBackground(Theme.SURFACE);
        setFont(Theme.font(Font.PLAIN, 13));
        setFocusable(false);
        setDefaultRenderer(Object.class, new CellRenderer());
        JTableHeader header = getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setPreferredSize(new Dimension(100, 36));
        header.setDefaultRenderer(new HeaderRenderer());
    }

    private DataTable style(Style s, int... cols) {
        for (int c : cols) {
            styles.computeIfAbsent(c, k -> new HashSet<>()).add(s);
        }
        return this;
    }

    /**
     * @param cols column indexes shown in a monospaced font
     * @return this table
     */
    public DataTable mono(int... cols) {
        return style(Style.MONO, cols);
    }

    /**
     * @param cols column indexes aligned right
     * @return this table
     */
    public DataTable right(int... cols) {
        return style(Style.RIGHT, cols);
    }

    /**
     * @param cols column indexes rendered as status chips
     * @return this table
     */
    public DataTable chips(int... cols) {
        return style(Style.CHIP, cols);
    }

    /**
     * @param cols column indexes rendered bold teal monospaced
     * @return this table
     */
    public DataTable accent(int... cols) {
        return style(Style.ACCENT, cols);
    }

    /**
     * @param cols column indexes rendered bold
     * @return this table
     */
    public DataTable bold(int... cols) {
        return style(Style.BOLD, cols);
    }

    /**
     * @param cols column indexes rendered in muted grey
     * @return this table
     */
    public DataTable muted(int... cols) {
        return style(Style.MUTED, cols);
    }

    /**
     * Sets a fixed column width.
     *
     * @param col   column index
     * @param width width in pixels
     * @return this table
     */
    public DataTable width(int col, int width) {
        getColumnModel().getColumn(col).setPreferredWidth(width);
        getColumnModel().getColumn(col).setMaxWidth(width);
        getColumnModel().getColumn(col).setMinWidth(width);
        return this;
    }

    /**
     * Replaces every row.
     *
     * @param rows new data
     */
    public void setRows(Object[][] rows) {
        DefaultTableModel m = (DefaultTableModel) getModel();
        m.setRowCount(0);
        for (Object[] r : rows) {
            m.addRow(r);
        }
    }

    /**
     * Wraps the table in a borderless scroll pane that sizes itself to the number of rows.
     *
     * @return the scroll pane
     */
    public JScrollPane scroll() {
        DataTable table = this;
        JScrollPane sp = new JScrollPane(this) {
            @Override
            public Dimension getPreferredSize() {
                int h = table.getTableHeader().getPreferredSize().height
                        + Math.max(table.getRowCount(), 1) * (table.getRowHeight() + 1) + 2;
                return new Dimension(super.getPreferredSize().width, h);
            }
        };
        sp.setBorder(null);
        sp.getViewport().setBackground(Theme.SURFACE);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        return sp;
    }

    private final class CellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                boolean focus, int row, int col) {
            Set<Style> s = styles.getOrDefault(col, Set.of());
            Color bg = selected ? Theme.SELECTION : Theme.SURFACE;
            String text = value == null ? "" : value.toString();
            if (s.contains(Style.CHIP)) {
                StatusKind kind = StatusKind.of(text);
                JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 11));
                p.setBackground(bg);
                if (kind != null) {
                    p.add(new Chip(kind));
                } else {
                    p.add(Ui.body(text));
                }
                return p;
            }
            super.getTableCellRendererComponent(t, text, selected, focus, row, col);
            setBackground(bg);
            setBorder(Ui.pad(0, 12, 0, 12));
            setHorizontalAlignment(s.contains(Style.RIGHT) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            if (s.contains(Style.ACCENT)) {
                setFont(Theme.mono(Font.BOLD, 12));
                setForeground(Theme.PRIMARY);
            } else if (s.contains(Style.MONO)) {
                setFont(Theme.mono(Font.PLAIN, 12));
                setForeground(s.contains(Style.MUTED) ? Theme.TEXT_MUTED : Theme.TEXT);
            } else if (s.contains(Style.BOLD)) {
                setFont(Theme.font(Font.BOLD, 13));
                setForeground(Theme.TEXT);
            } else {
                setFont(Theme.font(Font.PLAIN, 13));
                setForeground(s.contains(Style.MUTED) ? Theme.TEXT_MUTED : Theme.TEXT);
            }
            return this;
        }
    }

    private final class HeaderRenderer implements TableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                boolean focus, int row, int col) {
            JPanel p = new JPanel(new BorderLayout());
            p.setBackground(Theme.SURFACE_ALT);
            p.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    new MatteBorder(1, 0, 1, 0, Theme.OUTLINE_VARIANT), Ui.pad(0, 12, 0, 12)));
            JLabel l = Ui.label(String.valueOf(value), Theme.font(Font.PLAIN, 12), Theme.TEXT_MUTED);
            boolean right = styles.getOrDefault(col, Set.of()).contains(Style.RIGHT);
            l.setHorizontalAlignment(right ? SwingConstants.RIGHT : SwingConstants.LEFT);
            p.add(l, BorderLayout.CENTER);
            return p;
        }
    }
}
