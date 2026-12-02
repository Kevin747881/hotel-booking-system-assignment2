package com.cjlu.hotel.dao;

import com.cjlu.hotel.database.DatabaseManager;
import com.cjlu.hotel.model.Booking;
import com.cjlu.hotel.model.BookingStatus;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBookingDao implements BookingDao {

    private final DatabaseManager database;

    public JdbcBookingDao(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public List<Booking> findAll() {
        return database.withConnection(connection -> {
            List<Booking> bookings = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT booking_id, guest_id, room_id, check_in, check_out, status "
                            + "FROM bookings ORDER BY check_in, booking_id");
                    ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    bookings.add(map(result));
                }
            }
            return bookings;
        });
    }

    @Override
    public Optional<Booking> findById(String id) {
        return database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT booking_id, guest_id, room_id, check_in, check_out, status "
                            + "FROM bookings WHERE booking_id = ?")) {
                statement.setString(1, id);
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? Optional.of(map(result)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public void save(Booking booking) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO bookings "
                            + "(booking_id, guest_id, room_id, check_in, check_out, status) "
                            + "VALUES (?, ?, ?, ?, ?, ?)")) {
                statement.setString(1, booking.getBookingId());
                statement.setString(2, booking.getGuestId());
                statement.setString(3, booking.getRoomId());
                statement.setDate(4, Date.valueOf(booking.getCheckIn()));
                statement.setDate(5, Date.valueOf(booking.getCheckOut()));
                statement.setString(6, booking.getStatus().name());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void update(Booking booking) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE bookings SET guest_id = ?, room_id = ?, check_in = ?, check_out = ?, status = ? "
                            + "WHERE booking_id = ?")) {
                statement.setString(1, booking.getGuestId());
                statement.setString(2, booking.getRoomId());
                statement.setDate(3, Date.valueOf(booking.getCheckIn()));
                statement.setDate(4, Date.valueOf(booking.getCheckOut()));
                statement.setString(5, booking.getStatus().name());
                statement.setString(6, booking.getBookingId());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void delete(String id) {
        database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM bookings WHERE booking_id = ?")) {
                statement.setString(1, id);
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public boolean hasOverlappingActiveBooking(String roomId, LocalDate checkIn, LocalDate checkOut) {
        return database.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT COUNT(*) FROM bookings "
                            + "WHERE room_id = ? AND status IN ('RESERVED', 'CHECKED_IN') "
                            + "AND check_in <= ? AND check_out >= ?")) {
                statement.setString(1, roomId);
                statement.setDate(2, Date.valueOf(checkIn));
                statement.setDate(3, Date.valueOf(checkOut));
                try (ResultSet result = statement.executeQuery()) {
                    result.next();
                    return result.getInt(1) > 0;
                }
            }
        });
    }

    private Booking map(ResultSet result) throws SQLException {
        return new Booking(
                result.getString("booking_id"),
                result.getString("guest_id"),
                result.getString("room_id"),
                result.getDate("check_in").toLocalDate(),
                result.getDate("check_out").toLocalDate(),
                BookingStatus.valueOf(result.getString("status")));
    }
}
