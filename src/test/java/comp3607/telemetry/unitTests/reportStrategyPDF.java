
package comp3607.telemetry.unitTests;

import comp3607.telemetry.events.eventTelemetry;
import comp3607.telemetry.events.eventTypes;
import comp3607.telemetry.reporting.reportStrategyPDF;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class reportStrategyPDFTest {

    @TempDir
    Path tempDir;

    @Test
    void testPDFExportWithEmptyEvents() {
        reportStrategyPDF strategy = new reportStrategyPDF();

        String filePath = tempDir.resolve("empty_report.pdf").toString();

        strategy.generateFile(new ArrayList<>(), filePath);

        File generatedFile = new File(filePath);

        assertTrue(generatedFile.exists());
        assertTrue(generatedFile.length() > 0);
    }

    @Test
    void testPDFExportWithErrorsAndCreatedClasses() {
        List<eventTelemetry> events = new ArrayList<>();

        events.add(new eventTelemetry(
                eventTypes.SESSION_STARTED, "Session started", 1000L));

        events.add(new eventTelemetry(
                eventTypes.CLASS_CREATED, "Class Student", 2000L));

        events.add(new eventTelemetry(
                eventTypes.COMPILATION_FAILED, "Missing semicolon", 3000L));

        events.add(new eventTelemetry(
                eventTypes.COMPILATION_FAILED, "Missing semicolon", 4000L));

        events.add(new eventTelemetry(
                eventTypes.COMPILATION_SUCCEEDED, "Compilation successful", 5000L));

        reportStrategyPDF strategy = new reportStrategyPDF();

        String filePath = tempDir.resolve("complete_report.pdf").toString();

        strategy.generateFile(events, filePath);

        File generatedFile = new File(filePath);

        assertTrue(generatedFile.exists());
        assertTrue(generatedFile.length() > 0);
    }

    @Test
    void testPDFExportHandlesInvalidFilePath() {
        reportStrategyPDF strategy = new reportStrategyPDF();

        String invalidPath = tempDir.resolve(
                "missing_folder/report.pdf").toString();

        assertDoesNotThrow(() -> strategy.generateFile(new ArrayList<>(), invalidPath));
    }
}
