package comp3607.telemetry.reporting;

import comp3607.telemetry.events.eventTelemetry;
import comp3607.telemetry.events.eventTypes;
import java.util.*;

/**
 * Aggregates recorded telemetry events to calculate session statistics
 * and generate information used in telemetry reports.
 */
public class ReportAggregator {
    /** List of telemetry events used to calculate report statistics. */
    private final List<eventTelemetry> events;
    /** Calculates the active coding time from the recorded events. */
    private final ActivityTimeCalculator activityCalculator;

    /**
     * Creates a report aggregator using the supplied telemetry events.
     *
     * @param events the telemetry events to analyse; an empty list is used if null
     */
    public ReportAggregator(List<eventTelemetry> events) {
        this.events = events == null ? List.of() : events;
        this.activityCalculator = new ActivityTimeCalculator(this.events);
    }

    /**
     * Calculates the total active coding time recorded during the session.
     *
     * @return the active coding time in milliseconds
     */
    public long calculateActiveTimeMs() {
        return activityCalculator.calculateActiveTimeMs();
    }

    /**
     * Calculates the total session duration using the timestamps
     * of the first and last recorded events.
     *
     * @return the total session duration in milliseconds, or 0 if fewer than
     *         two events are available
     */
    public long calculateTotalSessionTimeMs() {
        if (events.size() < 2)
            return 0;
        return events.get(events.size() - 1).getTimestampMs() - events.get(0).getTimestampMs();
    }

    /**
     * Counts the number of successful compilation events.
     *
     * @return the total number of successful compilations
     */
    public long getCompileSuccessCount() {
        return events.stream()
                .filter(e -> e.getTypeEnum() == eventTypes.COMPILATION_SUCCEEDED)
                .count();
    }

    /**
     * Counts the number of failed compilation events.
     *
     * @return the total number of failed compilations
     */
    public long getCompileFailureCount() {
        return events.stream()
                .filter(e -> e.getTypeEnum() == eventTypes.COMPILATION_FAILED)
                .count();
    }

    /**
     * Calculates the proportion of compilation attempts that were successful.
     *
     * @return the compilation success rate as a value between 0.0 and 1.0,
     *         or 0.0 if no compilation attempts were recorded
     */
    public double getCompileSuccessRate() {
        long total = getCompileSuccessCount() + getCompileFailureCount();
        if (total == 0)
            return 0.0;
        return (double) getCompileSuccessCount() / total;
    }

    /**
     * Calculates how frequently each compilation error message occurred.
     *
     * @return a map containing compilation error messages and their frequencies
     */
    public Map<String, Integer> getCompileErrorFrequency() {
        Map<String, Integer> frequency = new LinkedHashMap<>();
        for (eventTelemetry e : events) {
            if (e.getTypeEnum() == eventTypes.COMPILATION_FAILED) {
                String error = e.getDetails();
                frequency.put(error, frequency.getOrDefault(error, 0) + 1);
            }
        }
        return frequency;
    }

    /**
     * Counts the number of classes created during the telemetry session.
     *
     * @return the total number of class creation events
     */
    public long getClassCreationCount() {
        return events.stream()
                .filter(e -> e.getTypeEnum() == eventTypes.CLASS_CREATED)
                .count();
    }

    /**
     * Retrieves a chronological list of class creation events, including
     * their timestamps and event details.
     *
     * @return a list of formatted class creation timeline entries
     */
    public List<String> getClassCreationTimeline() {
        List<String> timeline = new ArrayList<>();
        for (eventTelemetry e : events) {
            if (e.getTypeEnum() == eventTypes.CLASS_CREATED) {
                timeline.add(e.getTimestampStr() + " — " + e.getDetails());
            }
        }
        return timeline;
    }

    /**
     * Calculates the idle time by subtracting active coding time
     * from the total session duration.
     *
     * @return the idle time in milliseconds, never less than zero
     */
    public long calculateIdleTimeMs() {
        long total = calculateTotalSessionTimeMs();
        long active = calculateActiveTimeMs();
        return Math.max(0, total - active);
    }
}