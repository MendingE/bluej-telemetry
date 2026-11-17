package comp3607.telemetry.dataCollection;

import comp3607.telemetry.events.eventTelemetry;
import java.util.List;
import java.util.function.Consumer;

/**
 * Defines the contract for storing and managing telemetry events.
 *
 * <p>
 * Extends {@link Consumer} so that event stores can accept telemetry
 * events directly, while also providing operations to retrieve and clear
 * stored events.
 * </p>
 */
public interface eventStore extends Consumer<eventTelemetry> {
    /**
     * Retrieves all telemetry events currently stored.
     *
     * @return a list containing the stored telemetry events
     */
    List<eventTelemetry> getAllEvents();

    /**
     * Removes all telemetry events from the store.
     */
    void clear();
}