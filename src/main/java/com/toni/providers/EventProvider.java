package com.toni.providers;

import com.toni.datamodel.Event;

import java.util.List;

public interface EventProvider {
    List<Event> getEvents();
    String getIdentifier();
    default boolean isAddSupported() { return false; };
    void addEvent(Event event);
}
