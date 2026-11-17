
package comp3607.telemetry.reporting;

import comp3607.telemetry.events.eventTelemetry;
import comp3607.telemetry.events.eventTypes;

import java.util.List;

/**
 * Calculates the amount of active coding time during a telemetry session
 * using editor activity events.
 */
public class ActivityTimeCalculator {
    /** List of telemetry events used to calculate active coding time. */
    private final List<eventTelemetry> events;

    /**
     * Creates an activity time calculator using the supplied telemetry events.
     *
     * @param events the list of telemetry events to analyse
     */
    public ActivityTimeCalculator(List<eventTelemetry> events) {
        this.events = events;
    }

    /**
     * Calculates active coding time based on editor typing events.
     * Consecutive typing events contribute to active time, with each interval
     * capped at 60 seconds. An idle event resets the activity interval.
     *
     * @return the calculated active coding time in milliseconds
     */
    public long calculateActiveTimeMs() {
        long activeTime = 0;
        long lastActivityTS = -1;

        for (eventTelemetry event : events) {
            if (event.getTypeEnum() == eventTypes.EDITOR_TYPED) {
                if (lastActivityTS >= 0) {
                    activeTime += Math.min(
                            event.getTimestampMs() - lastActivityTS,
                            60_000);
                }

                lastActivityTS = event.getTimestampMs();
            } else if (event.getTypeEnum() == eventTypes.EDITOR_IDLE) {

                lastActivityTS = -1;
            }
        }

        return activeTime;
    }
}
