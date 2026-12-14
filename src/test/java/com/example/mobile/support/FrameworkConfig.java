package com.example.mobile.support;

import java.util.Locale;

/**
 * Holds Appium settings read from Java properties, environment, or defaults.
 */
public record FrameworkConfig(
        String serverUrl,
        String deviceName,
        String platformVersion,
        String udid,
        String app,
        String appPackage,
        String appActivity,
        String cloudOptionsJson,
        String cloudOptionsCapability) {

    public static FrameworkConfig fromEnvironment() {
        return new FrameworkConfig(
                value("appium.server.url", "http://127.0.0.1:4723"),
                value("appium.device.name", "Android Emulator"),
                value("appium.platform.version", ""),
                value("appium.udid", ""),
                value("appium.app", "TUIChallengeApp.apk"),
                value("appium.app.package", "com.tui.qa.challenge"),
                value("appium.app.activity", "com.tui.qa.challenge.MainActivity"),
                value("appium.cloud.options.json", ""),
                value("appium.cloud.options.capability", "bstack:options"));
    }

    private static String value(String property, String defaultValue) {
        String configured = System.getProperty(property);
        if (configured == null || configured.isBlank()) {
            configured = System.getenv(property.toUpperCase(Locale.ROOT).replace('.', '_'));
        }
        return configured == null || configured.isBlank() ? defaultValue : configured.trim();
    }
}
