package com.cjlu.hotel.database;

import com.cjlu.hotel.model.RoomFactory;
import com.cjlu.hotel.model.RoomStatus;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class SchemaInitializer {

    private final DatabaseManager database;

    public SchemaInitializer(DatabaseManager database) {
        this.database = database;
    }

    public void initialize() {
        database.inTransaction(() -> database.withConnection(connection -> {
                createTables(connection);
                seedDefaultAccount(connection);
                seedDefaultRooms(connection);
                return null;
        }));
    }

    private void createTables(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            if (!tableExists(connection, "STAFF")) {
                statement.executeUpdate("""
                        CREATE TABLE staff (
                            staff_id VARCHAR(12) PRIMARY KEY,
                            name VARCHAR(100) NOT NULL,
                            phone VARCHAR(40) NOT NULL,
                            username VARCHAR(50) NOT NULL UNIQUE,
                            password VARCHAR(120) NOT NULL
                        )
                        """);
            }
            if (!tableExists(connection, "GUESTS")) {
                statement.executeUpdate("""
                        CREATE TABLE guests (
                            guest_id VARCHAR(12) PRIMARY KEY,
                            name VARCHAR(100) NOT NULL,
                            phone VARCHAR(40) NOT NULL,
                            id_number VARCHAR(80) NOT NULL UNIQUE,
                            email VARCHAR(160) NOT NULL
                        )
                        """);
            }
            if (!tableExists(connection, "ROOMS")) {
                statement.executeUpdate("""
                        CREATE TABLE rooms (
                            room_id VARCHAR(12) PRIMARY KEY,
                            room_number VARCHAR(20) NOT NULL UNIQUE,
                            room_type VARCHAR(20) NOT NULL,
                            status VARCHAR(20) NOT NULL
                        )
                        """);
            }
            if (!tableExists(connection, "BOOKINGS")) {
                statement.executeUpdate("""
                        CREATE TABLE bookings (
                            booking_id VARCHAR(12) PRIMARY KEY,
                            guest_id VARCHAR(12) NOT NULL,
                            room_id VARCHAR(12) NOT NULL,
                            check_in DATE NOT NULL,
                            check_out DATE NOT NULL,
                            status VARCHAR(20) NOT NULL,
                            CONSTRAINT fk_booking_guest FOREIGN KEY (guest_id) REFERENCES guests(guest_id),
                            CONSTRAINT fk_booking_room FOREIGN KEY (room_id) REFERENCES rooms(room_id),
                            CONSTRAINT ck_booking_dates CHECK (check_out > check_in)
                        )
                        """);
            }
            if (!tableExists(connection, "INVOICES")) {
                statement.executeUpdate("""
                        CREATE TABLE invoices (
                            invoice_id VARCHAR(12) PRIMARY KEY,
                            booking_id VARCHAR(12) NOT NULL UNIQUE,
                            room_charge DECIMAL(12,2) NOT NULL,
                            service_charge DECIMAL(12,2) NOT NULL,
                            issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_invoice_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
                        )
                        """);
            }
        }
    }

    private boolean tableExists(Connection connection, String tableName) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet tables = metadata.getTables(null, "APP", tableName, new String[]{"TABLE"})) {
            return tables.next();
        }
    }

    private void seedDefaultAccount(Connection connection) throws SQLException {
        if (count(connection, "staff") > 0) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO staff (staff_id, name, phone, username, password) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, "S-001");
            statement.setString(2, "Administrator");
            statement.setString(3, "N/A");
            statement.setString(4, "admin");
            statement.setString(5, "admin123");
            statement.executeUpdate();
        }
    }

    private void seedDefaultRooms(Connection connection) throws SQLException {
        if (count(connection, "rooms") > 0) {
            return;
        }
        List<String[]> rooms = List.of(
                new String[]{"R-001", "101", "SINGLE"},
                new String[]{"R-002", "102", "SINGLE"},
                new String[]{"R-003", "201", "DOUBLE"},
                new String[]{"R-004", "202", "DOUBLE"},
                new String[]{"R-005", "301", "SUITE"},
                new String[]{"R-006", "401", "DELUXE"});
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO rooms (room_id, room_number, room_type, status) VALUES (?, ?, ?, ?)")) {
            for (String[] room : rooms) {
                RoomFactory.create(room[0], room[1], room[2], RoomStatus.AVAILABLE);
                statement.setString(1, room[0]);
                statement.setString(2, room[1]);
                statement.setString(3, room[2]);
                statement.setString(4, RoomStatus.AVAILABLE.name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private int count(Connection connection, String tableName) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            result.next();
            return result.getInt(1);
        }
    }
}
