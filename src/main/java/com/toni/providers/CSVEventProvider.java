package com.toni.providers;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import com.toni.*;
import com.toni.datamodel.Event;
import com.toni.datamodel.SingularEvent;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ArrayList;
import java.util.logging.Logger;

/**
 * Provides events stored in a CSV file. Uses the OpenCSV library.
 */
public class CSVEventProvider implements EventProvider {
    private static final Logger logger = Logger.getLogger(Today.LOGGER_NAME);

    private final List<Event> events;
    private final String identifier;
    private final String fileName;

    public CSVEventProvider(String fileName, String identifier) {
        this.identifier = identifier;
        this.events = new ArrayList<>();
        this.fileName = fileName;

        try {
            CSVReader reader = new CSVReaderBuilder(new FileReader(fileName)).build();
            String[] line;
            while ((line = reader.readNext()) != null) {
                Event event = EventFactory.makeEvent(line[0], line[1], line[2]);
                this.events.add(event);
            }
        } catch (FileNotFoundException fnfe) {
            String message = String.format("CSV file '" + fileName + "' not found! " + fnfe.getLocalizedMessage());
            logger.severe(message);
        } catch (CsvValidationException cve) {
           String message = String.format("Error in CSV file contents: " + cve.getLocalizedMessage());
           logger.severe(message);
        } catch (DateTimeParseException dtpe) {
            String message = String.format("Error in date format: " + dtpe.getLocalizedMessage());
            logger.severe(message);
        } catch (IOException ioe) {
            String message = String.format("Error reading CSV file: " + ioe.getLocalizedMessage());
            logger.severe(message);
        }
    }

    //
    // EventProvider interface implementation
    //

    /**
     * Gets all events from this provider.
     *
     * @return list of all events
     */
    @Override
    public List<Event> getEvents() {
        return this.events;
    }


    /**
     * Gets the identifier of this event provider.
     *
     * @return the identifier
     */
    @Override
    public String getIdentifier() {
        return this.identifier;
    }

    @Override
    public boolean isAddSupported() {
        return true;
    }

    @Override
    public void addEvent(Event event) {

        try {
            // Enable append mode so that the file doesn't get cleared every time we write
            CSVWriter writer = new CSVWriter(
                    new FileWriter(fileName, true),
                    CSVWriter.DEFAULT_SEPARATOR,
                    CSVWriter.NO_QUOTE_CHARACTER,
                    CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                    CSVWriter.DEFAULT_LINE_END
            );

            // Convert the event into a String

            String[] line = getStrings(event);

            // Write to the CSV
            writer.writeNext(line);

            // Close the writer
            writer.close();

        } catch (IOException ioe) {
            String message = String.format("Error writing CSV file: " + ioe.getLocalizedMessage());
            logger.severe(message);
        }
    }

    private static String[] getStrings(Event event) {
        String date = event.getMonthDay().toString();

        // If the event is a singular event, include the year
        if(event instanceof SingularEvent) {
            date = ((SingularEvent) event).getDate().toString();
        }

        String category;
        if (event.getCategory().secondary().isBlank()) {
            category = event.getCategory().primary();
        } else {
            category = event.getCategory().primary() + "/" + event.getCategory().secondary();
        }


        String description = event.getDescription();

        return new String[]{date, description, category};
    }
}
