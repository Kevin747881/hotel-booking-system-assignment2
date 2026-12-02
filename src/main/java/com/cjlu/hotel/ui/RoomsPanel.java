package com.cjlu.hotel.ui;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.exception.HotelException;
import com.cjlu.hotel.model.Room;
import com.cjlu.hotel.model.RoomStatus;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Locale;

public class RoomsPanel extends JPanel {

    private final ApplicationContext context;
    private final DefaultTableModel model =
            UiUtils.readOnlyModel("Room ID", "Room", "Type", "Nightly rate", "Status");
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField();

    public RoomsPanel(ApplicationContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND);
        add(createHeader(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);
        JLabel title = new JLabel("Room inventory");
        title.setFont(UiTheme.HEADING);
        JLabel subtitle = UiTheme.mutedLabel("Maintain room availability and nightly pricing by type.");
        JPanel text = new JPanel();
        text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);
        wrapper.add(text, BorderLayout.NORTH);

        JPanel tools = new JPanel(new BorderLayout(10, 0));
        tools.setOpaque(false);
        searchField.setToolTipText("Search by room number or type");
        searchField.setPreferredSize(new java.awt.Dimension(250, 38));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) {
                refresh();
            }

            public void removeUpdate(DocumentEvent event) {
                refresh();
            }

            public void changedUpdate(DocumentEvent event) {
                refresh();
            }
        });
        tools.add(searchField, BorderLayout.WEST);

        JButton add = UiTheme.primaryButton("Add room");
        add.addActionListener(event -> openAddRoom());
        JButton toggle = UiTheme.secondaryButton("Change maintenance");
        toggle.addActionListener(event -> toggleMaintenance());
        JButton refresh = UiTheme.secondaryButton("Refresh");
        refresh.addActionListener(event -> refresh());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(toggle);
        actions.add(refresh);
        actions.add(add);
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
        card.add(UiUtils.tableScroll(table), BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        List<Room> rooms = context.roomService().listRooms();
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        model.setRowCount(0);
        for (Room room : rooms) {
            if (query.isBlank()
                    || room.getRoomNumber().toLowerCase(Locale.ROOT).contains(query)
                    || room.getRoomType().toLowerCase(Locale.ROOT).contains(query)) {
                model.addRow(new Object[]{
                        room.getRoomId(),
                        room.getRoomNumber(),
                        room.getRoomType(),
                        UiUtils.money(room.getNightlyRate()),
                        room.getStatus()
                });
            }
        }
    }

    private Room selectedRoom() {
        int row = UiUtils.selectedId(table, 0);
        if (row < 0) {
            UiUtils.showInfo(this, "Select a room first.");
            return null;
        }
        return context.roomService().findRoom(model.getValueAt(row, 0).toString());
    }

    private void openAddRoom() {
        new RoomDialog(this, context.roomService()).setVisible(true);
        refresh();
    }

    private void toggleMaintenance() {
        Room room = selectedRoom();
        if (room == null) {
            return;
        }
        boolean restore = room.getStatus() == RoomStatus.MAINTENANCE;
        String action = restore ? "restore" : "put under maintenance";
        int choice = JOptionPane.showConfirmDialog(this,
                "Do you want to " + action + " room " + room.getRoomNumber() + "?",
                "Confirm room status", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            context.roomService().setMaintenance(room.getRoomId(), !restore);
            refresh();
        } catch (HotelException error) {
            UiUtils.showError(this, error);
        }
    }
}
