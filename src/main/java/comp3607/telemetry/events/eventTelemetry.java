package comp3607.telemetry.events;

/**
 * Represents a single telemetry event recorded by the system.
 *
 * <p>
 * Each event stores its type, descriptive details, and timestamp.
 * The timestamp is maintained in milliseconds and as an ISO-8601 string.
 * </p>
 */
public class eventTelemetry {
    /** The type of telemetry event. */
    private final eventTypes type;
    /** Descriptive information associated with the event. */
    private final String details;
    /** The event timestamp in milliseconds since the Unix epoch. */
    private final long timestampMs;
    /** The event timestamp formatted as an ISO-8601 string. */
    private final String timestampStr;

    /**
     * Creates a telemetry event using the current system time.
     *
     * @param type    the type of event
     * @param details descriptive information about the event
     */
    public eventTelemetry(eventTypes type, String details) {
        this(type, details, System.currentTimeMillis());
    }

    /**
     * Creates a telemetry event using the specified timestamp.
     *
     * @param type        the type of event
     * @param details     descriptive information about the event
     * @param timestampMs the event timestamp in milliseconds since the Unix epoch
     */
    public eventTelemetry(eventTypes type, String details, long timestampMs) {
        this.type = type;
        this.details = details;
        this.timestampMs = timestampMs;
        this.timestampStr = java.time.Instant.ofEpochMilli(timestampMs).toString();
    }

    /**
     * Gets the event type as a string.
     *
     * @return the name of the event type
     */
    public String getType() {
        return type.name();
    }

    /**
     * Gets the event type as an {@link eventTypes} value.
     *
     * @return the event type enum value
     */
    public eventTypes getTypeEnum() {
        return type;
    }

    /**
     * Gets the descriptive details associated with the event.
     *
     * @return the event details
     */
    public String getDetails() {
        return details;
    }

    /**
     * Gets the event timestamp in milliseconds since the Unix epoch.
     *
     * @return the timestamp in milliseconds
     */
    public long getTimestampMs() {
        return timestampMs;
    }

    /**
     * Gets the event timestamp as an ISO-8601 formatted string.
     *
     * @return the formatted timestamp
     */
    public String getTimestampStr() {
        return timestampStr;
    }
}