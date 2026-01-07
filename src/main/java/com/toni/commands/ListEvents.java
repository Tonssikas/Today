package com.toni.commands;

import java.time.MonthDay;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import com.toni.*;
import com.toni.datamodel.Event;
import com.toni.datamodel.AnnualEvent;
import com.toni.datamodel.SingularEvent;
import com.toni.datamodel.Category;
import com.toni.datamodel.AnnualEventComparator;
import com.toni.datamodel.SingularEventComparator;

import com.toni.filters.DateCategoryFilter;
import com.toni.filters.DateFilter;
import com.toni.filters.EventFilter;

@Command(name = "listevents", description = "List events that happened in optional given day and category (default date is today)")
public class ListEvents implements Runnable {
    private static final Logger logger = Logger.getLogger(Today.LOGGER_NAME);

    @Option(names = {"-c", "--c", "-category", "--category"}, description = "Category of events to list")
    String categoryOptionString;

    @Option(names = {"-d", "--d", "-description", "--description"}, description = "Date of events to list in the format MM-dd (default is today)")
    String dateOptionString;

    @Override
    public void run() {
        MonthDay monthDay = null;
        // Parse the date if given
        if (this.dateOptionString != null) {
            try {
                monthDay = MonthDay.parse("--" + this.dateOptionString);
            } catch (DateTimeParseException dtpe) {
                String message = String.format("Invalid date string: '" + this.dateOptionString + "'");
                logger.severe(message);
                return;
            }
            System.out.printf("Events for %s:%n%n", monthDay);
        } else {
            // If no date parameter was given use current date as default
            monthDay = MonthDay.now();
        }

        // Create appropriate filters based on categories
        List<EventFilter> filters = new ArrayList<>();

        // Check if the category is not null or empty
        if (this.categoryOptionString != null && !this.categoryOptionString.isEmpty()) {
            // Split the input at "," if more than 1 different primary categories or category pairs were given
            String[] categories = this.categoryOptionString.split(",");

            // For each primary category or pair, parse and create a new filter based on category and date
            for (String categoryStr : categories) {
                try {
                    Category category = Category.parse(categoryStr);
                    // Create filter based on category and date
                    filters.add(new DateCategoryFilter(monthDay, category));
                } catch (IllegalArgumentException iae) {
                    String message = String.format("Invalid category string: '" + categoryStr + "'");
                    logger.severe(message);
                    return;
                }
            }
        } else {
            // No categories specified, just filter by date
            filters.add(new DateFilter(monthDay));
        }

        // Get the event manager and prepare lists for events
        EventManager manager = EventManager.getInstance();
        List<AnnualEvent> annualEvents = new ArrayList<>();
        List<SingularEvent> singularEvents = new ArrayList<>();

        // Apply all filters and collect matching events
        for (EventFilter filter : filters) {
            List<Event> filteredEvents = manager.getFilteredEvents(filter);

            for (Event event : filteredEvents) {
                if (event instanceof AnnualEvent) {
                    annualEvents.add((AnnualEvent) event);
                } else if (event instanceof SingularEvent) {
                    singularEvents.add((SingularEvent) event);
                }
            }
        }

        // Display annual events
        if (!annualEvents.isEmpty()) {
            System.out.println("Observed today:");
            Collections.sort(annualEvents, new AnnualEventComparator());

            for (AnnualEvent a : annualEvents) {
                System.out.printf(
                        "- %s (%s)%n",
                        a.getDescription(),
                        a.getCategory().getCategoryString());
            }
        }

        // Display singular events
        if (!singularEvents.isEmpty()) {
            System.out.println("\n\nToday in history:");
            Collections.sort(singularEvents, new SingularEventComparator());
            Collections.reverse(singularEvents);

            for (SingularEvent s : singularEvents) {
                int year = s.getDate().getYear();

                System.out.printf(
                        "%d: %s (%s)%n",
                        year,
                        s.getDescription(),
                        s.getCategory().getCategoryString());
            }
        }
    }
}