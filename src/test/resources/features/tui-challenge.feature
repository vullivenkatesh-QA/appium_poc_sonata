@android @release
Feature: TUI challenge login and search results
  Protect the required login fields and the hotel and holiday result categories.

  @smoke @validation
  Scenario: Require all login details
    Given the TUI challenge login screen is displayed
    When I submit the login form without entering any details
    Then all required login fields show validation errors

  @validation @date-picker
  Scenario: Keep date of birth required when its picker is cancelled
    Given the TUI challenge login screen is displayed
    When I enter credentials but cancel date-of-birth selection before submitting
    Then only the missing date of birth is reported

  @smoke @login @results
  Scenario: Log in and show mixed search results
    Given the TUI challenge login screen is displayed
    When I log in with the configured challenge profile
    Then the all-results screen shows both configured result types

  @smoke @hotels
  Scenario: Filter search results to hotels
    Given the TUI challenge login screen is displayed
    When I open the Hotels results tab
    Then hotel results are shown without holiday cards

  @smoke @holidays
  Scenario: Filter search results to holidays
    Given the TUI challenge login screen is displayed
    When I open the Holidays results tab
    Then holiday results are shown without hotel cards
