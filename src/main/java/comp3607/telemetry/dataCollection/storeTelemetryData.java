package comp3607.telemetry.dataCollection;

import comp3607.telemetry.events.eventTelemetry;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Stores telemetry events collected during a session.
 *
 * <p>
 * Implements the {@link eventStore} interface and uses a
 * CopyOnWriteArrayList to support thread-safe event storage.
 * </p>
 */
public class storeTelemetryData implements eventStore {
    /** The collection of telemetry events currently stored. */
    private final List<eventTelemetry> savedEvents = new CopyOnWriteArrayList<>();

    /**
     * Accepts and stores a telemetry event.
     *
     * @param event the event to store; null events are ignored
     */
    @Override
    public void accept(eventTelemetry event) {
        if (event != null) {
            savedEvents.add(event);
        }
    }

    /**
     * Retrieves an immutable snapshot of all stored telemetry events.
     *
     * @return an unmodifiable list containing the stored events
     */
    public List<eventTelemetry> getAllEvents() {
        return List.copyOf(savedEvents);
    }

    /**
     * Removes all stored telemetry events.
     */
    public void clear() {
        savedEvents.clear();
    }
}