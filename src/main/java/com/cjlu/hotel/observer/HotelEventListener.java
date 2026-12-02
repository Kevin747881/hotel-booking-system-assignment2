package com.cjlu.hotel.observer;

@FunctionalInterface
public interface HotelEventListener {
    void onHotelEvent(HotelEventType eventType);
}
