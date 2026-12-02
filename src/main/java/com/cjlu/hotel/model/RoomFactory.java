package com.cjlu.hotel.model;

import com.cjlu.hotel.exception.InvalidInputException;

public final class RoomFactory {

    private RoomFactory() {
    }

    public static Room create(String roomId, String roomNumber, String type, RoomStatus status) {
        String normalized = type == null ? "" : type.trim().toUpperCase();
        return switch (normalized) {
            case "SINGLE" -> new SingleRoom(roomId, roomNumber, status);
            case "DOUBLE" -> new DoubleRoom(roomId, roomNumber, status);
            case "SUITE" -> new SuiteRoom(roomId, roomNumber, status);
            case "DELUXE" -> new DeluxeRoom(roomId, roomNumber, status);
            default -> throw new InvalidInputException(
                    "Unknown room type. Choose SINGLE, DOUBLE, SUITE or DELUXE.");
        };
    }
}
