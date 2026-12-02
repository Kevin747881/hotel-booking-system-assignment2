package com.cjlu.hotel.ui;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.model.Staff;
import com.cjlu.hotel.observer.HotelEventListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final ApplicationContext context;
    private final JPanel cardPanel = new JPanel(new CardLayout());
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private final DashboardPanel dashboardPanel;
    private final RoomsPanel roomsPanel;
    private final GuestsPanel guestsPanel;
    private final BookingsPanel bookingsPanel;
    private final ReportsPanel reportsPanel;
    private final HotelEventListener eventListener;

    public MainFrame(ApplicationContext context, Staff staff) {
        super("Hotel Booking System");
        this.context = context;
        dashboardPanel = new DashboardPanel(context, this::showCard, this::openNewBooking);
        roomsPanel = new RoomsPanel(context);
        guestsPanel = new GuestsPanel(context);
        bookingsPanel = new BookingsPanel(context);
        reportsPanel = new ReportsPanel(context);
        eventListener = event -> refreshAll();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1320, 820);
        setLocationRelativeTo(null);
        buildUi(staff);
        registerEvents();
        showCard("Dashboard");
        refreshAll();
    }

    private void buildUi(Staff staff) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        root.add(createSidebar(staff), BorderLayout.WEST);
        root.add(createWorkspace(staff), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createSidebar(Staff staff) {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 720));
        sidebar.setBackground(UiTheme.NAVY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(30, 20, 24, 20));

        JLabel brand = new JLabel("HBS");
        brand.setOpaque(true);
        brand.setBackground(UiTheme.GOLD);
        brand.setForeground(UiTheme.NAVY);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 19));
        brand.setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 11));
        brand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel brandCopy = new JLabel("Front Desk");
        brandCopy.setForeground(Color.WHITE);
        brandCopy.setFont(UiTheme.SUBHEADING);
        brandCopy.setAlignmentX(LEFT_ALIGNMENT);
        brandCopy.setBorder(BorderFactory.createEmptyBorder(14, 0, 34, 0));

        sidebar.add(brand);
        sidebar.add(brandCopy);
        addNav(sidebar, "Dashboard", "Overview");
        addNav(sidebar, "Rooms", "Rooms");
        addNav(sidebar, "Guests", "Guests");
        addNav(sidebar, "Bookings", "Bookings");
        addNav(sidebar, "Reports", "Reports");
        sidebar.add(Box.createVerticalGlue());

        JLabel user = new JLabel("<html><b>" + staff.getName() + "</b><br><font color='#94a3b8'>Front desk staff</font></html>");
        user.setForeground(Color.WHITE);
        user.setFont(UiTheme.SMALL);
        user.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(user);
        sidebar.add(Box.createVerticalStrut(14));

        JButton logout = UiTheme.button("Sign out", new Color(38, 51, 71), Color.WHITE);
        logout.setAlignmentX(LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logout.addActionListener(event -> signOut());
        sidebar.add(logout);
        sidebar.add(Box.createVerticalStrut(8));

        JButton exit = UiTheme.button("Exit application", new Color(38, 51, 71), new Color(203, 213, 225));
        exit.setAlignmentX(LEFT_ALIGNMENT);
        exit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        exit.addActionListener(event -> dispose());
        sidebar.add(exit);
        return sidebar;
    }

    private void addNav(JPanel sidebar, String cardName, String label) {
        JButton button = UiTheme.button(label, UiTheme.NAVY, new Color(203, 213, 225));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.addActionListener(event -> showCard(cardName));
        navigationButtons.put(cardName, button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(5));
    }

    private JPanel createWorkspace(Staff staff) {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(UiTheme.BACKGROUND);
        workspace.add(createTopBar(staff), BorderLayout.NORTH);

        cardPanel.setBackground(UiTheme.BACKGROUND);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));
        cardPanel.add(dashboardPanel, "Dashboard");
        cardPanel.add(roomsPanel, "Rooms");
        cardPanel.add(guestsPanel, "Guests");
        cardPanel.add(bookingsPanel, "Bookings");
        cardPanel.add(reportsPanel, "Reports");
        workspace.add(cardPanel, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel createTopBar(Staff staff) {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UiTheme.SURFACE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 28, 16, 28)));
        JLabel title = new JLabel("Hotel Booking Workspace");
        title.setFont(UiTheme.SUBHEADING);
        title.setForeground(UiTheme.TEXT);
        JLabel account = UiTheme.mutedLabel("Signed in as " + staff.getName());
        top.add(title, BorderLayout.WEST);
        top.add(account, BorderLayout.EAST);
        return top;
    }

    private void registerEvents() {
        context.eventBus().subscribe(eventListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                context.eventBus().unsubscribe(eventListener);
            }

            @Override
            public void windowClosed(WindowEvent event) {
                context.eventBus().unsubscribe(eventListener);
            }
        });
    }

    private void showCard(String name) {
        ((CardLayout) cardPanel.getLayout()).show(cardPanel, name);
        navigationButtons.forEach((key, button) -> {
            boolean active = key.equals(name);
            button.setBackground(active ? UiTheme.NAVY_LIGHT : UiTheme.NAVY);
            button.setForeground(active ? Color.WHITE : new Color(203, 213, 225));
            button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        });
        if ("Dashboard".equals(name)) {
            dashboardPanel.refresh();
        } else if ("Rooms".equals(name)) {
            roomsPanel.refresh();
        } else if ("Guests".equals(name)) {
            guestsPanel.refresh();
        } else if ("Bookings".equals(name)) {
            bookingsPanel.refresh();
        } else if ("Reports".equals(name)) {
            reportsPanel.refresh();
        }
    }

    private void refreshAll() {
        dashboardPanel.refresh();
        roomsPanel.refresh();
        guestsPanel.refresh();
        bookingsPanel.refresh();
        reportsPanel.refresh();
    }

    private void openNewBooking() {
        showCard("Bookings");
        bookingsPanel.openNewBooking();
    }

    private void signOut() {
        dispose();
        new LoginFrame(context).setVisible(true);
    }
}
