package com.toni;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.toni.providers.web.WebEventProvider;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import com.toni.commands.ListEvents;
import com.toni.commands.ListProviders;
import com.toni.commands.addEvent;
import com.toni.providers.CSVEventProvider;
import com.toni.providers.EventProvider;
import com.toni.providers.SQLiteEventProvider;

@Command(name = "today", subcommands = { ListProviders.class, ListEvents.class, addEvent.class }, description = "Shows events from history and annual observations")
public class Today {
    public static final String LOGGER_NAME = "com.toni.today";

    private static final Logger logger = Logger.getLogger(LOGGER_NAME);

    public Today() {

        Logger.getLogger(LOGGER_NAME).setLevel(Level.ALL);
        Logger.getLogger(LOGGER_NAME).setUseParentHandlers(false);

        // Gets the singleton manager. Later calls to getInstance
        // will return the same reference.
        EventManager manager = EventManager.getInstance();

        // Construct a path to a file in the user's home directory,
        // in a subdirectory called ".today".
        String homeDirectory = System.getProperty("user.home");
        String configDirectory = ".today";
        Path configPath = Paths.get(homeDirectory, configDirectory);
        Path csvPath = Paths.get(homeDirectory, configDirectory, "events.csv");
        logger.info("csvPath = " + csvPath.toString());

        try {
            // Create the config directory if it doesn't exist
            if (!Files.exists(configPath)) {
                Files.createDirectory(configPath);
                logger.info("Config directory " + configPath + " created");
            }

            Path logPath = Paths.get(homeDirectory, configDirectory, "today.log");
            FileHandler fh = new FileHandler(logPath.toString(), true);
            // Log everything into the log file
            fh.setLevel(Level.ALL);
            Logger.getLogger(LOGGER_NAME).addHandler(fh);

            Handler consoleHandler = new java.util.logging.ConsoleHandler();
            // Only show warnings in the console
            consoleHandler.setLevel(Level.WARNING);
            logger.addHandler(consoleHandler);


            // Create the events file if it doesn't exist
            if (!Files.exists(csvPath)) {
                Files.createFile(csvPath);
            }
        } catch (IOException e) {
            final String message = "Unable to create config directory or events file, error = " + e.getLocalizedMessage();
            System.err.println(message);
            logger.warning(message);
            System.exit(1);
        }


        // Add a CSV event provider that reads from the given file.
        manager.addEventProvider(
                new CSVEventProvider(csvPath.toString(), "standard"));

        // Add an SQLite database event provider.
        Path databasePath = Paths.get(homeDirectory, configDirectory, "events.sqlite3");


        try {
            EventProvider sqliteEventProvider = new SQLiteEventProvider(databasePath, "SQLiteProvider");
            manager.addEventProvider(sqliteEventProvider);
        } catch (SQLException e) {
            final String message = "Error adding SQLite event provider: " + e.getLocalizedMessage();
            logger.warning(message);
            System.exit(1);
        }

        // Create server URI and add a web event provider

        URI serverUri = null;
        var serverAddress = "https://todayserver-89bb2a1b2e80.herokuapp.com/";
        var serverEventsPath = "api/v1/events?date=";
        try {
            var serverUriString = String.format("%s%s", serverAddress, serverEventsPath);
            serverUri = new URI(serverUriString);

        } catch (URISyntaxException use) {
            String message = String.format("Error making URI: " + use.getLocalizedMessage());
            logger.severe(message);
        }

        manager.addEventProvider(
                new WebEventProvider(serverUri, "WebEventProvider")
        );
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Today()).execute(args);
        System.exit(exitCode);
    }
}