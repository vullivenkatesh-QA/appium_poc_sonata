package com.example.mobile.driver;

import com.example.mobile.support.FrameworkConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

/**
 * Builds an Android Appium session from the current framework configuration.
 */
public final class DriverFactory {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private DriverFactory() {
    }

    public static AndroidDriver createDriver() {
        FrameworkConfig config = FrameworkConfig.fromEnvironment();
        UiAutomator2Options options = new UiAutomator2Options()
                .setAutomationName("UiAutomator2")
                .setDeviceName(config.deviceName())
                .setNoReset(false);
        options.setCapability("uiautomator2ServerLaunchTimeout", 60_000);
        options.setCapability("adbExecTimeout", 60_000);

        if (!config.platformVersion().isBlank()) {
            options.setPlatformVersion(config.platformVersion());
        }
        if (!config.udid().isBlank()) {
            options.setUdid(config.udid());
        }
        if (!config.app().isBlank()) {
            options.setApp(resolveAppReference(config.app()));
        } else {
            if (config.appPackage().isBlank() || config.appActivity().isBlank()) {
                throw new IllegalArgumentException(
                        "Set APPIUM_APP or both APPIUM_APP_PACKAGE and APPIUM_APP_ACTIVITY.");
            }
            options.setAppPackage(config.appPackage());
            options.setAppActivity(config.appActivity());
        }
        addCloudOptions(options, config);

        try {
            AndroidDriver driver = new AndroidDriver(URI.create(config.serverUrl()).toURL(), options);
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            return driver;
        } catch (MalformedURLException exception) {
            throw new IllegalArgumentException("Invalid Appium server URL: " + config.serverUrl(), exception);
        }
    }

    private static String resolveAppReference(String app) {
        Path appPath = Path.of(app);
        if (Files.isRegularFile(appPath)) {
            return appPath.toAbsolutePath().normalize().toString();
        }
        if (app.startsWith("bs://") || app.startsWith("sauce-storage:")
                || app.startsWith("storage:") || app.startsWith("http://")
                || app.startsWith("https://")) {
            return app;
        }
        throw new IllegalArgumentException(
                "App file does not exist: " + appPath.toAbsolutePath().normalize()
                        + ". For a cloud app, use its provider's remote app identifier.");
    }

    private static void addCloudOptions(UiAutomator2Options options, FrameworkConfig config) {
        if (config.cloudOptionsJson().isBlank()) {
            return;
        }
        try {
            Map<String, Object> cloudOptions = OBJECT_MAPPER.readValue(
                    config.cloudOptionsJson(), new TypeReference<>() {
                    });
            options.setCapability(config.cloudOptionsCapability(), cloudOptions);
        } catch (IOException exception) {
            throw new IllegalArgumentException("APPIUM_CLOUD_OPTIONS_JSON must be a JSON object.", exception);
        }
    }
}
