package com.example.mobile.pages;

import com.example.mobile.support.TestData;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Locators and actions for the TUI challenge login screen.
 */
public class LoginPage extends BasePage {
    private final TestData data = TestData.load();
    private final By screenRoot = id("login_form_screen_root");
    private final By usernameField = id("username_input_field");
    private final By passwordField = id("password_input_field");
    private final By dateOfBirthField = id("date_of_birth_field");
    private final By datePickerButton = id("date_of_birth_field_calendar_icon");
    private final By submitButton = id("login_form_submit_button");

    public LoginPage(AppiumDriver driver) {
        super(driver);
        visible(screenRoot);
    }

    public boolean hasTitle(String expectedTitle) {
        return visible(text(expectedTitle)).isDisplayed();
    }

    public void enterCredentials(TestData.Login login) {
        enterText(usernameField, login.username());
        enterText(passwordField, login.password());
        if (driver instanceof io.appium.java_client.android.AndroidDriver androidDriver
                && androidDriver.isKeyboardShown()) {
            androidDriver.hideKeyboard();
        }
    }

    public void openDatePicker() {
        click(datePickerButton);
    }

    public void selectTodayAndConfirm() {
        click(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Today\")"));
        click(id("date_of_birth_dialog_confirm_button"));
    }

    public void cancelDatePicker() {
        click(id("date_of_birth_dialog_cancel_button"));
    }

    public void submit() {
        click(submitButton);
    }

    public boolean hasRequiredErrors() {
        return hasRequiredError("username_input_field_error")
                && hasRequiredError("password_input_field_error")
                && hasRequiredError("date_of_birth_field_error");
    }

    public boolean hasOnlyDateOfBirthError() {
        return hasRequiredError("date_of_birth_field_error")
                && driver.findElements(id("username_input_field_error")).isEmpty()
                && driver.findElements(id("password_input_field_error")).isEmpty();
    }

    public boolean hasDateOfBirth() {
        WebElement dateOfBirth = visible(dateOfBirthField);
        return !dateOfBirth.getText().isBlank();
    }

    private boolean hasRequiredError(String fieldErrorId) {
        return visible(id(fieldErrorId)).getText().equals(data.expected().requiredFieldError());
    }
}
