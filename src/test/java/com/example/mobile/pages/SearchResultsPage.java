package com.example.mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Locators and actions for the TUI All, Hotels, and Holidays result tabs.
 */
public class SearchResultsPage extends BasePage {
    private final By screenRoot = id("search_result_screen_root");
    private final By resultsContent = id("search_result_content_screen_root");
    private final By allTab = id("top_app_bar_all_tab");
    private final By hotelsTab = id("top_app_bar_hotels_tab");
    private final By holidaysTab = id("top_app_bar_holidays_tab");

    public SearchResultsPage(AppiumDriver driver) {
        super(driver);
        visible(screenRoot);
        visible(resultsContent);
    }

    public boolean isSelected(String tabName) {
        return "true".equals(visible(tabLocator(tabName)).getAttribute("selected"));
    }

    public void selectTab(String tabName) {
        By tab = tabLocator(tabName);
        if (!"true".equals(visible(tab).getAttribute("selected"))) {
            click(tab);
        }
        wait.until(driver -> "true".equals(driver.findElement(tab).getAttribute("selected")));
    }

    public List<String> visibleResultNames() {
        return driver.findElements(AppiumBy.xpath(
                        "//*[starts-with(@resource-id,'content_card_hotel_name_')]"))
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    public boolean hasVisibleResult(String expectedName) {
        return visible(text(expectedName)).isDisplayed();
    }

    public boolean hasCategoryOnly(String excludedPrefix) {
        return visibleResultNames().stream().noneMatch(name -> name.startsWith(excludedPrefix));
    }

    private By tabLocator(String tabName) {
        return switch (tabName) {
            case "All" -> allTab;
            case "Hotels" -> hotelsTab;
            case "Holidays" -> holidaysTab;
            default -> throw new IllegalArgumentException("Unsupported results tab: " + tabName);
        };
    }
}
