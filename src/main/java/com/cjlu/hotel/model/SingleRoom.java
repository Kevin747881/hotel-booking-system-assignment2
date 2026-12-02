package com.cjlu.hotel.model;

public class SingleRoom extends Room {

    private static final double BASE_RATE = 80.0;

    public SingleRoom(String roomId, String roomNumber, RoomStatus status) {
        super(roomId, roomNumber, status);
    }

    @Override
    public double getNightlyRate() {
        return BASE_RATE;
    }

    @Override
    public String getRoomType() {
        return "SINGLE";
    }
}
