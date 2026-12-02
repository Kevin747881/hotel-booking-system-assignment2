package com.cjlu.hotel.ui;

import com.cjlu.hotel.exception.HotelException;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.Dimension;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public final class UiUtils {

    private UiUtils() {
    }

    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void styleTable(JTable table) {
        table.setFont(UiTheme.BODY);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(UiTheme.BORDER);
        table.setSelectionBackground(new java.awt.Color(226, 235, 248));
        table.setSelectionForeground(UiTheme.TEXT);
        table.getTableHeader().setFont(UiTheme.SMALL.deriveFont(java.awt.Font.BOLD));
        table.getTableHeader().setBackground(new java.awt.Color(241, 245, 249));
        table.getTableHeader().setForeground(UiTheme.MUTED);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, center);
    }

    public static JScrollPane tableScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(UiTheme.BORDER, 1, true));
        scroll.getViewport().setBackground(UiTheme.SURFACE);
        scroll.setPreferredSize(new Dimension(900, 420));
        return scroll;
    }

    public static String money(double amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format.format(amount);
    }

    public static void showError(Component owner, Exception error) {
        String message = error instanceof HotelException
                ? error.getMessage()
                : "Unexpected error: " + error.getMessage();
        JOptionPane.showMessageDialog(owner, message, "Action could not be completed",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component owner, String message) {
        JOptionPane.showMessageDialog(owner, message, "Hotel Booking System",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static int selectedId(JTable table, int modelColumn) {
        int selected = table.getSelectedRow();
        return selected < 0 ? -1 : table.convertRowIndexToModel(selected);
    }
}
