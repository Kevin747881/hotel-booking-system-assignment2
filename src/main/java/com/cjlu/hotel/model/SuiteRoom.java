package com.cjlu.hotel.model;

public class SuiteRoom extends Room {

    private static final double BASE_RATE = 200.0;
    private static final double SERVICE_SURCHARGE = 30.0;

    public SuiteRoom(String roomId, String roomNumber, RoomStatus status) {
        super(roomId, roomNumber, status);
    }

    @Override
    public double getNightlyRate() {
        return BASE_RATE + SERVICE_SURCHARGE;
    }

    @Override
    public String getRoomType() {
        return "SUITE";
    }
}
