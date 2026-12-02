package com.cjlu.hotel.model;

public class Invoice implements Payable {

    private static final double TAX_RATE = 0.10;

    private final String invoiceId;
    private final String bookingId;
    private final double roomCharge;
    private final double serviceCharge;

    public Invoice(String invoiceId, String bookingId, double roomCharge, double serviceCharge) {
        this.invoiceId = invoiceId;
        this.bookingId = bookingId;
        this.roomCharge = roomCharge;
        this.serviceCharge = serviceCharge;
    }

    public double getTaxAmount() {
        return (roomCharge + serviceCharge) * TAX_RATE;
    }

    @Override
    public double calculateAmount() {
        return roomCharge + serviceCharge + getTaxAmount();
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public double getRoomCharge() {
        return roomCharge;
    }

    public double getServiceCharge() {
        return serviceCharge;
    }

    @Override
    public String toString() {
        return String.format(
                "Invoice %s (booking %s): room=$%.2f + service=$%.2f + tax=$%.2f = TOTAL $%.2f",
                invoiceId, bookingId, roomCharge, serviceCharge, getTaxAmount(), calculateAmount());
    }
}
