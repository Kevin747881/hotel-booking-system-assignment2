package com.cjlu.hotel.ui;

import com.cjlu.hotel.exception.HotelException;
import com.cjlu.hotel.service.RoomService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

public class RoomDialog extends JDialog {

    private final RoomService roomService;
    private final JTextField numberField = new JTextField();
    private final JComboBox<String> typeField =
            new JComboBox<>(new String[]{"SINGLE", "DOUBLE", "SUITE", "DELUXE"});

    public RoomDialog(Component owner, RoomService roomService) {
        super(javax.swing.SwingUtilities.getWindowAncestor(owner), "Add room",
                ModalityType.APPLICATION_MODAL);
        this.roomService = roomService;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(470, 300);
        setResizable(false);
        setLocationRelativeTo(owner);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(24, 26, 20, 26));

        JLabel title = new JLabel("Add a room");
        title.setFont(UiTheme.HEADING);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        form.add(label("Room number"));
        form.add(Box.createVerticalStrut(6));
        numberField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        form.add(numberField);
        form.add(Box.createVerticalStrut(14));
        form.add(label("Room type"));
        form.add(Box.createVerticalStrut(6));
        typeField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        form.add(typeField);
        root.add(form, BorderLayout.CENTER);

        JButton cancel = UiTheme.secondaryButton("Cancel");
        cancel.addActionListener(event -> dispose());
        JButton save = UiTheme.primaryButton("Add room");
        save.addActionListener(event -> saveRoom());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(save);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(save);
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.SMALL.deriveFont(java.awt.Font.BOLD));
        label.setForeground(UiTheme.TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void saveRoom() {
        try {
            roomService.addRoom(numberField.getText(), (String) typeField.getSelectedItem());
            dispose();
        } catch (HotelException error) {
            UiUtils.showError(this, error);
        }
    }
}
