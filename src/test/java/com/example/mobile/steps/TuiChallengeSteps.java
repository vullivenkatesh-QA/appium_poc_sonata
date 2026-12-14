package com.example.mobile.steps;

import com.example.mobile.driver.DriverManager;
import com.example.mobile.pages.LoginPage;
import com.example.mobile.pages.SearchResultsPage;
import com.example.mobile.support.TestData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Maps TUI Gherkin steps to Page Object actions and assertions.
 */
public class TuiChallengeSteps {
    private final TestData data = TestData.load();
    private LoginPage loginPage;
    private SearchResultsPage searchResultsPage;

    @Given("the TUI challenge login screen is displayed")
    public void theTuiChallengeLoginScreenIsDisplayed() {
        loginPage = new LoginPage(DriverManager.getDriver());
        Assert.assertTrue(loginPage.hasTitle(data.expected().loginTitle()),
                "The TUI login screen should be displayed.");
    }

    @When("I submit the login form without entering any details")
    public void iSubmitTheLoginFormWithoutEnteringAnyDetails() {
        loginPage.submit();
    }

    @Then("all required login fields show validation errors")
    public void allRequiredLoginFieldsShowValidationErrors() {
        Assert.assertTrue(loginPage.hasRequiredErrors(),
                "Username, password, and date of birth should each show a required-field error.");
    }

    @When("I enter credentials but cancel date-of-birth selection before submitting")
    public void iEnterCredentialsButCancelDateOfBirthSelectionBeforeSubmitting() {
        loginPage.enterCredentials(data.login());
        loginPage.openDatePicker();
        loginPage.cancelDatePicker();
        loginPage.submit();
    }

    @Then("only the missing date of birth is reported")
    public void onlyTheMissingDateOfBirthIsReported() {
        Assert.assertTrue(loginPage.hasOnlyDateOfBirthError(),
                "Cancelling date selection should leave only the date-of-birth error.");
    }

    @When("I log in with the configured challenge profile")
    public void iLogInWithTheConfiguredChallengeProfile() {
        loginPage.enterCredentials(data.login());
        loginPage.openDatePicker();
        loginPage.selectTodayAndConfirm();
        Assert.assertTrue(loginPage.hasDateOfBirth(),
                "Confirming the date picker should populate the date-of-birth field.");
        loginPage.submit();
        searchResultsPage = new SearchResultsPage(DriverManager.getDriver());
    }

    @Then("the all-results screen shows both configured result types")
    public void theAllResultsScreenShowsBothConfiguredResultTypes() {
        Assert.assertTrue(searchResultsPage.isSelected(data.expected().allTab()),
                "The All results tab should be selected after login.");
        Assert.assertTrue(searchResultsPage.hasVisibleResult(data.results().allHotelsFirst()),
                "The first configured hotel should appear in All results.");
        Assert.assertTrue(searchResultsPage.hasVisibleResult(data.results().allHolidaysFirst()),
                "The first configured holiday should appear in All results.");
    }

    @When("I open the Hotels results tab")
    public void iOpenTheHotelsResultsTab() {
        logIn();
        searchResultsPage.selectTab(data.expected().hotelsTab());
    }

    @Then("hotel results are shown without holiday cards")
    public void hotelResultsAreShownWithoutHolidayCards() {
        Assert.assertTrue(searchResultsPage.isSelected(data.expected().hotelsTab()),
                "The Hotels tab should be selected.");
        Assert.assertTrue(searchResultsPage.hasVisibleResult(data.results().hotelFirst()),
                "The first configured hotel should appear.");
        Assert.assertTrue(searchResultsPage.hasCategoryOnly("Holiday:"),
                "Holiday cards should not appear in the Hotels tab.");
    }

    @When("I open the Holidays results tab")
    public void iOpenTheHolidaysResultsTab() {
        logIn();
        searchResultsPage.selectTab(data.expected().holidaysTab());
    }

    @Then("holiday results are shown without hotel cards")
    public void holidayResultsAreShownWithoutHotelCards() {
        Assert.assertTrue(searchResultsPage.isSelected(data.expected().holidaysTab()),
                "The Holidays tab should be selected.");
        Assert.assertTrue(searchResultsPage.hasVisibleResult(data.results().holidayFirst()),
                "The first configured holiday should appear.");
        Assert.assertTrue(searchResultsPage.hasCategoryOnly("Hotel:"),
                "Hotel cards should not appear in the Holidays tab.");
    }

    private void logIn() {
        theTuiChallengeLoginScreenIsDisplayed();
        iLogInWithTheConfiguredChallengeProfile();
    }
}
