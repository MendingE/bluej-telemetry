package comp3607.telemetry.events;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Manages event observers and notifies them when new telemetry events occur.
 *
 * <p>
 * Uses the Observer design pattern. Observers can register to receive
 * telemetry events and can be removed when they are no longer needed.
 * </p>
 */
public class eventManager {
    /**
     * The registered observers that receive telemetry event notifications.
     *
     * <p>
     * A CopyOnWriteArrayList is used to support safe iteration when
     * observers are added or removed concurrently.
     * </p>
     */
    private final List<Consumer<eventTelemetry>> observers = new CopyOnWriteArrayList<>();

    /**
     * Registers an observer to receive telemetry event notifications.
     *
     * @param observer the observer to register; null observers are ignored
     */
    public void addObserver(Consumer<eventTelemetry> observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer from the notification list.
     *
     * @param observer the observer to remove
     */
    public void removeObserver(Consumer<eventTelemetry> observer) {
        observers.remove(observer);
    }

    /**
     * Sends a telemetry event to all currently registered observers.
     *
     * @param event the event to distribute; null events are ignored
     */
    public void notifyObservers(eventTelemetry event) {
        if (event == null)
            return;
        for (var observer : observers) {
            observer.accept(event);
        }
    }
}