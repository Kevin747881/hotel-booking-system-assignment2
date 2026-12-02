package com.cjlu.hotel.dao;

import com.cjlu.hotel.database.DatabaseManager;
import com.cjlu.hotel.model.Guest;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcGuestDao implements GuestDao {

    private final DatabaseManager database;

    public JdbcGuestDao(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public List<Guest> findAll() {
        return database.withConnection(connection -> {
            List<Guest> guests = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT guest_id, name, phone, id_number, email FROM guests ORDER BY guest_id");
                    ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    guests.add(map(result));
                }
            }
            return guests;
        });
    }

    @Override
    public Optional<Guest> findById(String id) {
        return database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT guest_id, name, phone, id_number, email FROM guests WHERE guest_id = ?")) {
                statement.setString(1, id);
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? Optional.of(map(result)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public void save(Guest guest) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO guests (guest_id, name, phone, id_number, email) VALUES (?, ?, ?, ?, ?)")) {
                statement.setString(1, guest.getId());
                statement.setString(2, guest.getName());
                statement.setString(3, guest.getPhone());
                statement.setString(4, guest.getIdNumber());
                statement.setString(5, guest.getEmail());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void update(Guest guest) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE guests SET name = ?, phone = ?, id_number = ?, email = ? WHERE guest_id = ?")) {
                statement.setString(1, guest.getName());
                statement.setString(2, guest.getPhone());
                statement.setString(3, guest.getIdNumber());
                statement.setString(4, guest.getEmail());
                statement.setString(5, guest.getId());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void delete(String id) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM guests WHERE guest_id = ?")) {
                statement.setString(1, id);
                statement.executeUpdate();
            }
            return null;
        });
    }

    private Guest map(ResultSet result) throws SQLException {
        return new Guest(
                result.getString("guest_id"),
                result.getString("name"),
                result.getString("phone"),
                result.getString("id_number"),
                result.getString("email"));
    }
}
