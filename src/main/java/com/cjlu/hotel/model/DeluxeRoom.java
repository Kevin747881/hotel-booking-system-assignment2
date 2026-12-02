package com.cjlu.hotel.model;

public class DeluxeRoom extends Room {

    private static final double BASE_RATE = 300.0;
    private static final double SERVICE_SURCHARGE = 50.0;

    public DeluxeRoom(String roomId, String roomNumber, RoomStatus status) {
        super(roomId, roomNumber, status);
    }

    @Override
    public double getNightlyRate() {
        return BASE_RATE + SERVICE_SURCHARGE;
    }

    @Override
    public String getRoomType() {
        return "DELUXE";
    }
}
