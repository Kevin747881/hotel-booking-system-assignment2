package com.cjlu.hotel.service;

import com.cjlu.hotel.dao.BookingDao;
import com.cjlu.hotel.dao.GuestDao;
import com.cjlu.hotel.dao.InvoiceDao;
import com.cjlu.hotel.dao.RoomDao;
import com.cjlu.hotel.database.DatabaseManager;
import com.cjlu.hotel.exception.BookingNotFoundException;
import com.cjlu.hotel.exception.GuestNotFoundException;
import com.cjlu.hotel.exception.InvalidInputException;
import com.cjlu.hotel.exception.RoomNotAvailableException;
import com.cjlu.hotel.model.Booking;
import com.cjlu.hotel.model.BookingStatus;
import com.cjlu.hotel.model.Invoice;
import com.cjlu.hotel.model.Room;
import com.cjlu.hotel.model.RoomStatus;
import com.cjlu.hotel.observer.HotelEventBus;
import com.cjlu.hotel.observer.HotelEventType;
import com.cjlu.hotel.util.IdGenerator;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class BookingService {

    private static final double SERVICE_CHARGE_RATE = 0.05;

    private final BookingDao bookingDao;
    private final RoomDao roomDao;
    private final GuestDao guestDao;
    private final InvoiceDao invoiceDao;
    private final DatabaseManager database;
    private final HotelEventBus eventBus;

    public BookingService(BookingDao bookingDao, RoomDao roomDao, GuestDao guestDao,
            InvoiceDao invoiceDao, DatabaseManager database, HotelEventBus eventBus) {
        this.bookingDao = bookingDao;
        this.roomDao = roomDao;
        this.guestDao = guestDao;
        this.invoiceDao = invoiceDao;
        this.database = database;
        this.eventBus = eventBus;
    }

    public List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, String typeFilter) {
        validateDateRange(checkIn, checkOut);
        return roomDao.findAll().stream()
                .filter(room -> room.getStatus() != RoomStatus.MAINTENANCE)
                .filter(room -> typeFilter == null || typeFilter.isBlank()
                        || room.getRoomType().equalsIgnoreCase(typeFilter))
                .filter(room -> !bookingDao.hasOverlappingActiveBooking(
                        room.getRoomId(), checkIn, checkOut))
                .collect(Collectors.toList());
    }

    public Booking createBooking(String guestId, String roomId, LocalDate checkIn, LocalDate checkOut) {
        validateDateRange(checkIn, checkOut);
        Booking booking = database.inTransaction(() -> {
            guestDao.findById(guestId)
                    .orElseThrow(() -> new GuestNotFoundException("No guest with id " + guestId));
            Room room = roomDao.findById(roomId)
                    .orElseThrow(() -> new RoomNotAvailableException("No room with id " + roomId));
            if (room.getStatus() == RoomStatus.MAINTENANCE) {
                throw new RoomNotAvailableException("Room " + roomId + " is under maintenance.");
            }
            if (bookingDao.hasOverlappingActiveBooking(roomId, checkIn, checkOut)) {
                throw new RoomNotAvailableException(
                        "Room " + roomId + " is already booked for an overlapping date range.");
            }
            List<String> ids = bookingDao.findAll().stream().map(Booking::getBookingId)
                    .collect(Collectors.toList());
            Booking created = new Booking(IdGenerator.next("B-", ids, 4), guestId, roomId,
                    checkIn, checkOut, BookingStatus.RESERVED);
            bookingDao.save(created);
            return created;
        });
        eventBus.publish(HotelEventType.BOOKINGS_CHANGED);
        return booking;
    }

    public Booking checkIn(String bookingId) {
        Booking booking = database.inTransaction(() -> {
            Booking current = getBookingOrThrow(bookingId);
            requireStatus(current, BookingStatus.RESERVED, "checked in");
            current.setStatus(BookingStatus.CHECKED_IN);
            bookingDao.update(current);
            updateRoomStatus(current.getRoomId(), RoomStatus.OCCUPIED);
            return current;
        });
        eventBus.publish(HotelEventType.BOOKINGS_CHANGED);
        eventBus.publish(HotelEventType.ROOMS_CHANGED);
        return booking;
    }

    public Invoice checkOut(String bookingId) {
        Invoice invoice = database.inTransaction(() -> {
            Booking current = getBookingOrThrow(bookingId);
            requireStatus(current, BookingStatus.CHECKED_IN, "checked out");
            Room room = roomDao.findById(current.getRoomId())
                    .orElseThrow(() -> new RoomNotAvailableException(
                            "No room with id " + current.getRoomId()));
            double roomCharge = room.getNightlyRate() * current.nights();
            double serviceCharge = roomCharge * SERVICE_CHARGE_RATE;
            List<String> ids = invoiceDao.findAll().stream().map(Invoice::getInvoiceId)
                    .collect(Collectors.toList());
            Invoice created = new Invoice(IdGenerator.next("INV-", ids, 4), bookingId,
                    roomCharge, serviceCharge);
            invoiceDao.save(created);
            current.setStatus(BookingStatus.CHECKED_OUT);
            bookingDao.update(current);
            updateRoomStatus(current.getRoomId(), RoomStatus.AVAILABLE);
            return created;
        });
        eventBus.publish(HotelEventType.BOOKINGS_CHANGED);
        eventBus.publish(HotelEventType.ROOMS_CHANGED);
        eventBus.publish(HotelEventType.INVOICES_CHANGED);
        return invoice;
    }

    public void cancelBooking(String bookingId) {
        database.inTransaction(() -> {
            Booking booking = getBookingOrThrow(bookingId);
            if (booking.getStatus() == BookingStatus.CHECKED_OUT
                    || booking.getStatus() == BookingStatus.CANCELLED) {
                throw new InvalidInputException("Booking " + bookingId + " is already "
                        + booking.getStatus() + " and cannot be cancelled.");
            }
            boolean wasOccupying = booking.getStatus() == BookingStatus.CHECKED_IN;
            booking.setStatus(BookingStatus.CANCELLED);
            bookingDao.update(booking);
            if (wasOccupying) {
                updateRoomStatus(booking.getRoomId(), RoomStatus.AVAILABLE);
            }
            return null;
        });
        eventBus.publish(HotelEventType.BOOKINGS_CHANGED);
        eventBus.publish(HotelEventType.ROOMS_CHANGED);
    }

    public List<Booking> listBookings() {
        return bookingDao.findAll();
    }

    public List<Booking> listByGuest(String guestId) {
        return bookingDao.findAll().stream()
                .filter(booking -> booking.getGuestId().equals(guestId))
                .collect(Collectors.toList());
    }

    public List<Booking> listByStatus(BookingStatus status) {
        return bookingDao.findAll().stream()
                .filter(booking -> status == null || booking.getStatus() == status)
                .collect(Collectors.toList());
    }

    private void updateRoomStatus(String roomId, RoomStatus status) {
        Room room = roomDao.findById(roomId)
                .orElseThrow(() -> new RoomNotAvailableException("No room with id " + roomId));
        room.setStatus(status);
        roomDao.update(room);
    }

    private Booking getBookingOrThrow(String bookingId) {
        return bookingDao.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("No booking with id " + bookingId));
    }

    private void requireStatus(Booking booking, BookingStatus expected, String action) {
        if (booking.getStatus() != expected) {
            throw new InvalidInputException("Only a " + expected + " booking can be " + action
                    + " (current status: " + booking.getStatus() + ").");
        }
    }

    private void validateDateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new InvalidInputException("Check-in and check-out dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidInputException("Check-out date must be after check-in date.");
        }
        if (checkIn.isBefore(LocalDate.now().minusDays(1))) {
            throw new InvalidInputException("Check-in date cannot be in the past.");
        }
    }
}
