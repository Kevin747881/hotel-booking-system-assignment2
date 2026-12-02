package com.cjlu.hotel.model;

public class DoubleRoom extends Room {

    private static final double BASE_RATE = 120.0;

    public DoubleRoom(String roomId, String roomNumber, RoomStatus status) {
        super(roomId, roomNumber, status);
    }

    @Override
    public double getNightlyRate() {
        return BASE_RATE;
    }

    @Override
    public String getRoomType() {
        return "DOUBLE";
    }
}
