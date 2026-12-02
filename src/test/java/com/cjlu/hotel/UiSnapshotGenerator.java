package com.cjlu.hotel;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.database.DatabaseManager;
import com.cjlu.hotel.model.Guest;
import com.cjlu.hotel.model.Room;
import com.cjlu.hotel.model.Staff;
import com.cjlu.hotel.ui.BookingDialog;
import com.cjlu.hotel.ui.LoginFrame;
import com.cjlu.hotel.ui.MainFrame;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Developer utility for deterministic report screenshots. It is not a JUnit
 * test and is never exercised by the application's normal startup path.
 */
public final class UiSnapshotGenerator {

    private UiSnapshotGenerator() {
    }

    public static void main(String[] args) throws Exception {
        Path output = Path.of("report-assets", "screenshots");
        Files.createDirectories(output);
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

        DatabaseManager database = DatabaseManager.createForUrl(
                "jdbc:derby:memory:uiSnapshot;create=true");
        ApplicationContext context = new ApplicationContext(database);
        seedDemoData(context);
        Staff staff = context.authService().login("admin", "admin123");

        SwingUtilities.invokeAndWait(() -> {
            LoginFrame login = new LoginFrame(context);
            paint(login, output.resolve("login.png"));
            login.dispose();

            MainFrame main = new MainFrame(context, staff);
            paint(main, output.resolve("dashboard.png"));
            showSection(main, "Bookings");
            paint(main, output.resolve("bookings.png"));
            showSection(main, "Reports");
            paint(main, output.resolve("reports.png"));

            BookingDialog dialog = new BookingDialog(main, context);
            dialog.setModal(false);
            dialog.setVisible(true);
            dialog.validate();
            paintVisible(dialog, output.resolve("booking-step-1.png"));
            JTable guestTable = findVisibleTable(dialog);
            if (guestTable != null && guestTable.getRowCount() > 0) {
                guestTable.setRowSelectionInterval(0, 0);
                clickButton(dialog, "Continue to dates");
                paintVisible(dialog, output.resolve("booking-step-2.png"));
            }
            dialog.dispose();
            main.dispose();
        });
    }

    private static void seedDemoData(ApplicationContext context) {
        Guest emma = context.guestService().registerGuest(
                "Emma Chen", "138-6688-2100", "PASSPORT-2088", "emma.chen@example.com");
        Guest noah = context.guestService().registerGuest(
                "Noah Williams", "139-2020-7711", "PASSPORT-6190", "noah.w@example.com");
        Room doubleRoom = context.roomService().listRooms().get(2);
        Room suite = context.roomService().listRooms().get(4);

        var checkedIn = context.bookingService().createBooking(
                emma.getId(), doubleRoom.getRoomId(),
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(4));
        context.bookingService().checkIn(checkedIn.getBookingId());
        context.bookingService().createBooking(
                noah.getId(), suite.getRoomId(),
                LocalDate.now().plusDays(5), LocalDate.now().plusDays(7));
    }

    private static void paint(JFrame frame, Path target) {
        frame.setVisible(true);
        frame.validate();
        BufferedImage image = new BufferedImage(
                frame.getWidth(), frame.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        frame.paintAll(graphics);
        graphics.dispose();
        write(image, target);
        frame.setVisible(false);
    }

    private static void paintVisible(JDialog dialog, Path target) {
        BufferedImage image = new BufferedImage(
                dialog.getWidth(), dialog.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        dialog.paintAll(graphics);
        graphics.dispose();
        write(image, target);
    }

    private static void write(BufferedImage image, Path target) {
        try {
            ImageIO.write(image, "png", target.toFile());
        } catch (IOException e) {
            throw new IllegalStateException("Could not save screenshot " + target, e);
        }
    }

    private static void showSection(MainFrame frame, String text) {
        clickButton(frame, text);
        frame.validate();
    }

    private static void clickButton(Container root, String text) {
        for (Component component : root.getComponents()) {
            if (component instanceof AbstractButton button && text.equals(button.getText())) {
                button.doClick();
                return;
            }
            if (component instanceof Container child) {
                clickButton(child, text);
            }
        }
    }

    private static JTable findVisibleTable(Container root) {
        for (Component component : root.getComponents()) {
            if (component instanceof JTable table && table.isShowing()) {
                return table;
            }
            if (component instanceof Container child) {
                JTable nested = findVisibleTable(child);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }
}
