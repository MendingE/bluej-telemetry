package comp3607.telemetry.plugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

import bluej.extensions2.BClass;
import bluej.extensions2.BPackage;
import bluej.extensions2.BProject;
import bluej.extensions2.BlueJ;
import bluej.extensions2.Extension;
import bluej.extensions2.MenuGenerator;
import bluej.extensions2.editor.JavaEditor;
import comp3607.telemetry.events.eventTypes;
import comp3607.telemetry.telemetryPlugin;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;

/**
 * BlueJ extension responsible for integrating the telemetry plugin
 * with the BlueJ IDE.
 *
 * Monitors project activity, class creation, editor changes, and user
 * inactivity. It also provides menu options and automatically exports
 * collected telemetry data.
 */

public class bluejTelemetryExtension extends Extension {
    /** Adapter that connects BlueJ events to the telemetry plugin. */
    private bluejAdapter adapter;
    /** Main telemetry plugin responsible for recording and exporting events. */
    private telemetryPlugin plugin;
    /** Timer responsible for periodically checking editor activity. */
    private Timer editorTimer;
    /** Timer responsible for automatically exporting telemetry data. */
    private Timer exportTimer;
    /** Names of projects currently known to the extension. */
    private final Set<String> knownProjects = new HashSet<>();
    /** Tracks known class names for each monitored project. */
    private final Map<String, Set<String>> knownClassesByProject = new HashMap<>();

    /**
     * Initializes the extension when BlueJ starts.
     *
     * Registers event listeners, creates the telemetry plugin, configures
     * the Tools menu, and starts editor monitoring and automatic exporting.
     *
     * @param bluej the BlueJ application instance
     */
    @Override
    public void startup(BlueJ bluej) {
        System.out.println("BlueJ Telemetry Extension started.");

        plugin = new telemetryPlugin();
        adapter = new bluejAdapter(plugin);

        bluej.addCompileListener(adapter);
        bluej.addClassListener(adapter);
        bluej.addPackageListener(adapter);
        bluej.addInvocationFinishedListener(adapter);

        bluej.setMenuGenerator(new MenuBuilder());

        plugin.startSession();
        beginEditorPolling(bluej);
        beginAutoExport();

        try {
            Class.forName("com.fasterxml.jackson.databind.ObjectMapper");
        } catch (ClassNotFoundException e) {
            System.out.println("CRITICAL ERROR: Jackson is missing from the JAR!");
        }
    }

    /**
     * Builds the Telemetry menu in the BlueJ Tools menu.
     *
     * Provides options for manually exporting collected data and
     * clearing stored telemetry events.
     */
    private class MenuBuilder extends MenuGenerator {

        /**
         * Creates and returns the Telemetry menu item.
         *
         * @param bp the BlueJ package associated with the Tools menu
         * @return the Telemetry menu containing export and clear actions
         */
        @Override
        public javafx.scene.control.MenuItem getToolsMenuItem(BPackage bp) {
            Menu telemetryMenu = new Menu("Telemetry");

            MenuItem exportItem = new MenuItem("Export Data Now");
            exportItem.setOnAction(e -> {
                exportData();
            });

            MenuItem clearItem = new MenuItem("Clear Collected Data");
            clearItem.setOnAction(e -> {
                plugin.clearEvents();
            });

            telemetryMenu.getItems().addAll(exportItem, clearItem);

            return telemetryMenu;
        }
    }

    /**
     * Starts periodic monitoring of open BlueJ projects and editor activity.
     *
     * Detects project creation and closure, class creation, editor changes,
     * and periods of user inactivity. Monitoring runs every second.
     *
     * @param bluej the BlueJ application instance to monitor
     */
    private void beginEditorPolling(BlueJ bluej) {
        editorTimer = new Timer(true);

        editorTimer.schedule(new TimerTask() {
            private final Map<String, Integer> lastLengthByClass = new HashMap<>();
            private long lastChangeTime = System.currentTimeMillis();
            private final long IDLE_THRESHOLD = 60_000;

            @Override
            public void run() {
                try {
                    BProject[] projects = bluej.getOpenProjects();
                    Set<String> currentProjects = new HashSet<>();
                    for (BProject p : projects) {
                        currentProjects.add(safeProjectName(p));
                    }
                    for (String name : currentProjects) {
                        if (!knownProjects.contains(name)) {
                            plugin.recordEvent(eventTypes.PROJECT_CREATED, "Project created/opened: " + name);
                        }
                    }
                    for (String name : new HashSet<>(knownProjects)) {
                        if (!currentProjects.contains(name)) {
                            plugin.recordEvent(eventTypes.PROJECT_DELETED, "Project closed/deleted: " + name);
                        }
                    }
                    knownProjects.clear();
                    knownProjects.addAll(currentProjects);

                    for (BProject project : projects) {
                        String projectName = safeProjectName(project);
                        BClass[] classes;
                        try {
                            classes = project.getPackage("").getClasses();
                        } catch (Exception ex) {
                            continue;
                        }

                        Set<String> currentClasses = new HashSet<>();
                        for (BClass c : classes)
                            currentClasses.add(c.getName());

                        Set<String> known = knownClassesByProject.computeIfAbsent(projectName, k -> new HashSet<>());
                        for (String cls : currentClasses) {
                            if (!known.contains(cls)) {
                                plugin.recordEvent(eventTypes.CLASS_CREATED,
                                        "Class created: " + cls + " (project: " + projectName + ")");
                            }
                        }
                        known.clear();
                        known.addAll(currentClasses);

                        for (BClass c : classes) {
                            JavaEditor editor;
                            try {
                                editor = c.getJavaEditor();
                            } catch (Exception ex) {
                                continue;
                            }
                            if (editor == null)
                                continue;

                            String key = projectName + "::" + c.getName();
                            int currentLength = editor.getTextLength();
                            Integer last = lastLengthByClass.get(key);

                            if (last == null) {
                                lastLengthByClass.put(key, currentLength);
                                continue;
                            }
                            if (currentLength != last) {
                                int delta = currentLength - last;
                                lastLengthByClass.put(key, currentLength);
                                lastChangeTime = System.currentTimeMillis();
                                plugin.recordEvent(eventTypes.EDITOR_TYPED,
                                        "Edit in " + c.getName() + " (delta=" + delta + " chars)");
                            }
                        }
                    }

                    if (System.currentTimeMillis() - lastChangeTime > IDLE_THRESHOLD) {
                        plugin.recordEvent(eventTypes.EDITOR_IDLE, "User is inactive");
                        lastChangeTime = System.currentTimeMillis();
                    }
                } catch (Exception e) {
                }
            }
        }, 0, 1000);
    }

    /**
     * Safely retrieves the name of a BlueJ project.
     *
     * If the project name cannot be retrieved, a fallback identifier
     * based on the project's identity hash code is returned.
     *
     * @param p the BlueJ project whose name is required
     * @return the project name, or a fallback identifier if unavailable
     */
    private static String safeProjectName(BProject p) {
        try {
            return p.getName();
        } catch (Exception e) {
            return "UnknownProject@" + System.identityHashCode(p);
        }
    }

    /**
     * Starts a background timer that automatically exports telemetry data.
     *
     * Exports JSON and PDF reports to the user's Desktop every ten seconds.
     */
    private void beginAutoExport() {
        exportTimer = new Timer(true);
        exportTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (plugin != null) {
                    String desktopPath = System.getProperty("user.home") + java.io.File.separator + "Desktop";
                    String jsonPath = desktopPath + java.io.File.separator + "telemetry_data.json";
                    String pdfPath = desktopPath + java.io.File.separator + "telemetry_data.pdf";
                    try {
                        plugin.exportFiles(jsonPath, pdfPath);
                        System.out.println("Auto-exported telemetry to Desktop.");
                    } catch (Exception ex) {
                        System.out.println("Auto-export failed: " + ex.getMessage());
                    }
                }
            }
        }, 10_000, 10_000);
    }

    /**
     * Manually exports the collected telemetry data to the user's Desktop.
     *
     * Generates both JSON and PDF files using the telemetry plugin.
     */
    public void exportData() {
        try {
            String desktopPath = System.getProperty("user.home") + java.io.File.separator + "Desktop";
            String jsonPath = desktopPath + java.io.File.separator + "telemetry_data.json";
            String pdfPath = desktopPath + java.io.File.separator + "telemetry_data.pdf";
            plugin.exportFiles(jsonPath, pdfPath);
            System.out.println("Manual Export Completed! Check your Desktop.");
        } catch (Exception e) {
            System.out.println("Error exporting files: " + e.getMessage());
        }
    }

    /**
     * Shuts down the extension when BlueJ closes or the extension is terminated.
     *
     * Cancels background timers, records the end of the telemetry session,
     * and performs a final data export.
     */
    @Override
    public void terminate() {
        if (editorTimer != null)
            editorTimer.cancel();
        if (exportTimer != null)
            exportTimer.cancel();
        if (plugin != null) {
            plugin.endSession();
            exportData();
        }
    }

    /**
     * Checks whether the installed BlueJ Extensions API version is supported.
     *
     * @return true if the major Extensions API version is 3 or higher;
     *         false otherwise
     */
    @Override
    public boolean isCompatible() {
        return getExtensionsAPIVersionMajor() >= 3;
    }

    /**
     * Retrieves the display name of this extension.
     *
     * @return the extension name
     */
    @Override
    public String getName() {
        return "BlueJ Telemetry";
    }

    /**
     * Retrieves the current version of this extension.
     *
     * @return the extension version
     */
    @Override
    public String getVersion() {
        return "1.1";
    }

    /**
     * Retrieves a brief description of this extension.
     *
     * @return a description of the BlueJ Telemetry extension
     */
    @Override
    public String getDescription() {
        return "Student Coding Telemetry Analytics Extension";
    }
}