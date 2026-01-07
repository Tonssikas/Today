package com.toni;

import com.toni.datamodel.*;

import java.time.LocalDate;
import java.time.MonthDay;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.logging.Logger;

/**
 * Makes different kinds of events based on their date format.
 */
public class EventFactory {
    private static final Logger logger = Logger.getLogger(Today.LOGGER_NAME);
    /**
     * Makes a singular event or an annual event based on the date format.
     * If the date starts with "--", it is parsed as a yearless date,
     * otherwise as a full date, in ISO 8601 format.
     *
     * @param dateString yearless or full date in standard format
     * @param description description of the event
     * @param categoryString category of the event
     * @return an instance of a subclass of Event
     */
    public static Event makeEvent(String dateString, String description, String categoryString) {
        // Category handling is the same for all currently known subclasses.
        Category category = Category.parse(categoryString);

        try {
            if (dateString.startsWith("--")) {  // yearless date
                MonthDay monthDay = MonthDay.parse(dateString);
                //System.out.printf("Making AnnualEvent: %s, %s, %s%n", dateString, description, category);
                return new AnnualEvent(monthDay, description, category);
            }

            if (Character.isDigit(dateString.charAt(0))) {
                LocalDate date = LocalDate.parse(dateString);
                //System.out.printf("Making SingularEvent: %s, %s, %s%n", dateString, description, category);
                return new SingularEvent(date, description, category);
            }
        } catch (DateTimeParseException dtpe) {
            String message = String.format("Error parsing date for event: " + dtpe.getLocalizedMessage());
            logger.severe(message);
        }

        String[] parameters = {dateString, description, categoryString};
        String message = "Unable to make an event with parameters: " + Arrays.toString(parameters);

        logger.severe(message);
        throw new IllegalArgumentException(message);
    }

    public static void main(String[] args) {
        Event event = EventFactory.makeEvent("1-2-3", "bogus", "test");
    }
}
