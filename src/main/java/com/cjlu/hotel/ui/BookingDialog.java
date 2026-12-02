package com.cjlu.hotel.ui;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.exception.HotelException;
import com.cjlu.hotel.model.Booking;
import com.cjlu.hotel.model.Guest;
import com.cjlu.hotel.model.Room;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BookingDialog extends JDialog {

    private final ApplicationContext context;
    private final CardLayout steps = new CardLayout();
    private final JPanel stepPanel = new JPanel(steps);
    private final DefaultTableModel guestModel =
            UiUtils.readOnlyModel("Guest ID", "Name", "Phone", "Email");
    private final DefaultTableModel roomModel =
            UiUtils.readOnlyModel("Room ID", "Room", "Type", "Nightly rate");
    private final JTable guestTable = new JTable(guestModel);
    private final JTable roomTable = new JTable(roomModel);
    private final JTextField guestSearchField = new JTextField();
    private final JSpinner checkInSpinner = dateSpinner(1);
    private final JSpinner checkOutSpinner = dateSpinner(3);
    private final JComboBox<String> typeFilter =
            new JComboBox<>(new String[]{"ANY", "SINGLE", "DOUBLE", "SUITE", "DELUXE"});
    private Guest selectedGuest;
    private List<Room> availableRooms = new ArrayList<>();

    public BookingDialog(Component owner, ApplicationContext context) {
        super(javax.swing.SwingUtilities.getWindowAncestor(owner), "New booking",
                ModalityType.APPLICATION_MODAL);
        this.context = context;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(880, 650);
        setMinimumSize(new Dimension(800, 580));
        setLocationRelativeTo(owner);
        buildUi();
        refreshGuests();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        stepPanel.add(createGuestStep(), "Guest");
        stepPanel.add(createDetailsStep(), "Details");
        root.add(stepPanel, BorderLayout.CENTER);
        setContentPane(root);
        steps.show(stepPanel, "Guest");
    }

    private JPanel createGuestStep() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));

        JPanel heading = new JPanel();
        heading.setLayout(new javax.swing.BoxLayout(heading, javax.swing.BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        JLabel step = UiTheme.mutedLabel("STEP 1 OF 2");
        step.setFont(UiTheme.SMALL.deriveFont(java.awt.Font.BOLD));
        JLabel title = new JLabel("Select the guest");
        title.setFont(UiTheme.HEADING);
        JLabel copy = UiTheme.mutedLabel("Find an existing guest before choosing dates and a room.");
        heading.add(step);
        heading.add(javax.swing.Box.createVerticalStrut(4));
        heading.add(title);
        heading.add(copy);
        root.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        JPanel searchBox = new JPanel(new BorderLayout(10, 0));
        searchBox.setOpaque(false);
        searchBox.add(new JLabel("Find guest"), BorderLayout.WEST);
        guestSearchField.setPreferredSize(new Dimension(280, 36));
        searchBox.add(guestSearchField, BorderLayout.WEST);
        center.add(searchBox, BorderLayout.NORTH);

        UiUtils.styleTable(guestTable);
        guestTable.setFillsViewportHeight(true);
        guestTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) {
                    continueToDetails();
                }
            }
        });
        guestSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) {
                refreshGuests();
            }

            public void removeUpdate(DocumentEvent event) {
                refreshGuests();
            }

            public void changedUpdate(DocumentEvent event) {
                refreshGuests();
            }
        });
        center.add(UiUtils.tableScroll(guestTable), BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JButton cancel = UiTheme.secondaryButton("Cancel");
        cancel.addActionListener(event -> dispose());
        JButton next = UiTheme.primaryButton("Continue to dates");
        next.addActionListener(event -> continueToDetails());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(next);
        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private JPanel createDetailsStep() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));

        JPanel heading = new JPanel();
        heading.setLayout(new javax.swing.BoxLayout(heading, javax.swing.BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        JLabel step = UiTheme.mutedLabel("STEP 2 OF 2");
        step.setFont(UiTheme.SMALL.deriveFont(java.awt.Font.BOLD));
        JLabel title = new JLabel("Choose dates and an available room");
        title.setFont(UiTheme.HEADING);
        heading.add(step);
        heading.add(javax.swing.Box.createVerticalStrut(4));
        heading.add(title);
        root.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(createSearchForm(), BorderLayout.NORTH);
        UiUtils.styleTable(roomTable);
        roomTable.setFillsViewportHeight(true);
        center.add(UiUtils.tableScroll(roomTable), BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JButton back = UiTheme.secondaryButton("Back to guest");
        back.addActionListener(event -> steps.show(stepPanel, "Guest"));
        JButton cancel = UiTheme.secondaryButton("Cancel");
        cancel.addActionListener(event -> dispose());
        JButton create = UiTheme.primaryButton("Create reservation");
        create.addActionListener(event -> createBooking());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(back);
        actions.add(cancel);
        actions.add(create);
        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private JPanel createSearchForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER), "Stay details"));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 8, 3, 8);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;

        addFormItem(form, constraints, 0, "Check-in", checkInSpinner);
        addFormItem(form, constraints, 1, "Check-out", checkOutSpinner);
        addFormItem(form, constraints, 2, "Room type", typeFilter);

        JButton search = UiTheme.secondaryButton("Find available rooms");
        search.addActionListener(event -> refreshAvailableRooms());
        constraints.gridx = 6;
        constraints.gridy = 0;
        constraints.gridheight = 2;
        constraints.weightx = 0;
        form.add(search, constraints);
        return form;
    }

    private void addFormItem(JPanel form, GridBagConstraints constraints, int group,
            String label, javax.swing.JComponent field) {
        constraints.gridx = group * 2;
        constraints.gridy = 0;
        constraints.gridheight = 1;
        constraints.weightx = 0;
        form.add(new JLabel(label), constraints);
        constraints.gridy = 1;
        constraints.weightx = group == 2 ? 1 : 0;
        field.setPreferredSize(new Dimension(group == 2 ? 130 : 125, 34));
        form.add(field, constraints);
    }

    private void continueToDetails() {
        int row = UiUtils.selectedId(guestTable, 0);
        if (row < 0) {
            UiUtils.showInfo(this, "Select a guest from the table first.");
            return;
        }
        selectedGuest = context.guestService().findGuest(guestModel.getValueAt(row, 0).toString());
        steps.show(stepPanel, "Details");
        refreshAvailableRooms();
    }

    private void refreshGuests() {
        guestModel.setRowCount(0);
        for (Guest guest : context.guestService().search(guestSearchField.getText())) {
            guestModel.addRow(new Object[]{
                    guest.getId(), guest.getName(), guest.getPhone(), guest.getEmail()
            });
        }
    }

    private void refreshAvailableRooms() {
        try {
            String filter = (String) typeFilter.getSelectedItem();
            availableRooms = context.bookingService().findAvailableRooms(
                    localDate(checkInSpinner), localDate(checkOutSpinner),
                    "ANY".equals(filter) ? null : filter);
            roomModel.setRowCount(0);
            for (Room room : availableRooms) {
                roomModel.addRow(new Object[]{
                        room.getRoomId(), room.getRoomNumber(), room.getRoomType(),
                        UiUtils.money(room.getNightlyRate())
                });
            }
        } catch (HotelException error) {
            roomModel.setRowCount(0);
            availableRooms = new ArrayList<>();
            UiUtils.showError(this, error);
        }
    }

    private void createBooking() {
        if (selectedGuest == null) {
            UiUtils.showInfo(this, "Return to step 1 and select a guest.");
            return;
        }
        int row = UiUtils.selectedId(roomTable, 0);
        if (row < 0) {
            UiUtils.showInfo(this, "Select an available room.");
            return;
        }
        try {
            Booking booking = context.bookingService().createBooking(
                    selectedGuest.getId(),
                    roomModel.getValueAt(row, 0).toString(),
                    localDate(checkInSpinner),
                    localDate(checkOutSpinner));
            UiUtils.showInfo(this, "Reservation " + booking.getBookingId() + " created.");
            dispose();
        } catch (HotelException error) {
            UiUtils.showError(this, error);
        }
    }

    private static JSpinner dateSpinner(int daysFromToday) {
        Date initial = Date.from(LocalDate.now().plusDays(daysFromToday)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(initial, null, null,
                java.util.Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        return spinner;
    }

    private static LocalDate localDate(JSpinner spinner) {
        Date date = (Date) spinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
