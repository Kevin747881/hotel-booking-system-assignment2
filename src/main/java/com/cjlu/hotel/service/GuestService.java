package com.cjlu.hotel.service;

import com.cjlu.hotel.dao.GuestDao;
import com.cjlu.hotel.exception.GuestNotFoundException;
import com.cjlu.hotel.exception.InvalidInputException;
import com.cjlu.hotel.model.Guest;
import com.cjlu.hotel.observer.HotelEventBus;
import com.cjlu.hotel.observer.HotelEventType;
import com.cjlu.hotel.util.IdGenerator;

import java.util.List;
import java.util.stream.Collectors;

public class GuestService {

    private final GuestDao guestDao;
    private final HotelEventBus eventBus;

    public GuestService(GuestDao guestDao, HotelEventBus eventBus) {
        this.guestDao = guestDao;
        this.eventBus = eventBus;
    }

    public Guest registerGuest(String name, String phone, String idNumber, String email) {
        String cleanName = required(name, "Guest name");
        String cleanPhone = required(phone, "Phone");
        String cleanIdNumber = required(idNumber, "ID or passport number");
        String cleanEmail = required(email, "Email");
        if (!cleanEmail.contains("@")) {
            throw new InvalidInputException("Enter a valid email address.");
        }
        boolean duplicateId = guestDao.findAll().stream()
                .anyMatch(guest -> guest.getIdNumber().equalsIgnoreCase(cleanIdNumber));
        if (duplicateId) {
            throw new InvalidInputException("A guest with this ID or passport number already exists.");
        }
        List<String> existingIds = guestDao.findAll().stream().map(Guest::getId).collect(Collectors.toList());
        Guest guest = new Guest(IdGenerator.next("G-", existingIds, 3), cleanName, cleanPhone,
                cleanIdNumber, cleanEmail);
        guestDao.save(guest);
        eventBus.publish(HotelEventType.GUESTS_CHANGED);
        return guest;
    }

    public Guest updateGuest(String guestId, String name, String phone, String idNumber, String email) {
        Guest guest = findGuest(guestId);
        guest.setName(required(name, "Guest name"));
        guest.setPhone(required(phone, "Phone"));
        String cleanIdNumber = required(idNumber, "ID or passport number");
        String cleanEmail = required(email, "Email");
        if (!cleanEmail.contains("@")) {
            throw new InvalidInputException("Enter a valid email address.");
        }
        boolean duplicateId = guestDao.findAll().stream()
                .anyMatch(other -> !other.getId().equals(guestId)
                        && other.getIdNumber().equalsIgnoreCase(cleanIdNumber));
        if (duplicateId) {
            throw new InvalidInputException("A guest with this ID or passport number already exists.");
        }
        guest.setIdNumber(cleanIdNumber);
        guest.setEmail(cleanEmail);
        guestDao.update(guest);
        eventBus.publish(HotelEventType.GUESTS_CHANGED);
        return guest;
    }

    public List<Guest> listGuests() {
        return guestDao.findAll();
    }

    public Guest findGuest(String guestId) {
        return guestDao.findById(guestId)
                .orElseThrow(() -> new GuestNotFoundException("No guest with id " + guestId));
    }

    public List<Guest> search(String keyword) {
        String text = keyword == null ? "" : keyword.trim().toLowerCase();
        return guestDao.findAll().stream()
                .filter(guest -> text.isBlank()
                        || guest.getName().toLowerCase().contains(text)
                        || guest.getId().toLowerCase().contains(text)
                        || guest.getPhone().toLowerCase().contains(text))
                .collect(Collectors.toList());
    }

    private String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(label + " is required.");
        }
        return value.trim();
    }
}
