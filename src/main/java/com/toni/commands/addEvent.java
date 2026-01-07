package com.toni.commands;

import com.toni.Today;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import com.toni.EventFactory;
import com.toni.EventManager;
import com.toni.datamodel.AnnualEvent;
import com.toni.datamodel.Event;
import com.toni.datamodel.SingularEvent;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Logger;

@Command(name = "addevent", description = "Add a new event to an event provider")
public class addEvent implements Runnable {
    private static final Logger logger = Logger.getLogger(Today.LOGGER_NAME);

    @Option(names = {"-category", "--category"}, description = "Category of the event", required = true)
    String categoryOptionString;

    @Option(names = {"-date", "--date"}, description = "Date of the event (YYYY-MM-DD for singular, --MM-DD for annual)", required = true)
    String dateOptionString;

    @Option(names = {"-description", "--description"}, description = "Description of the event", required = true)
    String descriptionOptionString;

    @Option(names = {"-provider", "--provider"}, description = "Event provider in which to add the event")
    String providerOptionString;

    @Override
    public void run() {
        EventManager manager = EventManager.getInstance();


        // If provider is not specified, use the first available provider
        String providerId = providerOptionString;
        if (providerId == null) {
            List<String> providers = manager.getEventProviderIdentifiers();
            if (providers.isEmpty()) {
                logger.severe("Error: No event providers available");
                return;
            }
            // If standard exists, use it as default
            if(providers.contains("standard")) {
                providerId = "standard";
            } else {
                providerId = providers.getFirst();
            }


        }


        // Normalize date format for annual events if needed
        String dateFormatted = dateOptionString;
        // If format is like -MM-DD, convert to --MM-DD
        if (dateOptionString.startsWith("-") && !dateOptionString.startsWith("--")) {
            dateFormatted = "-" + dateOptionString;
        }

        // Create the event
        Event event;
        try {
            event = EventFactory.makeEvent(dateFormatted, descriptionOptionString, categoryOptionString);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            String message = String.format("Error creating event: " + e.getMessage());
            logger.warning(message);
            System.err.println(message);
            return;
        }

       // Add event to a provider
        manager.addEvent(event, providerId);
    }

}