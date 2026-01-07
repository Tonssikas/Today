package com.toni;

import java.time.MonthDay;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.logging.Logger;

import com.toni.datamodel.Category;
import com.toni.datamodel.Event;
import com.toni.providers.EventProvider;
import com.toni.filters.EventFilter;
import com.toni.providers.SQLiteEventProvider;

/**
 * Manages and queries the events available from event providers.
 */
public class EventManager {
    private static final Logger logger = Logger.getLogger(Today.LOGGER_NAME);

    private static final EventManager INSTANCE = new EventManager();

    private final List<EventProvider> eventProviders;

    private EventManager() {
        this.eventProviders = new ArrayList<>();
    }

    /**
     * Gets the only instance of the event manager.
     *
     * @return the instance
     */
    public static EventManager getInstance() {
        return INSTANCE;
    }

    /**
     * Adds an event provider to the manager's list if it isn't
     * already there.

     * @param provider the event provider to add
     * @return <code>true</code> if the provider was added, <code>false</code> otherwise
     */
    public boolean addEventProvider(EventProvider provider) {
        if (this.eventProviders.stream().noneMatch(
                (p) -> p.getIdentifier().equals(provider.getIdentifier()))) {
            this.eventProviders.add(provider);
            return true;
        }
        return false;
    }

    /**
     * Removes the specified event provider from the manager's list.
     *
     * @param providerId the identifier of the event provider to remove
     * @return <code>true</code> if the provider was removed, <code>false</code> if not
     */
    public boolean removeEventProvider(String providerId) {
        return this.eventProviders.removeIf(
                p -> p.getIdentifier().equals(providerId));
    }

    /**
     * Get all the events available from all registered event providers.
     *
     * @return the list of all events
     */
    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();

        Consumer<EventProvider> adder =
                provider -> events.addAll(provider.getEvents());
        this.eventProviders.forEach(adder);

        return events;
    }

    /**
     * Gets the number of event providers for the manager.
     *
     * @return the number of event providers
     */
    public int getEventProviderCount() {
        return this.eventProviders.size();
    }

    /**
     * Gets the identifiers of all event providers of the manager.
     *
     * @return list of provider identifiers
     */
    public List<String> getEventProviderIdentifiers() {
        return this.eventProviders.stream()
                .map(EventProvider::getIdentifier)
                .toList();
    }

    /**
     * Gets the events that are accepted by the specified filter.
     *
     * @param filter the filter
     * @return list of events
     */
    public List<Event> getFilteredEvents(EventFilter filter) {
        return this.getAllEvents().stream()
                .filter(event -> filter.accepts(event))
                .toList();
    }


    public void addEvent(Event event, String providerId) {
        // Find the provider with the matching ID
        EventProvider targetProvider = eventProviders.stream()
                .filter(p -> p.getIdentifier().equals(providerId))
                .findFirst()
                .orElse(null);

        // If provider exists
        if (targetProvider != null) {
            // Add event if the provider allows it
            if (targetProvider.isAddSupported()) {
                targetProvider.addEvent(event);
            }


        } else {
            // If event provider with given providerId is not found
            String message = String.format("No event provider found with ID: " + providerId);
            logger.warning(message);
            throw new IllegalArgumentException(message);

        }
    }
}

