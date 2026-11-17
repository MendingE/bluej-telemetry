package comp3607.telemetry.export;

import comp3607.telemetry.events.eventTelemetry;
import java.util.List;

/**
 * Defines the interface for exporting telemetry events into a specific file
 * format.
 *
 * <p>
 * Implementations provide the file-generation logic for formats such as
 * JSON and PDF. This interface supports the Strategy design pattern.
 * </p>
 */
@FunctionalInterface
public interface fileFormatStrategy {
    /**
     * Generates an output file containing the supplied telemetry events.
     *
     * @param events   the telemetry events to export
     * @param filePath the destination path for the generated file
     */
    void generateFile(List<eventTelemetry> events, String filePath);
}