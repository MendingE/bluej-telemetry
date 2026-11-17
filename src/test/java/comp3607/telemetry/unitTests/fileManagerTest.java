
package comp3607.telemetry.unitTests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import comp3607.telemetry.events.eventTelemetry;
import comp3607.telemetry.export.fileFormatStrategy;
import comp3607.telemetry.export.fileManager;

class fileManagerTest {

    @Test
    void testConstructorRejectsNullStrategy() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new fileManager(null));
    }

    @Test
    void testSaveDelegatesToStrategy() {
        AtomicBoolean called = new AtomicBoolean(false);

        fileFormatStrategy strategy = (events, path) -> {
            called.set(true);
        };

        fileManager manager = new fileManager(strategy);

        List<eventTelemetry> events = new ArrayList<>();

        manager.save(events, "test.json");

        assertTrue(called.get());
    }

    @Test
    void testSavePassesCorrectEventsAndFilePath() {
        List<eventTelemetry> receivedEvents = new ArrayList<>();
        String[] receivedPath = new String[1];

        fileFormatStrategy strategy = (events, path) -> {
            receivedEvents.addAll(events);
            receivedPath[0] = path;
        };

        fileManager manager = new fileManager(strategy);

        List<eventTelemetry> events = new ArrayList<>();

        manager.save(events, "output.json");

        assertEquals(events.size(), receivedEvents.size());
        assertEquals("output.json", receivedPath[0]);
    }
}
