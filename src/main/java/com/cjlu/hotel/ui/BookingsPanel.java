package com.cjlu.hotel.ui;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.exception.HotelException;
import com.cjlu.hotel.model.Booking;
import com.cjlu.hotel.model.BookingStatus;
import com.cjlu.hotel.model.Guest;
import com.cjlu.hotel.model.Invoice;
import com.cjlu.hotel.model.Room;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BookingsPanel extends JPanel {

    private final ApplicationContext context;
    private final DefaultTableModel model =
            UiUtils.readOnlyModel("Booking", "Guest", "Room", "Check-in", "Check-out", "Status");
    private final JTable table = new JTable(model);
    private final JComboBox<String> statusFilter =
            new JComboBox<>(new String[]{"ALL", "RESERVED", "CHECKED_IN", "CHECKED_OUT", "CANCELLED"});

    public BookingsPanel(ApplicationContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND);
        add(createHeader(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);
        JLabel title = new JLabel("Reservation desk");
        title.setFont(UiTheme.HEADING);
        JLabel subtitle = UiTheme.mutedLabel(
                "Create stays, check guests in or out, and manage reservation state.");
        JPanel text = new JPanel();
        text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);
        wrapper.add(text, BorderLayout.NORTH);

        JPanel tools = new JPanel(new BorderLayout());
        tools.setOpaque(false);
        statusFilter.setPreferredSize(new java.awt.Dimension(170, 38));
        statusFilter.addActionListener(event -> refresh());
        tools.add(statusFilter, BorderLayout.WEST);

        JButton checkIn = UiTheme.secondaryButton("Check in");
        checkIn.addActionListener(event -> checkIn());
        JButton checkOut = UiTheme.secondaryButton("Check out");
        checkOut.addActionListener(event -> checkOut());
        JButton cancel = UiTheme.dangerButton("Cancel booking");
        cancel.addActionListener(event -> cancelBooking());
        JButton create = UiTheme.primaryButton("New booking");
        create.addActionListener(event -> openNewBooking());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(checkIn);
        actions.add(checkOut);
        actions.add(cancel);
        actions.add(create);
        tools.add(actions, BorderLayout.EAST);
        wrapper.add(tools, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel createBody() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UiTheme.SURFACE);
        card.setBorder(UiTheme.cardBorder());
        UiUtils.styleTable(table);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        card.add(UiUtils.tableScroll(table), BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        List<Guest> guests = context.guestService().listGuests();
        List<Room> rooms = context.roomService().listRooms();
        Map<String, Guest> guestById = guests.stream()
                .collect(Collectors.toMap(Guest::getId, Function.identity()));
        Map<String, Room> roomById = rooms.stream()
                .collect(Collectors.toMap(Room::getRoomId, Function.identity()));

        String selectedStatus = (String) statusFilter.getSelectedItem();
        BookingStatus status = "ALL".equals(selectedStatus) ? null : BookingStatus.valueOf(selectedStatus);
        List<Booking> bookings = context.bookingService().listByStatus(status);
        model.setRowCount(0);
        for (Booking booking : bookings) {
            Guest guest = guestById.get(booking.getGuestId());
            Room room = roomById.get(booking.getRoomId());
            model.addRow(new Object[]{
                    booking.getBookingId(),
                    guest == null ? booking.getGuestId() : guest.getName(),
                    room == null ? booking.getRoomId() : room.getRoomNumber() + " / " + room.getRoomType(),
                    booking.getCheckIn(),
                    booking.getCheckOut(),
                    booking.getStatus()
            });
        }
    }

    public void openNewBooking() {
        new BookingDialog(this, context).setVisible(true);
        refresh();
    }

    private Booking selectedBooking() {
        int row = UiUtils.selectedId(table, 0);
        if (row < 0) {
            UiUtils.showInfo(this, "Select a booking first.");
            return null;
        }
        return context.bookingService().listBookings().stream()
                .filter(booking -> booking.getBookingId().equals(model.getValueAt(row, 0)))
                .findFirst()
                .orElse(null);
    }

    private void checkIn() {
        Booking booking = selectedBooking();
        if (booking == null) {
            return;
        }
        try {
            context.bookingService().checkIn(booking.getBookingId());
            refresh();
        } catch (HotelException error) {
            UiUtils.showError(this, error);
        }
    }

    private void checkOut() {
        Booking booking = selectedBooking();
        if (booking == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Check out booking " + booking.getBookingId() + " and issue an invoice?",
                "Confirm check-out", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Invoice invoice = context.bookingService().checkOut(booking.getBookingId());
            UiUtils.showInfo(this, String.format(
                    "Invoice %s created.%nTotal: %s", invoice.getInvoiceId(),
                    UiUtils.money(invoice.calculateAmount())));
            refresh();
        } catch (HotelException error) {
            UiUtils.showError(this, error);
        }
    }

    private void cancelBooking() {
        Booking booking = selectedBooking();
        if (booking == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel booking " + booking.getBookingId() + "? This cannot be undone.",
                "Confirm cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            context.bookingService().cancelBooking(booking.getBookingId());
            refresh();
        } catch (HotelException error) {
            UiUtils.showError(this, error);
        }
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            Component component = super.getTableCellRendererComponent(
                    table, value, selected, focused, row, column);
            if (!selected) {
                String status = String.valueOf(value);
                if ("CHECKED_IN".equals(status)) {
                    component.setForeground(UiTheme.SUCCESS);
                } else if ("RESERVED".equals(status)) {
                    component.setForeground(UiTheme.INFO);
                } else if ("CANCELLED".equals(status)) {
                    component.setForeground(UiTheme.DANGER);
                } else {
                    component.setForeground(UiTheme.MUTED);
                }
            }
            return component;
        }
    }
}
