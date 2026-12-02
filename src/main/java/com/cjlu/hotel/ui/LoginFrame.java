package com.cjlu.hotel.ui;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.model.Staff;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {

    private final ApplicationContext context;
    private final JTextField usernameField = new JTextField("admin");
    private final JPasswordField passwordField = new JPasswordField("admin123");
    private final JLabel errorLabel = new JLabel(" ");

    public LoginFrame(ApplicationContext context) {
        super("Hotel Booking System - Staff Login");
        this.context = context;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(980, 640);
        setLocationRelativeTo(null);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        root.add(createBrandPanel(), BorderLayout.WEST);
        root.add(createLoginPanel(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(430, 640));
        panel.setBackground(UiTheme.NAVY);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(72, 56, 60, 50));

        JLabel mark = new JLabel("HBS");
        mark.setOpaque(true);
        mark.setBackground(UiTheme.GOLD);
        mark.setForeground(UiTheme.NAVY);
        mark.setFont(new Font("Segoe UI", Font.BOLD, 20));
        mark.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        mark.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel("<html>Hospitality,<br>organized.</html>");
        title.setForeground(Color.WHITE);
        title.setFont(UiTheme.TITLE.deriveFont(38f));
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel copy = new JLabel("<html>Manage rooms, guests, reservations<br>and invoices from one workspace.</html>");
        copy.setForeground(new Color(203, 213, 225));
        copy.setFont(UiTheme.BODY.deriveFont(15f));
        copy.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(mark);
        panel.add(Box.createVerticalStrut(58));
        panel.add(title);
        panel.add(Box.createVerticalStrut(20));
        panel.add(copy);
        panel.add(Box.createVerticalGlue());

        JLabel footer = UiTheme.mutedLabel("COMP603 / ENSE600  |  Project 2");
        footer.setForeground(new Color(148, 163, 184));
        footer.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(footer);
        return panel;
    }

    private JPanel createLoginPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UiTheme.BACKGROUND);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UiTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(42, 48, 42, 48)));

        JLabel title = new JLabel("Staff sign in");
        title.setFont(UiTheme.TITLE);
        title.setForeground(UiTheme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = UiTheme.mutedLabel("Use the account provided for the front desk.");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        usernameField.setFont(UiTheme.BODY);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setFont(UiTheme.BODY);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JLabel usernameLabel = fieldLabel("Username");
        JLabel passwordLabel = fieldLabel("Password");

        JButton loginButton = UiTheme.primaryButton("Sign in");
        loginButton.setAlignmentX(LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.addActionListener(event -> attemptLogin());
        passwordField.addActionListener(event -> attemptLogin());

        errorLabel.setForeground(UiTheme.DANGER);
        errorLabel.setFont(UiTheme.SMALL);
        errorLabel.setHorizontalAlignment(SwingConstants.LEFT);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel demo = UiTheme.mutedLabel("Demo credentials: admin / admin123");
        demo.setAlignmentX(LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(32));
        card.add(usernameLabel);
        card.add(Box.createVerticalStrut(7));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(18));
        card.add(passwordLabel);
        card.add(Box.createVerticalStrut(7));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(10));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(18));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(18));
        card.add(demo);
        card.setPreferredSize(new Dimension(430, 470));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(20, 40, 20, 40);
        wrapper.add(card, constraints);
        return wrapper;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.SMALL.deriveFont(Font.BOLD));
        label.setForeground(UiTheme.TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void attemptLogin() {
        try {
            Staff staff = context.authService().login(usernameField.getText(),
                    new String(passwordField.getPassword()));
            dispose();
            new MainFrame(context, staff).setVisible(true);
        } catch (RuntimeException error) {
            errorLabel.setText(error.getMessage());
            passwordField.selectAll();
            passwordField.requestFocusInWindow();
        }
    }
}
