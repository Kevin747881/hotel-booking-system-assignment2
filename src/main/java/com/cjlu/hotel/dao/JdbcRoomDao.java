package com.cjlu.hotel.dao;

import com.cjlu.hotel.database.DatabaseManager;
import com.cjlu.hotel.model.Room;
import com.cjlu.hotel.model.RoomFactory;
import com.cjlu.hotel.model.RoomStatus;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcRoomDao implements RoomDao {

    private final DatabaseManager database;

    public JdbcRoomDao(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public List<Room> findAll() {
        return database.withConnection(connection -> {
            List<Room> rooms = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT room_id, room_number, room_type, status FROM rooms ORDER BY room_id");
                    ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    rooms.add(map(result));
                }
            }
            return rooms;
        });
    }

    @Override
    public Optional<Room> findById(String id) {
        return database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT room_id, room_number, room_type, status FROM rooms WHERE room_id = ?")) {
                statement.setString(1, id);
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? Optional.of(map(result)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public void save(Room room) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO rooms (room_id, room_number, room_type, status) VALUES (?, ?, ?, ?)")) {
                statement.setString(1, room.getRoomId());
                statement.setString(2, room.getRoomNumber());
                statement.setString(3, room.getRoomType());
                statement.setString(4, room.getStatus().name());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void update(Room room) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE rooms SET room_number = ?, room_type = ?, status = ? WHERE room_id = ?")) {
                statement.setString(1, room.getRoomNumber());
                statement.setString(2, room.getRoomType());
                statement.setString(3, room.getStatus().name());
                statement.setString(4, room.getRoomId());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void delete(String id) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM rooms WHERE room_id = ?")) {
                statement.setString(1, id);
                statement.executeUpdate();
            }
            return null;
        });
    }

    private Room map(ResultSet result) throws SQLException {
        return RoomFactory.create(
                result.getString("room_id"),
                result.getString("room_number"),
                result.getString("room_type"),
                RoomStatus.valueOf(result.getString("status")));
    }
}
