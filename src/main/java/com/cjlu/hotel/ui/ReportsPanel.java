package com.cjlu.hotel.ui;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.model.Invoice;
import com.cjlu.hotel.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ReportsPanel extends JPanel {

    private final ApplicationContext context;
    private final DefaultTableModel invoiceModel = UiUtils.readOnlyModel(
            "Invoice", "Booking", "Room charge", "Service", "Tax", "Total");
    private final JTable invoiceTable = new JTable(invoiceModel);
    private final JLabel summaryLabel = new JLabel();

    public ReportsPanel(ApplicationContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND);
        add(createHeader(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        JLabel title = new JLabel("Operational reports");
        title.setFont(UiTheme.HEADING);
        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(title);
        text.add(UiTheme.mutedLabel("Revenue totals use the room charge, 5% service and 10% tax."));
        wrapper.add(text, BorderLayout.WEST);

        JButton export = UiTheme.primaryButton("Export report");
        export.addActionListener(event -> exportReport());
        wrapper.add(export, BorderLayout.EAST);
        return wrapper;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        JPanel summaryCard = new JPanel(new GridLayout(1, 3, 14, 0));
        summaryCard.setOpaque(false);
        summaryCard.add(summaryCard("FINANCIAL SUMMARY", summaryLabel));
        summaryCard.add(summaryCard("REVENUE RULE",
                UiTheme.mutedLabel("<html>Room charge + 5% service<br>+ 10% tax</html>")));
        summaryCard.add(summaryCard("PERSISTENCE",
                UiTheme.mutedLabel("<html>Apache Derby Embedded<br>JDBC / DAO layer</html>")));
        body.add(summaryCard, BorderLayout.NORTH);

        JPanel tableCard = new JPanel(new BorderLayout(0, 12));
        tableCard.setBackground(UiTheme.SURFACE);
        tableCard.setBorder(UiTheme.cardBorder());
        JLabel heading = new JLabel("Issued invoices");
        heading.setFont(UiTheme.SUBHEADING);
        tableCard.add(heading, BorderLayout.NORTH);
        UiUtils.styleTable(invoiceTable);
        invoiceTable.setFillsViewportHeight(true);
        tableCard.add(UiUtils.tableScroll(invoiceTable), BorderLayout.CENTER);
        body.add(tableCard, BorderLayout.CENTER);
        return body;
    }

    private JPanel summaryCard(String title, JLabel content) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UiTheme.SURFACE);
        card.setBorder(UiTheme.cardBorder());
        JLabel label = UiTheme.mutedLabel(title);
        label.setFont(UiTheme.SMALL.deriveFont(java.awt.Font.BOLD));
        content.setForeground(UiTheme.TEXT);
        card.add(label);
        card.add(Box.createVerticalStrut(14));
        card.add(content);
        return card;
    }

    public void refresh() {
        ReportService.HotelSummary summary = context.reportService().getSummary();
        summaryLabel.setText("<html><b>" + UiUtils.money(summary.totalRevenue())
                + "</b><br>" + summary.invoiceCount() + " invoices</html>");
        invoiceModel.setRowCount(0);
        List<Invoice> invoices = context.reportService().listInvoices();
        for (Invoice invoice : invoices) {
            invoiceModel.addRow(new Object[]{
                    invoice.getInvoiceId(),
                    invoice.getBookingId(),
                    UiUtils.money(invoice.getRoomCharge()),
                    UiUtils.money(invoice.getServiceCharge()),
                    UiUtils.money(invoice.getTaxAmount()),
                    UiUtils.money(invoice.calculateAmount())
            });
        }
    }

    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export hotel operations report");
        chooser.setSelectedFile(new java.io.File("hotel-report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path target = chooser.getSelectedFile().toPath();
        try {
            ReportService.HotelSummary summary = context.reportService().getSummary();
            StringBuilder output = new StringBuilder();
            output.append("Metric,Value\n");
            output.append("Total rooms,").append(summary.totalRooms()).append('\n');
            output.append("Occupied rooms,").append(summary.occupiedRooms()).append('\n');
            output.append("Occupancy rate,").append(String.format("%.2f%%", summary.occupancyRate())).append('\n');
            output.append("Active bookings,").append(summary.activeBookings()).append('\n');
            output.append("Invoices,").append(summary.invoiceCount()).append('\n');
            output.append("Total revenue,").append(String.format("%.2f", summary.totalRevenue())).append('\n');
            Files.writeString(target, output.toString(), StandardCharsets.UTF_8);
            UiUtils.showInfo(this, "Report exported to:\n" + target.toAbsolutePath());
        } catch (IOException error) {
            UiUtils.showError(this, error);
        }
    }
}
