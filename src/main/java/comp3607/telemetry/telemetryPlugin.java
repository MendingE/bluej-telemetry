package comp3607.telemetry;

import comp3607.telemetry.dataCollection.eventStore;
import comp3607.telemetry.dataCollection.storeTelemetryData;
import comp3607.telemetry.events.eventManager;
import comp3607.telemetry.events.eventTelemetry;
import comp3607.telemetry.events.eventTypes;
import comp3607.telemetry.export.JSONFormatStrategy;
import comp3607.telemetry.export.fileFormatStrategy;
import comp3607.telemetry.export.fileManager;
import comp3607.telemetry.reporting.reportStrategyPDF;

/**
 * Main plugin class responsible for managing BlueJ telemetry sessions,
 * recording events, storing telemetry data, and exporting reports.
 */
public class telemetryPlugin {
    /** Manages telemetry event notifications to registered observers. */
    private final eventManager manage;
    /** Stores the telemetry events recorded during a session. */
    private final eventStore store;
    /** Defines the format strategy used when exporting JSON data. */
    private final fileFormatStrategy jsonStrategy;
    /** Defines the format strategy used when exporting PDF reports. */
    private final fileFormatStrategy pdfStrategy;

    /**
     * Creates a telemetry plugin using the supplied storage and export strategies.
     *
     * @param jsonStrategy strategy used to export events in JSON format
     * @param pdfStrategy  strategy used to export events in PDF format
     * @param store        storage component responsible for retaining telemetry
     *                     events
     */
    public telemetryPlugin(fileFormatStrategy jsonStrategy,
            fileFormatStrategy pdfStrategy,
            eventStore store) {
        this.manage = new eventManager();
        this.store = store;
        this.jsonStrategy = jsonStrategy;
        this.pdfStrategy = pdfStrategy;
        manage.addObserver(store);
    }

    /**
     * Creates a telemetry plugin with the default JSON, PDF, and event storage
     * implementations.
     */
    public telemetryPlugin() {
        this(new JSONFormatStrategy(),
                new reportStrategyPDF(),
                new storeTelemetryData());
    }

    /**
     * Records an event indicating that a telemetry session has started.
     */
    public void startSession() {
        recordEvent(eventTypes.SESSION_STARTED, "BlueJ telemetry session started");
    }

    /**
     * Records an event indicating that a telemetry session has ended.
     */
    public void endSession() {
        recordEvent(eventTypes.SESSION_ENDED, "BlueJ telemetry session ended");
    }

    /**
     * Creates a telemetry event and notifies registered observers.
     *
     * @param type    the type of telemetry event being recorded
     * @param details a description of the event
     */
    public void recordEvent(eventTypes type, String details) {
        eventTelemetry event = new eventTelemetry(type, details);
        manage.notifyObservers(event);
    }

    /**
     * Exports all stored telemetry events to JSON and PDF files.
     *
     * @param jsonPath destination path for the JSON export
     * @param pdfPath  destination path for the PDF export
     */
    public void exportFiles(String jsonPath, String pdfPath) {
        var allEvents = store.getAllEvents();
        new fileManager(jsonStrategy).save(allEvents, jsonPath);
        new fileManager(pdfStrategy).save(allEvents, pdfPath);
    }

    /**
     * Clears all stored telemetry events and records the start of a new session.
     */
    public void clearEvents() {
        store.clear();
        recordEvent(eventTypes.SESSION_STARTED, "Data cleared by user. New session started.");
    }

    /**
     * Retrieves all telemetry events currently stored.
     *
     * @return a list containing all recorded telemetry events
     */
    public java.util.List<eventTelemetry> getAllEvents() {
        return store.getAllEvents();
    }
}