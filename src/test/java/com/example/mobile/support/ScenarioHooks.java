package com.example.mobile.support;

import com.example.mobile.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Starts an Appium session before each scenario and saves evidence afterward.
 */
public class ScenarioHooks {
    private static final Logger LOGGER = LoggerFactory.getLogger(ScenarioHooks.class);

    @Before
    public void startSession() {
        DriverManager.startDriver();
    }

    @After
    public void captureEvidenceAndStopSession(Scenario scenario) {
        if (!DriverManager.hasDriver()) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver())
                    .getScreenshotAs(OutputType.BYTES);
            String fileName = scenario.getName().replaceAll("[^A-Za-z0-9._-]", "-") + ".png";
            Path screenshotPath = Path.of("evidence", "screenshots", fileName);
            Files.createDirectories(screenshotPath.getParent());
            Files.write(screenshotPath, screenshot);
            scenario.attach(screenshot, "image/png", fileName);
            LOGGER.info("Saved scenario evidence to {}", screenshotPath.toAbsolutePath());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save scenario screenshot.", exception);
        } finally {
            DriverManager.quitDriver();
        }
    }
}
