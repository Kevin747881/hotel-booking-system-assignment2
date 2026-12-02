package com.cjlu.hotel.dao;

import com.cjlu.hotel.database.DatabaseManager;
import com.cjlu.hotel.model.Staff;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcStaffDao implements StaffDao {

    private final DatabaseManager database;

    public JdbcStaffDao(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public List<Staff> findAll() {
        return database.withConnection(connection -> {
            List<Staff> staff = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT staff_id, name, phone, username, password FROM staff ORDER BY staff_id");
                    ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    staff.add(map(result));
                }
            }
            return staff;
        });
    }

    @Override
    public Optional<Staff> findById(String id) {
        return database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT staff_id, name, phone, username, password FROM staff WHERE staff_id = ?")) {
                statement.setString(1, id);
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? Optional.of(map(result)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public Optional<Staff> findByUsername(String username) {
        return database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT staff_id, name, phone, username, password FROM staff WHERE LOWER(username) = LOWER(?)")) {
                statement.setString(1, username);
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? Optional.of(map(result)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public void save(Staff staff) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO staff (staff_id, name, phone, username, password) VALUES (?, ?, ?, ?, ?)")) {
                statement.setString(1, staff.getId());
                statement.setString(2, staff.getName());
                statement.setString(3, staff.getPhone());
                statement.setString(4, staff.getUsername());
                statement.setString(5, staff.getPassword());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void update(Staff staff) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE staff SET name = ?, phone = ?, username = ?, password = ? WHERE staff_id = ?")) {
                statement.setString(1, staff.getName());
                statement.setString(2, staff.getPhone());
                statement.setString(3, staff.getUsername());
                statement.setString(4, staff.getPassword());
                statement.setString(5, staff.getId());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void delete(String id) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM staff WHERE staff_id = ?")) {
                statement.setString(1, id);
                statement.executeUpdate();
            }
            return null;
        });
    }

    private Staff map(ResultSet result) throws SQLException {
        return new Staff(
                result.getString("staff_id"),
                result.getString("name"),
                result.getString("phone"),
                result.getString("username"),
                result.getString("password"));
    }
}
