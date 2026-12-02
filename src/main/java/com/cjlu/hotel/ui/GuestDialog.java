package com.cjlu.hotel.ui;

import com.cjlu.hotel.exception.HotelException;
import com.cjlu.hotel.model.Guest;
import com.cjlu.hotel.service.GuestService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public class GuestDialog extends JDialog {

    private final GuestService guestService;
    private final Guest existing;
    private final JTextField nameField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField idField = new JTextField();
    private final JTextField emailField = new JTextField();

    public GuestDialog(Component owner, GuestService guestService, Guest existing) {
        super(javax.swing.SwingUtilities.getWindowAncestor(owner),
                existing == null ? "Register guest" : "Edit guest", ModalityType.APPLICATION_MODAL);
        this.guestService = guestService;
        this.existing = existing;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(560, 400);
        setResizable(false);
        setLocationRelativeTo(owner);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        JLabel title = new JLabel(existing == null ? "Register a guest" : "Edit guest details");
        title.setFont(UiTheme.HEADING);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 12, 10));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(22, 0, 12, 0));
        addField(form, "Full name", nameField);
        addField(form, "Phone", phoneField);
        addField(form, "ID or passport", idField);
        addField(form, "Email", emailField);
        root.add(form, BorderLayout.CENTER);

        if (existing != null) {
            nameField.setText(existing.getName());
            phoneField.setText(existing.getPhone());
            idField.setText(existing.getIdNumber());
            emailField.setText(existing.getEmail());
        }

        JButton cancel = UiTheme.secondaryButton("Cancel");
        cancel.addActionListener(event -> dispose());
        JButton save = UiTheme.primaryButton(existing == null ? "Register guest" : "Save changes");
        save.addActionListener(event -> saveGuest());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(save);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(save);
    }

    private void addField(JPanel form, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.SMALL.deriveFont(java.awt.Font.BOLD));
        form.add(label);
        field.setPreferredSize(new Dimension(240, 34));
        form.add(field);
    }

    private void saveGuest() {
        try {
            if (existing == null) {
                guestService.registerGuest(nameField.getText(), phoneField.getText(),
                        idField.getText(), emailField.getText());
            } else {
                guestService.updateGuest(existing.getId(), nameField.getText(), phoneField.getText(),
                        idField.getText(), emailField.getText());
            }
            dispose();
        } catch (HotelException error) {
            UiUtils.showError(this, error);
        }
    }
}
