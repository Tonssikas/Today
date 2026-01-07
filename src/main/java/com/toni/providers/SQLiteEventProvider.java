package com.toni.providers;

import com.toni.EventFactory;
import com.toni.Today;
import com.toni.datamodel.Category;
import com.toni.datamodel.Event;
import com.toni.datamodel.SingularEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.logging.Logger;

/**
 * Provides events stored in an SQLite database.
 * Uses the sqlite-jdbc driver (see pom.xml).
 */
public class SQLiteEventProvider implements EventProvider {
    private static final Logger logger = Logger.getLogger(Today.LOGGER_NAME);


    private final String url;
    private Map<Integer, String> categories;
    private final String identifier;

    /**
     * Constructs a new SQLite event provider with a database path.
     *
     * @param dbPath the name of the SQLite database file
     */
    public SQLiteEventProvider(Path dbPath, String identifier) throws SQLException {
        this.url = "jdbc:sqlite:" + dbPath;
        this.identifier = identifier;
        logger.info("Database URL string = " + this.url);

        if (!Files.exists(dbPath)) {
            logger.info("Database does not exist, creating it");
            this.createDatabase();
        }


        // Get the categories found in the database and cache them.
        // This way we don't need to keep fetching them over again.
        // We pass an empty list of IDs so that we get them all.
        this.categories = this.getCategories(List.of());
        String message = String.format("Got %d categories from database%n", this.categories.size());
        logger.info(message);
    }

    /*
       Gets the categories from the database as a map
       where keys are numeric category IDs and values are
       simple category strings. If the list of category IDs
       is non-empty, gets the specific categories, otherwise all of them.
     */
    private Map<Integer, String> getCategories(List<Integer> categoryIds) {
        Map<Integer, String> result = new HashMap<>();

        StringBuilder queryBuilder = new StringBuilder();
        queryBuilder.append("select category_id, primary_name, secondary_name from category");
        if (!categoryIds.isEmpty()) {
            // Construct a comma-separated list of category IDs
            // that can be used in the SQL WHERE clause, then
            // append it to the query builder.
            String idList = categoryIds.stream()
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            queryBuilder.append(String.format(" where category_id in (%s)", idList));
        }
        var query = queryBuilder.toString();
        String message = String.format("Category query = " + query);
        logger.fine(message);

        // Use the try-with-resources statement to get a connection,
        // a statement, and a result set, so that they will be closed
        // automatically.
        try (var connection = DriverManager.getConnection(url);
             var statement = connection.createStatement();
             var rs = statement.executeQuery(query)) {
            //System.out.println("Connected to SQLite database.");
            while (rs.next()) {
                int categoryId = rs.getInt("category_id");
                String primaryName = rs.getString("primary_name");
                String secondaryName = rs.getString("secondary_name");
                result.put(categoryId, primaryName + "/" + secondaryName);
            }
        } catch (SQLException e) {
            logger.severe(e.getMessage());
            System.err.println(e.getMessage());
        }

        return result;
    }

    /**
     * Get all events from the database.
     *
     * @return a list of events
     */
    @Override
    public List<Event> getEvents() {
        // We should have a map of ID -> category fetched
        // when this provider was constructed.

        List<Event> result = new ArrayList<>();

        var query = "SELECT event_date, event_description, category_id FROM event";

        // Use the try-with-resources statement to get a connection,
        // a statement, and a result set, so that they will be closed
        // automatically.
        try (var connection = DriverManager.getConnection(url);
             var statement = connection.createStatement();
             var rs = statement.executeQuery(query)) {
            logger.fine("Connected to SQLite database.");
            while (rs.next()) {
                String dateString = rs.getString("event_date");
                String descriptionString = rs.getString("event_description");
                int categoryId = rs.getInt("category_id");

                String message = String.format("%s%s%d%n", dateString, descriptionString, categoryId);
                logger.fine(message);

                Event event = EventFactory.makeEvent(dateString, descriptionString,
                        this.categories.get(categoryId));
                result.add(event);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return result;
    }

    // Gets the category ID for the specified category.
    private Integer getCategoryId(Category category) {
        String primary = category.primary();
        String secondary = category.secondary();

        for (Map.Entry<Integer, String> entry : this.categories.entrySet()) {
            String[] parts = entry.getValue().split("/", 2);
            if (parts.length == 2 && parts[0].equals(primary) && parts[1].equals(secondary)) {
                return entry.getKey();
            }
        }
        return null;
    }


    @Override
    public String getIdentifier() {
        return identifier;
    }

    @Override
    public boolean isAddSupported() {
        return true;
    }

    public Map<Integer, String> getCategories() {
        return categories;
    }


    public void addEvent(Event event) {

        //  add a new category, if it does not exist

        Integer categoryId = getCategoryId(event.getCategory());

        if(categoryId == null) {
            String primary = event.getCategory().primary();
            String secondary = event.getCategory().secondary();

            // Construct the SQL query using placeholders to prevent injection
            String sql = "INSERT INTO category (category_id, primary_name, secondary_name) VALUES (NULL, ?, ?)";

            try (var connection = DriverManager.getConnection(url);
                 var insertStmt = connection.prepareStatement(sql);
                 var getIdStmt = connection.createStatement()) {

                // Bind values safely to the query
                insertStmt.setString(1, primary);
                insertStmt.setString(2, secondary);

                // Execute the insert
                insertStmt.executeUpdate();

                // Get the generated ID with a separate query
                try (var rs = getIdStmt.executeQuery("SELECT last_insert_rowid()")) {
                    if (rs.next()) {
                        categoryId = rs.getInt(1);

                        // Update your cached categories map with new category
                        categories.put(categoryId, primary + "/" + secondary);
                    } else {
                        throw new SQLException("Failed to get ID for the new category");
                    }
                }
            } catch (SQLException e) {
                System.err.println(e.getMessage());
                logger.severe("Failed to get ID for the new category");
                return; // Exit if we can't create the category
            }
        }

        // Add the event to the database

        String date = event.getMonthDay().toString();

        // If the event is a singular event, include the year
        if(event instanceof SingularEvent) {
            date = ((SingularEvent) event).getDate().toString();
        }

        String description = event.getDescription();


        String sql = "INSERT INTO event (event_id, event_date, event_description, category_id) VALUES (NULL, ?, ?, ?)";

        try (var connection = DriverManager.getConnection(url);
             var statement = connection.prepareStatement(sql)) {

                statement.setString(1, date);
                statement.setString(2, description);
                statement.setInt(3, categoryId);

                statement.executeUpdate();
                System.out.println("Event added successfully");

            } catch (SQLException e) {
                System.err.println(e.getMessage());
            }
    }


    private void createDatabase() throws SQLException {
        var connection = DriverManager.getConnection(this.url);
        if (connection != null) {
            var meta = connection.getMetaData();
            logger.info("Database driver name = " + meta.getDriverName());
            logger.info("New database created.");

            // Create the database tables. Use text blocks (since Java 15).
            var query = """
                CREATE TABLE IF NOT EXISTS category(
                category_id INTEGER PRIMARY KEY,
                primary_name TEXT NOT NULL,
                secondary_name TEXT)""";
            var statement = connection.createStatement();
            statement.execute(query);
            statement.close();
            logger.info("Created category table");

            query = """
                    CREATE TABLE IF NOT EXISTS event(
                    event_id INTEGER PRIMARY KEY,
                    event_date DATE NOT NULL,
                    event_description TEXT NOT NULL,
                    category_id INTEGER NOT NULL,
                    FOREIGN KEY (category_id) REFERENCES category(category_id))""";

            statement = connection.createStatement();
            statement.execute(query);
            statement.close();
            logger.info("Created event table");

            connection.close();
        }
    }


}
