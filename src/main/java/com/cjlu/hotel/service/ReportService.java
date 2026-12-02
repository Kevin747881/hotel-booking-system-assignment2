package com.cjlu.hotel.service;

import com.cjlu.hotel.dao.BookingDao;
import com.cjlu.hotel.dao.InvoiceDao;
import com.cjlu.hotel.dao.RoomDao;
import com.cjlu.hotel.model.BookingStatus;
import com.cjlu.hotel.model.Invoice;
import com.cjlu.hotel.model.Room;
import com.cjlu.hotel.model.RoomStatus;

import java.util.List;

public class ReportService {

    private final RoomDao roomDao;
    private final InvoiceDao invoiceDao;
    private final BookingDao bookingDao;

    public ReportService(RoomDao roomDao, InvoiceDao invoiceDao, BookingDao bookingDao) {
        this.roomDao = roomDao;
        this.invoiceDao = invoiceDao;
        this.bookingDao = bookingDao;
    }

    public HotelSummary getSummary() {
        List<Room> rooms = roomDao.findAll();
        List<Invoice> invoices = invoiceDao.findAll();
        int occupied = (int) rooms.stream().filter(room -> room.getStatus() == RoomStatus.OCCUPIED).count();
        int maintenance = (int) rooms.stream()
                .filter(room -> room.getStatus() == RoomStatus.MAINTENANCE).count();
        double occupancyRate = rooms.isEmpty() ? 0 : occupied * 100.0 / rooms.size();
        long activeBookings = bookingDao.findAll().stream()
                .filter(booking -> booking.getStatus() == BookingStatus.RESERVED
                        || booking.getStatus() == BookingStatus.CHECKED_IN)
                .count();
        double revenue = invoices.stream().mapToDouble(Invoice::calculateAmount).sum();
        return new HotelSummary(rooms.size(), occupied, maintenance, occupancyRate,
                activeBookings, revenue, invoices.size());
    }

    public List<Invoice> listInvoices() {
        return invoiceDao.findAll();
    }

    public record HotelSummary(int totalRooms, int occupiedRooms, int maintenanceRooms,
            double occupancyRate, long activeBookings, double totalRevenue, int invoiceCount) {
    }
}
