package com.example.mobile.pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Provides waits and common interactions shared by the screen Page Objects.
 */
public abstract class BasePage {
    protected final AppiumDriver driver;
    protected final WebDriverWait wait;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    protected BasePage(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(
                Integer.getInteger("test.wait.seconds", 15)));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement clickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        logger.info("Tap {}", locator);
        clickable(locator).click();
    }

    protected void enterText(By locator, String text) {
        WebElement element = visible(locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Finds Compose test tags through the resource-id exposed in Android's UI tree.
     */
    protected By id(String resourceName) {
        if (resourceName.contains(":")) {
            return AppiumBy.xpath("//*[@resource-id=" + xpathLiteral(resourceName) + "]");
        }
        return AppiumBy.xpath("//*[@resource-id=" + xpathLiteral(resourceName)
                + " or contains(@resource-id," + xpathLiteral(":id/" + resourceName) + ")]");
    }

    protected By text(String value) {
        return AppiumBy.xpath("//*[@text=" + xpathLiteral(value) + "]");
    }

    protected static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        String[] parts = value.split("'", -1);
        return "concat('" + String.join("',\"'\",'", parts) + "')";
    }

}
