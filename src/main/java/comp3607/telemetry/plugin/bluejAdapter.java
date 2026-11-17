package comp3607.telemetry.plugin;

import bluej.extensions2.event.ClassEvent;
import bluej.extensions2.event.ClassListener;
import bluej.extensions2.event.CompileEvent;
import bluej.extensions2.event.CompileListener;
import bluej.extensions2.event.InvocationFinishedEvent;
import bluej.extensions2.event.InvocationFinishedListener;
import bluej.extensions2.event.PackageEvent;
import bluej.extensions2.event.PackageListener;
import comp3607.telemetry.events.eventTypes;
import comp3607.telemetry.telemetryPlugin;

/**
 * Adapts BlueJ IDE events into telemetry events that can be recorded
 * by the telemetry plugin.
 *
 * Listens for compilation, class, package, and method invocation events
 * and translates them into the corresponding telemetry event types.
 */
public class bluejAdapter implements CompileListener, ClassListener, PackageListener, InvocationFinishedListener {
    /** Telemetry plugin used to record events received from BlueJ. */
    private final telemetryPlugin extension;
    /**
     * Tracks whether a compilation failure has already been reported for the
     * current compilation.
     */
    private volatile boolean failureAlreadyReported = false;

    /**
     * Creates a BlueJ adapter connected to the supplied telemetry plugin.
     *
     * @param e the telemetry plugin that receives recorded events
     */
    public bluejAdapter(telemetryPlugin e) {
        this.extension = e;
    }

    /**
     * Handles the beginning of a compilation and resets the failure tracking flag.
     *
     * @param event the BlueJ compilation event
     */
    @Override
    public void compileStarted(CompileEvent event) {
        failureAlreadyReported = false;
        extension.recordEvent(eventTypes.COMPILATION_STARTED, "Compilation has started");
    }

    /**
     * Records a successful compilation.
     *
     * @param event the BlueJ compilation event
     */
    @Override
    public void compileSucceeded(CompileEvent event) {
        extension.recordEvent(eventTypes.COMPILATION_SUCCEEDED, "Compilation has succeeded");
    }

    /**
     * Handles a failed compilation, recording a generic failure if no
     * detailed compilation error has already been reported.
     *
     * @param event the BlueJ compilation event
     */
    @Override
    public void compileFailed(CompileEvent event) {
        if (!failureAlreadyReported) {
            extension.recordEvent(eventTypes.COMPILATION_FAILED,
                    "Compilation failed (no detail provided)");
        }
        failureAlreadyReported = false;
    }

    /**
     * Records a detailed compilation error, including its message and line number.
     *
     * @param event the BlueJ compilation event containing the error details
     */
    @Override
    public void compileError(CompileEvent event) {
        String errorMsg = (event.getErrorMessage() != null)
                ? event.getErrorMessage()
                : "Unknown Error";
        int errorLine = event.getErrorLineNumber();
        extension.recordEvent(eventTypes.COMPILATION_FAILED,
                "Error at Line " + errorLine + " - Error: " + errorMsg);
        failureAlreadyReported = true;
    }

    /**
     * Records a compilation warning.
     *
     * @param event the BlueJ compilation event
     */
    @Override
    public void compileWarning(CompileEvent event) {
        extension.recordEvent(eventTypes.COMPILATION_WARNING, "Compilation warning");
    }

    /**
     * Records a modification to a class in the BlueJ project.
     *
     * @param event the BlueJ class event containing the modified class
     */
    @Override
    public void classStateChanged(ClassEvent event) {
        extension.recordEvent(eventTypes.CLASS_MODIFIED,
                "Class modified: " + event.getBClass().getName());
    }

    /**
     * Records a class rename as a class modification event.
     *
     * @param event the BlueJ class event containing the renamed class
     */
    @Override
    public void classNameChanged(ClassEvent event) {
        extension.recordEvent(eventTypes.CLASS_MODIFIED,
                "Class renamed: " + event.getBClass().getName());
    }

    /**
     * Records the removal of a class from the BlueJ project.
     *
     * @param event the BlueJ class event containing the removed class
     */
    @Override
    public void classRemoved(ClassEvent event) {
        extension.recordEvent(eventTypes.CLASS_DELETED,
                "Class deleted: " + event.getBClass().getName());
    }

    /**
     * Records when a BlueJ package is opened, including its name when available.
     *
     * @param event the BlueJ package event
     */
    @Override
    public void packageOpened(PackageEvent event) {
        try {
            extension.recordEvent(eventTypes.PROJECT_OPENED,
                    "Project opened: " + event.getPackage().getName());
        } catch (Exception e) {
            extension.recordEvent(eventTypes.PROJECT_OPENED, "Project opened (Name unavailable)");
        }
    }

    /**
     * Records when a BlueJ package is closed, including its name when available.
     *
     * @param event the BlueJ package event
     */
    @Override
    public void packageClosing(PackageEvent event) {
        try {
            extension.recordEvent(eventTypes.PROJECT_CLOSED,
                    "Project closed: " + event.getPackage().getName());
        } catch (Exception e) {
            extension.recordEvent(eventTypes.PROJECT_CLOSED, "Project closed (Name unavailable)");
        }
    }

    /**
     * Records the result of a completed method invocation.
     *
     * Normal exits are recorded as successful executions, while exceptional
     * exits are recorded as runtime exceptions.
     *
     * @param event the BlueJ invocation event containing the execution result
     */
    @Override
    public void invocationFinished(InvocationFinishedEvent event) {
        if (event.getEventType() == InvocationFinishedEvent.EventType.NORMAL_EXIT) {
            extension.recordEvent(eventTypes.PROGRAM_EXECUTED, "Method executed successfully");
        } else if (event.getEventType() == InvocationFinishedEvent.EventType.EXCEPTION_EXIT) {
            // API does not expose the exception object, so log a generic message.
            extension.recordEvent(eventTypes.RUNTIME_EXCEPTION, "Method threw an exception");
        }
    }
}