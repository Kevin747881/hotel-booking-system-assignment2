package com.cjlu.hotel.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class HotelEventBus {

    private final List<HotelEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(HotelEventListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(HotelEventListener listener) {
        listeners.remove(listener);
    }

    public void publish(HotelEventType eventType) {
        listeners.forEach(listener -> listener.onHotelEvent(eventType));
    }
}
