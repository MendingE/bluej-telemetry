
package comp3607.telemetry.unitTests;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Timer;
import java.util.TimerTask;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import comp3607.telemetry.telemetryPlugin;
import comp3607.telemetry.plugin.bluejTelemetryExtension;

class bluejTelemetryExtensionTest {

    @Test
    void terminateBeforeStartupDoesNotThrow() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        assertDoesNotThrow(extension::terminate);
    }

    @Test
    void exportBeforeStartupHandlesMissingPlugin() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        assertDoesNotThrow(extension::exportData);
    }

    @Test
    void extensionIsCompatibleWithInstalledBlueJApi() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        assertTrue(extension.isCompatible());
    }

    @Test
    void toolsMenuContainsBothTelemetryOptions() throws Exception {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        Class<?> menuBuilderClass = Class.forName(
                "comp3607.telemetry.plugin.bluejTelemetryExtension$MenuBuilder");

        var constructor = menuBuilderClass.getDeclaredConstructor(
                bluejTelemetryExtension.class);
        constructor.setAccessible(true);

        Object menuBuilder = constructor.newInstance(extension);

        var method = menuBuilderClass.getDeclaredMethod(
                "getToolsMenuItem",
                bluej.extensions2.BPackage.class);
        method.setAccessible(true);

        javafx.scene.control.MenuItem result = (javafx.scene.control.MenuItem) method.invoke(menuBuilder,
                (Object) null);

        assertInstanceOf(javafx.scene.control.Menu.class, result);

        javafx.scene.control.Menu menu = (javafx.scene.control.Menu) result;

        assertEquals(2, menu.getItems().size());
        assertEquals("Export Data Now", menu.getItems().get(0).getText());
        assertEquals("Clear Collected Data", menu.getItems().get(1).getText());
    }

    @Test
    void extensionReturnsCorrectName() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        assertEquals("BlueJ Telemetry", extension.getName());
    }

    @Test
    void extensionReturnsCorrectVersion() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        assertEquals("1.1", extension.getVersion());
    }

    @Test
    void extensionReturnsCorrectDescription() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        assertEquals(
                "Student Coding Telemetry Analytics Extension",
                extension.getDescription());
    }

    @Test
    void extensionCompatibilityCheckDoesNotThrow() {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        assertDoesNotThrow(extension::isCompatible);
    }

    @Test
    void exportDataWithInitializedPluginDoesNotThrow() throws Exception {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        var field = bluejTelemetryExtension.class.getDeclaredField("plugin");
        field.setAccessible(true);
        field.set(extension, new comp3607.telemetry.telemetryPlugin());

        assertDoesNotThrow(extension::exportData);
    }

    @Test
    void terminateWithInitializedPluginAndTimersDoesNotThrow()
            throws Exception {

        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        Field pluginField = bluejTelemetryExtension.class.getDeclaredField("plugin");
        pluginField.setAccessible(true);
        pluginField.set(extension, new comp3607.telemetry.telemetryPlugin());

        Field editorTimerField = bluejTelemetryExtension.class.getDeclaredField("editorTimer");
        editorTimerField.setAccessible(true);
        editorTimerField.set(extension, new Timer(true));

        Field exportTimerField = bluejTelemetryExtension.class.getDeclaredField("exportTimer");
        exportTimerField.setAccessible(true);
        exportTimerField.set(extension, new Timer(true));

        assertDoesNotThrow(extension::terminate);
    }

    @Test
    void autoExportTimerRunsWithInitializedPlugin() throws Exception {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        Field pluginField = bluejTelemetryExtension.class.getDeclaredField("plugin");
        pluginField.setAccessible(true);
        pluginField.set(extension, new comp3607.telemetry.telemetryPlugin());

        Method method = bluejTelemetryExtension.class.getDeclaredMethod("beginAutoExport");
        method.setAccessible(true);
        method.invoke(extension);

        Field timerField = bluejTelemetryExtension.class.getDeclaredField("exportTimer");
        timerField.setAccessible(true);

        Timer timer = (Timer) timerField.get(extension);

        timer.cancel();
    }

    @Test
    void clearMenuActionClearsEvents() throws Exception {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        comp3607.telemetry.telemetryPlugin plugin = new comp3607.telemetry.telemetryPlugin();

        plugin.recordEvent(
                comp3607.telemetry.events.eventTypes.PROJECT_CREATED,
                "Test project");

        Field pluginField = bluejTelemetryExtension.class.getDeclaredField("plugin");
        pluginField.setAccessible(true);
        pluginField.set(extension, plugin);

        Class<?> menuBuilderClass = Class.forName(
                "comp3607.telemetry.plugin.bluejTelemetryExtension$MenuBuilder");

        var constructor = menuBuilderClass.getDeclaredConstructor(
                bluejTelemetryExtension.class);
        constructor.setAccessible(true);

        Object menuBuilder = constructor.newInstance(extension);

        Method method = menuBuilderClass.getDeclaredMethod(
                "getToolsMenuItem",
                bluej.extensions2.BPackage.class);
        method.setAccessible(true);

        javafx.scene.control.Menu menu = (javafx.scene.control.Menu) method.invoke(menuBuilder, (Object) null);

        menu.getItems().get(1).fire();

        assertEquals(1, plugin.getAllEvents().size());
        assertEquals(
                "SESSION_STARTED",
                plugin.getAllEvents().get(0).getType());
        assertTrue(plugin.getAllEvents().get(0).getDetails()
                .contains("Data cleared by user"));
    }

    @Test
    void exportMenuActionDoesNotThrow() throws Exception {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        Field pluginField = bluejTelemetryExtension.class.getDeclaredField("plugin");
        pluginField.setAccessible(true);
        pluginField.set(extension, new comp3607.telemetry.telemetryPlugin());

        Class<?> menuBuilderClass = Class.forName(
                "comp3607.telemetry.plugin.bluejTelemetryExtension$MenuBuilder");

        var constructor = menuBuilderClass.getDeclaredConstructor(
                bluejTelemetryExtension.class);
        constructor.setAccessible(true);

        Object menuBuilder = constructor.newInstance(extension);

        Method method = menuBuilderClass.getDeclaredMethod(
                "getToolsMenuItem",
                bluej.extensions2.BPackage.class);
        method.setAccessible(true);

        javafx.scene.control.Menu menu = (javafx.scene.control.Menu) method.invoke(menuBuilder, (Object) null);

        assertDoesNotThrow(() -> menu.getItems().get(0).fire());
    }

    @Test
    void editorPollingTimerHandlesBlueJException() throws Exception {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        Method method = bluejTelemetryExtension.class.getDeclaredMethod(
                "beginEditorPolling",
                bluej.extensions2.BlueJ.class);
        method.setAccessible(true);

        method.invoke(extension, (bluej.extensions2.BlueJ) null);

        Field timerField = bluejTelemetryExtension.class.getDeclaredField(
                "editorTimer");
        timerField.setAccessible(true);

        Timer timer = (Timer) timerField.get(extension);

        try {
            // Allow the timer's initial task to execute.
            Thread.sleep(200);
        } finally {
            timer.cancel();
        }
    }

    @Test
    void safeProjectNameHandlesNullProject() throws Exception {
        Method method = bluejTelemetryExtension.class.getDeclaredMethod(
                "safeProjectName",
                bluej.extensions2.BProject.class);
        method.setAccessible(true);

        String result = (String) method.invoke(null, (Object) null);

        assertTrue(result.startsWith("UnknownProject@"));
    }

    @Test
    void autoExportTimerHandlesMissingPlugin() throws Exception {
        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        Method method = bluejTelemetryExtension.class.getDeclaredMethod(
                "beginAutoExport");
        method.setAccessible(true);
        method.invoke(extension);

        Field timerField = bluejTelemetryExtension.class.getDeclaredField(
                "exportTimer");
        timerField.setAccessible(true);

        Timer timer = (Timer) timerField.get(extension);

        try {
            // Wait for the timer's initial 10-second delay.
            Thread.sleep(10_200);
        } finally {
            timer.cancel();
        }
    }

    @Test
    void autoExportTimerExportsFiles(@TempDir Path tempDir) throws Exception {
        String originalHome = System.getProperty("user.home");

        bluejTelemetryExtension extension = new bluejTelemetryExtension();

        try {
            // Create a temporary Desktop directory
            Path desktop = tempDir.resolve("Desktop");
            Files.createDirectories(desktop);

            System.setProperty("user.home", tempDir.toString());

            // Give the extension a real telemetry plugin
            Field pluginField = bluejTelemetryExtension.class.getDeclaredField("plugin");
            pluginField.setAccessible(true);
            pluginField.set(extension, new telemetryPlugin());

            // Start the automatic export timer
            Method beginAutoExport = bluejTelemetryExtension.class.getDeclaredMethod("beginAutoExport");
            beginAutoExport.setAccessible(true);
            beginAutoExport.invoke(extension);

            // Wait for the timer's first execution
            Thread.sleep(10_500);

            // Check that both files were exported
            assertTrue(Files.exists(desktop.resolve("telemetry_data.json")));
            assertTrue(Files.exists(desktop.resolve("telemetry_data.pdf")));

        } finally {
            // Restore the original user.home property
            System.setProperty("user.home", originalHome);

            // Stop the timer
            Field timerField = bluejTelemetryExtension.class.getDeclaredField("exportTimer");
            timerField.setAccessible(true);

            Timer timer = (Timer) timerField.get(extension);

            if (timer != null) {
                timer.cancel();
            }
        }
    }

}
