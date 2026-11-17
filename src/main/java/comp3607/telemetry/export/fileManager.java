package comp3607.telemetry.export;

import comp3607.telemetry.events.eventTelemetry;
import java.util.List;

/**
 * Manages the saving of telemetry events using a selected file format strategy.
 *
 * <p>
 * Delegates file generation to the configured {@link fileFormatStrategy},
 * allowing different export formats to be used without changing this class.
 * </p>
 */
public class fileManager {
    /**
     * Strategy responsible for generating the output file.
     */
    private final fileFormatStrategy strategy;

    /**
     * Creates a file manager with the specified export strategy.
     *
     * @param strategy the file format strategy to use
     * @throws IllegalArgumentException if the supplied strategy is null
     */
    public fileManager(fileFormatStrategy strategy) {
        if (strategy == null)
            throw new IllegalArgumentException("strategy cannot be null");
        this.strategy = strategy;
    }

    /**
     * Saves the supplied telemetry events to a file using the configured strategy.
     *
     * @param events   the telemetry events to save
     * @param filePath the destination path for the output file
     */
    public void save(List<eventTelemetry> events, String filePath) {
        strategy.generateFile(events, filePath);
    }
}