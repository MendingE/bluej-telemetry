package comp3607.telemetry.events;

/**
 * Defines the types of events that can be recorded by the telemetry system.
 *
 * <p>
 * These values represent session activity, project and class changes,
 * editor activity, compilation results, and program execution events.
 * </p>
 */
public enum eventTypes {
    SESSION_STARTED, SESSION_ENDED,
    PROJECT_CREATED, CLASS_CREATED, CLASS_MODIFIED,
    EDITOR_TYPED, EDITOR_IDLE, COMPILATION_SUCCEEDED, COMPILATION_FAILED,
    PROGRAM_EXECUTED, PROJECT_DELETED, PROJECT_CLOSED, PROJECT_OPENED,
    CLASS_DELETED, COMPILATION_STARTED, RUNTIME_EXCEPTION, COMPILATION_WARNING;
}