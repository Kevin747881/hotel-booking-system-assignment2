package com.cjlu.hotel.dao;

import com.cjlu.hotel.database.DatabaseManager;
import com.cjlu.hotel.model.Invoice;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcInvoiceDao implements InvoiceDao {

    private final DatabaseManager database;

    public JdbcInvoiceDao(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public List<Invoice> findAll() {
        return database.withConnection(connection -> {
            List<Invoice> invoices = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT invoice_id, booking_id, room_charge, service_charge "
                            + "FROM invoices ORDER BY issued_at, invoice_id");
                    ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    invoices.add(map(result));
                }
            }
            return invoices;
        });
    }

    @Override
    public Optional<Invoice> findById(String id) {
        return database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT invoice_id, booking_id, room_charge, service_charge "
                            + "FROM invoices WHERE invoice_id = ?")) {
                statement.setString(1, id);
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? Optional.of(map(result)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public void save(Invoice invoice) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO invoices "
                            + "(invoice_id, booking_id, room_charge, service_charge) VALUES (?, ?, ?, ?)")) {
                statement.setString(1, invoice.getInvoiceId());
                statement.setString(2, invoice.getBookingId());
                statement.setBigDecimal(3, java.math.BigDecimal.valueOf(invoice.getRoomCharge()));
                statement.setBigDecimal(4, java.math.BigDecimal.valueOf(invoice.getServiceCharge()));
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void update(Invoice invoice) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE invoices SET room_charge = ?, service_charge = ? WHERE invoice_id = ?")) {
                statement.setBigDecimal(1, java.math.BigDecimal.valueOf(invoice.getRoomCharge()));
                statement.setBigDecimal(2, java.math.BigDecimal.valueOf(invoice.getServiceCharge()));
                statement.setString(3, invoice.getInvoiceId());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void delete(String id) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM invoices WHERE invoice_id = ?")) {
                statement.setString(1, id);
                statement.executeUpdate();
            }
            return null;
        });
    }

    private Invoice map(ResultSet result) throws SQLException {
        return new Invoice(
                result.getString("invoice_id"),
                result.getString("booking_id"),
                result.getBigDecimal("room_charge").doubleValue(),
                result.getBigDecimal("service_charge").doubleValue());
    }
}
