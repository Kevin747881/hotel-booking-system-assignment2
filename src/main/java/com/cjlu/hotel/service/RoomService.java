package com.cjlu.hotel.service;

import com.cjlu.hotel.dao.RoomDao;
import com.cjlu.hotel.exception.InvalidInputException;
import com.cjlu.hotel.exception.RoomNotAvailableException;
import com.cjlu.hotel.model.Room;
import com.cjlu.hotel.model.RoomFactory;
import com.cjlu.hotel.model.RoomStatus;
import com.cjlu.hotel.observer.HotelEventBus;
import com.cjlu.hotel.observer.HotelEventType;
import com.cjlu.hotel.util.IdGenerator;

import java.util.List;
import java.util.stream.Collectors;

public class RoomService {

    private final RoomDao roomDao;
    private final HotelEventBus eventBus;

    public RoomService(RoomDao roomDao, HotelEventBus eventBus) {
        this.roomDao = roomDao;
        this.eventBus = eventBus;
    }

    public Room addRoom(String roomNumber, String type) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new InvalidInputException("Room number is required.");
        }
        String cleanNumber = roomNumber.trim();
        boolean duplicateNumber = roomDao.findAll().stream()
                .anyMatch(room -> room.getRoomNumber().equalsIgnoreCase(cleanNumber));
        if (duplicateNumber) {
            throw new InvalidInputException("Room number " + cleanNumber + " already exists.");
        }
        List<String> existingIds = roomDao.findAll().stream().map(Room::getRoomId).collect(Collectors.toList());
        Room room = RoomFactory.create(IdGenerator.next("R-", existingIds, 3), cleanNumber,
                type, RoomStatus.AVAILABLE);
        roomDao.save(room);
        eventBus.publish(HotelEventType.ROOMS_CHANGED);
        return room;
    }

    public List<Room> listRooms() {
        return roomDao.findAll();
    }

    public Room findRoom(String roomId) {
        return roomDao.findById(roomId)
                .orElseThrow(() -> new RoomNotAvailableException("No room with id " + roomId));
    }

    public void setMaintenance(String roomId, boolean underMaintenance) {
        Room room = findRoom(roomId);
        if (underMaintenance && room.getStatus() == RoomStatus.OCCUPIED) {
            throw new InvalidInputException("A room cannot be put under maintenance while it is occupied.");
        }
        room.setStatus(underMaintenance ? RoomStatus.MAINTENANCE : RoomStatus.AVAILABLE);
        roomDao.update(room);
        eventBus.publish(HotelEventType.ROOMS_CHANGED);
    }
}
