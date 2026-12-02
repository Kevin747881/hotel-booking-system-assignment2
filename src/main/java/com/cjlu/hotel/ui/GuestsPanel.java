package com.cjlu.hotel.ui;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.model.Guest;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class GuestsPanel extends JPanel {

    private final ApplicationContext context;
    private final DefaultTableModel model =
            UiUtils.readOnlyModel("Guest ID", "Name", "Phone", "ID / passport", "Email");
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField();

    public GuestsPanel(ApplicationContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND);
        add(createHeader(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);
        JLabel title = new JLabel("Guest directory");
        title.setFont(UiTheme.HEADING);
        JLabel subtitle = UiTheme.mutedLabel("Find returning guests or register a new stay profile.");
        JPanel text = new JPanel();
        text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);
        wrapper.add(text, BorderLayout.NORTH);

        JPanel tools = new JPanel(new BorderLayout(10, 0));
        tools.setOpaque(false);
        searchField.setToolTipText("Search by name, guest ID or phone");
        searchField.setPreferredSize(new java.awt.Dimension(280, 38));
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
        JButton edit = UiTheme.secondaryButton("Edit guest");
        edit.addActionListener(event -> openEditGuest());
        JButton add = UiTheme.primaryButton("Register guest");
        add.addActionListener(event -> openAddGuest());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(edit);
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
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) {
                    openEditGuest();
                }
            }
        });
        card.add(UiUtils.tableScroll(table), BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        List<Guest> guests = context.guestService().search(searchField.getText());
        model.setRowCount(0);
        for (Guest guest : guests) {
            model.addRow(new Object[]{
                    guest.getId(), guest.getName(), guest.getPhone(), guest.getIdNumber(), guest.getEmail()
            });
        }
    }

    private Guest selectedGuest() {
        int row = UiUtils.selectedId(table, 0);
        if (row < 0) {
            UiUtils.showInfo(this, "Select a guest first.");
            return null;
        }
        return context.guestService().findGuest(model.getValueAt(row, 0).toString());
    }

    private void openAddGuest() {
        new GuestDialog(this, context.guestService(), null).setVisible(true);
        refresh();
    }

    private void openEditGuest() {
        Guest guest = selectedGuest();
        if (guest == null) {
            return;
        }
        new GuestDialog(this, context.guestService(), guest).setVisible(true);
        refresh();
    }
}
