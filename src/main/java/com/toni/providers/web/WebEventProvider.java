package com.toni.providers.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.toni.Today;
import com.toni.datamodel.*;
import com.toni.providers.EventProvider;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.MonthDay;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;


public class WebEventProvider implements EventProvider {
    private static final Logger logger = Logger.getLogger(Today.LOGGER_NAME);

    private final List<Event> events;
    private  String identifier = "WebEventProvider";
    private final URI baseUri;
    private MonthDay day = MonthDay.now();


    public WebEventProvider(URI serverUri, String identifier){
        this.events = new ArrayList<>();
        this.baseUri = serverUri;
        this.identifier = identifier;

    }


    @Override
    public List<Event> getEvents() {
        List<Event> webEvents = null;

        // Add today's date as a parameter
        URI serverUri = URI.create(baseUri + day.toString().substring(2));

        logger.info("Server uri:" + serverUri);

        // Create the http client
        String bodyString = null;
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(serverUri)
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            logger.info("Got response from the server, status code: " + response.statusCode());
            bodyString = response.body();

        } catch (IOException | InterruptedException ex) {
            String message = String.format("Error sending HTTP request: " + ex.getLocalizedMessage());
            logger.severe(message);
        }

        try {
            // Create a custom deserializer for Event objects
            // and register it with Jackson's object mapper.
            SimpleModule module = new SimpleModule("EventDeserializer");
            module.addDeserializer(Event.class, new EventDeserializer());
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(module);

            // Make a custom collection type for Jackson
            // representing a List<Event>.
            JavaType customClassCollection = mapper.getTypeFactory().constructCollectionType(List.class, Event.class);

            // Use Jackson to parse the response body string as a List<Event>.
            webEvents = mapper.readValue(bodyString, customClassCollection);


        } catch (JsonProcessingException ex) {
            String message = String.format("Error processing JSON: " + ex.toString());
            logger.severe(message);

        }
        if (webEvents != null){
            this.events.addAll(webEvents);
        }

        return webEvents;
    }


    @Override
    public String getIdentifier() {
        return identifier;
    }

    @Override
    public void addEvent(Event event) {
        String message = "Adding events to a web event provider is not supported.";
        logger.severe(message);
        throw new UnsupportedOperationException(message);
    }
}
