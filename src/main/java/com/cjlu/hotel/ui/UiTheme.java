package com.cjlu.hotel.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public final class UiTheme {

    public static final Color NAVY = new Color(15, 23, 42);
    public static final Color NAVY_LIGHT = new Color(30, 41, 59);
    public static final Color GOLD = new Color(212, 164, 76);
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(30, 41, 59);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color SUCCESS = new Color(22, 128, 91);
    public static final Color DANGER = new Color(190, 55, 55);
    public static final Color INFO = new Color(37, 99, 235);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font HEADING = new Font("Segoe UI", Font.BOLD, 21);
    public static final Font SUBHEADING = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private UiTheme() {
    }

    public static JButton primaryButton(String text) {
        return button(text, NAVY, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        return button(text, new Color(235, 239, 245), TEXT);
    }

    public static JButton dangerButton(String text) {
        return button(text, new Color(254, 237, 237), DANGER);
    }

    public static JButton button(String text, Color background, Color foreground) {
        JButton button = new FlatButton(text);
        button.setFont(BODY.deriveFont(Font.BOLD));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(18, 20, 18, 20));
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL);
        label.setForeground(MUTED);
        return label;
    }

    private static final class FlatButton extends JButton {
        private FlatButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
        }

        @Override
        protected void paintComponent(java.awt.Graphics graphics) {
            Graphics2D copy = (Graphics2D) graphics.create();
            copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color color = getBackground();
            if (getModel().isPressed()) {
                color = mix(color, Color.BLACK, 0.12);
            } else if (getModel().isRollover()) {
                color = mix(color, Color.WHITE, 0.10);
            }
            copy.setColor(color);
            copy.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            copy.setColor(new Color(255, 255, 255, 28));
            copy.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            copy.dispose();
            super.paintComponent(graphics);
        }

        private Color mix(Color first, Color second, double ratio) {
            return new Color(
                    (int) (first.getRed() * (1 - ratio) + second.getRed() * ratio),
                    (int) (first.getGreen() * (1 - ratio) + second.getGreen() * ratio),
                    (int) (first.getBlue() * (1 - ratio) + second.getBlue() * ratio));
        }
    }
}
