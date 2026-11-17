
package comp3607.telemetry.unitTests;

import comp3607.telemetry.dataCollection.storeTelemetryData;
import comp3607.telemetry.events.eventTelemetry;
import comp3607.telemetry.events.eventTypes;
import comp3607.telemetry.plugin.bluejAdapter;
import comp3607.telemetry.plugin.bluejTelemetryExtension;
import comp3607.telemetry.telemetryPlugin;

import org.junit.jupiter.api.Test;
import bluej.debugmgr.ExecutionEvent;
import bluej.extensions2.event.InvocationFinishedEvent;
import bluej.extensions2.event.CompileEvent;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class bluejAdapterTest {

    private telemetryPlugin createPlugin(storeTelemetryData store) {
        return new telemetryPlugin(
                (events, path) -> {
                },
                (events, path) -> {
                },
                store);
    }

    @Test
    void testCompileStarted() {
        storeTelemetryData store = new storeTelemetryData();
        telemetryPlugin plugin = createPlugin(store);
        bluejAdapter adapter = new bluejAdapter(plugin);

        adapter.compileStarted(null);

        List<eventTelemetry> events = store.getAllEvents();

        assertEquals(1, events.size());
        assertEquals("COMPILATION_STARTED", events.get(0).getType());
    }

    @Test
    void testCompileSucceeded() {
        storeTelemetryData store = new storeTelemetryData();
        telemetryPlugin plugin = createPlugin(store);
        bluejAdapter adapter = new bluejAdapter(plugin);

        adapter.compileSucceeded(null);

        assertEquals(
                "COMPILATION_SUCCEEDED",
                store.getAllEvents().get(0).getType());
    }

    @Test
    void testCompileFailed() {
        storeTelemetryData store = new storeTelemetryData();
        telemetryPlugin plugin = createPlugin(store);
        bluejAdapter adapter = new bluejAdapter(plugin);

        adapter.compileFailed(null);

        assertEquals(
                "COMPILATION_FAILED",
                store.getAllEvents().get(0).getType());
    }

    @Test
    void testCompileWarning() {
        storeTelemetryData store = new storeTelemetryData();
        telemetryPlugin plugin = createPlugin(store);
        bluejAdapter adapter = new bluejAdapter(plugin);

        adapter.compileWarning(null);

        assertEquals(
                "COMPILATION_WARNING",
                store.getAllEvents().get(0).getType());
    }

    @Test
    void testPackageOpenedWithUnavailableName() {
        storeTelemetryData store = new storeTelemetryData();
        telemetryPlugin plugin = createPlugin(store);
        bluejAdapter adapter = new bluejAdapter(plugin);

        adapter.packageOpened(null);

        assertEquals(
                "PROJECT_OPENED",
                store.getAllEvents().get(0).getType());

        assertTrue(
                store.getAllEvents().get(0).getDetails()
                        .contains("Name unavailable"));
    }

    @Test
    void testPackageClosingWithUnavailableName() {
        storeTelemetryData store = new storeTelemetryData();
        telemetryPlugin plugin = createPlugin(store);
        bluejAdapter adapter = new bluejAdapter(plugin);

        adapter.packageClosing(null);

        assertEquals(
                "PROJECT_CLOSED",
                store.getAllEvents().get(0).getType());

        assertTrue(
                store.getAllEvents().get(0).getDetails()
                        .contains("Name unavailable"));
    }

    @Test
    void testExtensionName() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        assertEquals("BlueJ Telemetry", extension.getName());

    }

    @Test
    void testExtensionVersion() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        assertEquals("1.1", extension.getVersion());
    }

    @Test
    void testExtensionDescription() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();
        assertEquals(
                "Student Coding Telemetry Analytics Extension",
                extension.getDescription());
    }

    @Test
    void testCompileErrorRecordsMessageAndLine() {
        telemetryPlugin plugin = new telemetryPlugin();
        bluejAdapter adapter = new bluejAdapter(plugin);

        CompileEvent event = new CompileEvent(
                CompileEvent.EventType.COMPILE_ERROR_EVENT,
                new File[0]);

        event.setErrorMessage("Missing semicolon");
        event.setErrorLineNumber(12);

        adapter.compileError(event);

        assertEquals(1, plugin.getAllEvents().size());

        eventTelemetry recorded = plugin.getAllEvents().get(0);

        assertEquals(eventTypes.COMPILATION_FAILED, recorded.getTypeEnum());
        assertTrue(recorded.getDetails().contains("Line 12"));
        assertTrue(recorded.getDetails().contains("Missing semicolon"));
    }

    @Test
    void testCompileErrorWithNullMessageUsesUnknownError() {
        telemetryPlugin plugin = new telemetryPlugin();
        bluejAdapter adapter = new bluejAdapter(plugin);

        CompileEvent event = new CompileEvent(
                CompileEvent.EventType.COMPILE_ERROR_EVENT,
                new File[0]);

        event.setErrorLineNumber(5);

        adapter.compileError(event);

        assertTrue(plugin.getAllEvents().get(0)
                .getDetails().contains("Unknown Error"));
    }

    @Test
    void testCompileFailedDoesNotDuplicateCompileError() {
        telemetryPlugin plugin = new telemetryPlugin();
        bluejAdapter adapter = new bluejAdapter(plugin);

        CompileEvent event = new CompileEvent(
                CompileEvent.EventType.COMPILE_ERROR_EVENT,
                new File[0]);

        event.setErrorMessage("Syntax error");
        event.setErrorLineNumber(8);

        adapter.compileError(event);
        adapter.compileFailed(null);

        assertEquals(1, plugin.getAllEvents().size());
    }

    @Test
    void testCompileStartedResetsFailureFlag() {
        telemetryPlugin plugin = new telemetryPlugin();
        bluejAdapter adapter = new bluejAdapter(plugin);

        CompileEvent errorEvent = new CompileEvent(
                CompileEvent.EventType.COMPILE_ERROR_EVENT,
                new File[0]);

        errorEvent.setErrorMessage("Syntax error");
        errorEvent.setErrorLineNumber(8);

        adapter.compileError(errorEvent);
        adapter.compileFailed(null);

        adapter.compileStarted(null);
        adapter.compileFailed(null);

        assertEquals(3, plugin.getAllEvents().size());

        assertEquals(eventTypes.COMPILATION_FAILED,
                plugin.getAllEvents().get(0).getTypeEnum());

        assertEquals(eventTypes.COMPILATION_STARTED,
                plugin.getAllEvents().get(1).getTypeEnum());

        assertEquals(eventTypes.COMPILATION_FAILED,
                plugin.getAllEvents().get(2).getTypeEnum());
    }

    @Test
    void testInvocationFinishedNormally() {
        telemetryPlugin plugin = new telemetryPlugin();
        bluejAdapter adapter = new bluejAdapter(plugin);

        ExecutionEvent execution = new ExecutionEvent((bluej.pkgmgr.Package) null);
        execution.setResult(ExecutionEvent.Result.NORMAL_EXIT);

        InvocationFinishedEvent event = new InvocationFinishedEvent(execution);

        adapter.invocationFinished(event);

        assertEquals(1, plugin.getAllEvents().size());

        eventTelemetry recorded = plugin.getAllEvents().get(0);

        assertEquals(eventTypes.PROGRAM_EXECUTED, recorded.getTypeEnum());
        assertTrue(recorded.getDetails().contains("successfully"));
    }

    @Test
    void testInvocationFinishedWithException() {
        telemetryPlugin plugin = new telemetryPlugin();
        bluejAdapter adapter = new bluejAdapter(plugin);

        ExecutionEvent execution = new ExecutionEvent((bluej.pkgmgr.Package) null);
        execution.setResult(ExecutionEvent.Result.EXCEPTION_EXIT);

        InvocationFinishedEvent event = new InvocationFinishedEvent(execution);

        adapter.invocationFinished(event);

        assertEquals(1, plugin.getAllEvents().size());

        eventTelemetry recorded = plugin.getAllEvents().get(0);

        assertEquals(eventTypes.RUNTIME_EXCEPTION, recorded.getTypeEnum());
        assertTrue(recorded.getDetails().contains("exception"));
    }

}
