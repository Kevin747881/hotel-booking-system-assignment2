package com.cjlu.hotel.ui;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.model.Booking;
import com.cjlu.hotel.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

public class DashboardPanel extends JPanel {

    private final ApplicationContext context;
    private final Consumer<String> navigate;
    private final Runnable openBooking;
    private final JLabel occupancyValue = metricValue();
    private final JLabel activeValue = metricValue();
    private final JLabel revenueValue = metricValue();
    private final JLabel roomsValue = metricValue();
    private final javax.swing.table.DefaultTableModel recentModel = UiUtils.readOnlyModel(
            "Booking", "Guest", "Room", "Check-in", "Check-out", "Status");
    private final JTable recentTable = new JTable(recentModel);

    public DashboardPanel(ApplicationContext context, Consumer<String> navigate, Runnable openBooking) {
        this.context = context;
        this.navigate = navigate;
        this.openBooking = openBooking;
        setLayout(new BorderLayout(0, 20));
        setBackground(UiTheme.BACKGROUND);
        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel title = new JLabel("Today at a glance");
        title.setFont(UiTheme.HEADING);
        title.setForeground(UiTheme.TEXT);
        JLabel subtitle = UiTheme.mutedLabel("Live operational totals from the embedded Derby database.");
        subtitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        JPanel copy = new JPanel();
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        copy.setOpaque(false);
        copy.add(title);
        copy.add(subtitle);
        panel.add(copy, BorderLayout.WEST);

        JButton newBooking = UiTheme.primaryButton("New booking");
        newBooking.addActionListener(event -> openBooking.run());
        panel.add(newBooking, BorderLayout.EAST);
        return panel;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);

        JPanel metrics = new JPanel(new GridLayout(1, 4, 14, 0));
        metrics.setOpaque(false);
        metrics.add(metricCard("OCCUPANCY", occupancyValue, "Rooms currently occupied"));
        metrics.add(metricCard("ACTIVE BOOKINGS", activeValue, "Reserved or checked in"));
        metrics.add(metricCard("TOTAL REVENUE", revenueValue, "Issued invoices"));
        metrics.add(metricCard("ROOM INVENTORY", roomsValue, "All configured rooms"));
        content.add(metrics, BorderLayout.NORTH);
        content.add(createRecentBookings(), BorderLayout.CENTER);
        return content;
    }

    private JPanel metricCard(String caption, JLabel value, String note) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UiTheme.SURFACE);
        card.setBorder(UiTheme.cardBorder());
        JLabel cap = UiTheme.mutedLabel(caption);
        cap.setFont(UiTheme.SMALL.deriveFont(Font.BOLD));
        JLabel detail = UiTheme.mutedLabel(note);
        card.add(cap);
        card.add(Box.createVerticalStrut(12));
        card.add(value);
        card.add(Box.createVerticalStrut(8));
        card.add(detail);
        return card;
    }

    private JPanel createRecentBookings() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UiTheme.SURFACE);
        card.setBorder(UiTheme.cardBorder());

        JLabel heading = new JLabel("Recent bookings");
        heading.setFont(UiTheme.SUBHEADING);
        JButton all = UiTheme.secondaryButton("View all");
        all.addActionListener(event -> navigate.accept("Bookings"));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(all, BorderLayout.EAST);

        UiUtils.styleTable(recentTable);
        recentTable.setFillsViewportHeight(true);
        card.add(header, BorderLayout.NORTH);
        card.add(UiUtils.tableScroll(recentTable), BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(900, 370));
        return card;
    }

    public void refresh() {
        ReportService.HotelSummary summary = context.reportService().getSummary();
        occupancyValue.setText(String.format("%.1f%%", summary.occupancyRate()));
        activeValue.setText(Long.toString(summary.activeBookings()));
        revenueValue.setText(UiUtils.money(summary.totalRevenue()));
        roomsValue.setText(summary.totalRooms() + " total");

        recentModel.setRowCount(0);
        List<Booking> bookings = context.bookingService().listBookings();
        for (int i = bookings.size() - 1, shown = 0; i >= 0 && shown < 7; i--, shown++) {
            Booking booking = bookings.get(i);
            recentModel.addRow(new Object[]{
                    booking.getBookingId(),
                    booking.getGuestId(),
                    booking.getRoomId(),
                    booking.getCheckIn(),
                    booking.getCheckOut(),
                    booking.getStatus()
            });
        }
    }

    private static JLabel metricValue() {
        JLabel label = new JLabel("--");
        label.setFont(UiTheme.TITLE.deriveFont(28f));
        label.setForeground(UiTheme.TEXT);
        return label;
    }
}
