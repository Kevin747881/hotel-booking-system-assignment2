package com.cjlu.hotel.model;

/**
 * Abstraction over all room types. Concrete subclasses supply their own
 * nightly-rate rule, so pricing logic lives with the type that owns it
 * instead of being an if/else chain on a "type" field.
 */
public abstract class Room {

    protected String roomId;
    protected String roomNumber;
    protected RoomStatus status;

    protected Room(String roomId, String roomNumber, RoomStatus status) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.status = status;
    }

    public abstract double getNightlyRate();

    public abstract String getRoomType();

    public String getRoomId() {
        return roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("%-8s %-8s %-10s $%-8.2f %s", roomId, roomNumber, getRoomType(),
                getNightlyRate(), status);
    }
}
