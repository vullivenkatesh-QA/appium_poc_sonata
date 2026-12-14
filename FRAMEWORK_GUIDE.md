# Beginner's Guide to the Mobile Test Framework

This guide explains how one test travels through the project, what each file is
for, and where to make a change when you want to add or update a test.

## 1. The big picture

This is an automated Android app tester. Instead of a person tapping the app,
Appium sends taps and text through Android's automation service. Cucumber lets
the test steps be written as readable sentences, and Java connects those
sentences to the app.

The project separates responsibilities so that a change to one part does not
need to be copied into every other part:

| Part | In simple terms | Example |
| --- | --- | --- |
| Feature | The test story and expected behavior | "Require all login details" |
| Step definition | Java code that understands a feature sentence | `allRequiredLoginFieldsShowValidationErrors` |
| Page Object | Knows which controls are on a screen and how to use them | `LoginPage.submit()` |
| Driver | The Appium connection that controls the emulator or phone | `AndroidDriver` |
| Test data | Values and expected text kept outside Java | `tui-challenge.json` |
| Hook | Code Cucumber runs before or after a scenario | Start a session; save a screenshot |

This separation is called the Page Object Model (POM). A step says what the
person is trying to do. A page object knows how to do it on that screen.

## 2. What happens when `mvn clean test` runs?

The run follows this path:

1. Maven reads `pom.xml`, downloads the Java libraries, compiles the test code,
   and starts the test runner.
2. `TestRunner` asks Cucumber to read the `.feature` files and find matching
   Java step definitions.
3. Before each scenario, `ScenarioHooks` asks `DriverManager` for an Appium
   session.
4. `DriverFactory` reads the settings, builds Android capabilities, and
   connects to the Appium server. Appium installs or launches the APK.
5. Cucumber runs each `Given`, `When`, and `Then` Java method in order.
   The methods call Page Objects to find and operate the app controls.
6. Assertions compare what the app shows with the expected values in the JSON
   test data.
7. After the scenario, the hook saves and attaches a screenshot, then closes
   the Appium session.
8. Cucumber writes the HTML and JSON reports under `evidence/`.

The hook makes a fresh session per scenario. This avoids test state leaking
from one scenario to another.

## 3. Project map

```text
pom.xml
  Maven dependencies, Java version, compiler, and test-runner settings

src/test/java/com/example/mobile/
  driver/
    DriverFactory.java       Builds the Appium Android session
    DriverManager.java       Stores and closes the session safely per thread
  pages/
    BasePage.java            Shared waits, taps, typing, and locator helpers
    LoginPage.java            Login screen locators and actions
    SearchResultsPage.java   Results screen locators and actions
  runner/
    TestRunner.java          Connects Cucumber features to TestNG
  steps/
    TuiChallengeSteps.java   Java implementations of feature sentences
  support/
    FrameworkConfig.java     Reads device, app, and server settings
    RetryAnalyzer.java       Retries a failed scenario if configured
    ScenarioHooks.java       Starts sessions and saves screenshots
    TestData.java            Loads JSON values into Java records

src/test/resources/
  features/tui-challenge.feature
  testdata/tui-challenge.json

evidence/
  cucumber-report.html       Human-readable Cucumber report
  cucumber-report.json       Machine-readable Cucumber results
  screenshots/               One screenshot per scenario
  test-execution.log         Example terminal output
```

## 4. What each Java file does

### `DriverFactory.java` - connect Java to Appium

This class prepares the capabilities Appium needs, such as the device name,
device ID, automation engine, and app to launch. It then connects to
`APPIUM_SERVER_URL` and returns an `AndroidDriver`.

The factory accepts either:

- A local APK file, normally `TUIChallengeApp.apk`; or
- An app reference supported by a cloud provider.

Cloud-specific options are read from `APPIUM_CLOUD_OPTIONS_JSON`. The longer
startup timeouts give slower emulators additional time to start Android's
automation service. This project currently creates Android sessions; iOS
support would require an iOS driver and platform-specific setup.

### `DriverManager.java` - keep the session for the current test thread

`ThreadLocal` means each Java worker thread has its own driver slot. This
prevents two parallel scenarios from accidentally using the same driver
object. `startDriver()` creates the session, `getDriver()` retrieves it, and
`quitDriver()` closes and removes it.

The suite defaults to one test thread. To run scenarios in parallel safely,
configure a separate device or cloud session for each worker; `ThreadLocal`
does not create additional devices by itself.

### `FrameworkConfig.java` - read run settings

This record gathers configuration into one object. For each setting, the
framework checks:

1. A Java system property (for example `-Dappium.udid=emulator-5554`).
2. An environment variable (for example `APPIUM_UDID`).
3. The default value in the code.

This lets the same test code run on a laptop or in a CI/cloud job without
editing Java files.

### `BasePage.java` - shared screen helpers

Both screen Page Objects inherit this class. It provides explicit waits,
clicking, typing, and helpers for locating elements by resource ID or visible
text.

The resource-ID helper uses XPath to match the `resource-id` attribute. The
challenge app is built with Jetpack Compose, and this locator strategy matches
the identifiers exposed in its Android accessibility hierarchy.

### `LoginPage.java` - login screen actions

This Page Object owns the login screen's selectors and actions. Its methods
enter credentials, open or cancel the date picker, confirm today's date,
submit the form, and check validation errors. The test steps do not need to
know how the fields are located.

### `SearchResultsPage.java` - results screen actions

This Page Object owns the All, Hotels, and Holidays tab selectors. It can
select a tab, check which tab is selected, and inspect the visible result
names. The tab-name switch deliberately rejects unknown tab names instead of
silently choosing a default.

### `TuiChallengeSteps.java` - connect feature sentences to Java

The `@Given`, `@When`, and `@Then` annotations connect Java methods to the
matching sentences in the feature file:

- `Given` normally establishes or checks the starting screen.
- `When` performs an action, such as submitting the form or changing tabs.
- `Then` checks the result with a TestNG assertion.

For example, the feature sentence "I submit the login form without entering
any details" maps to `iSubmitTheLoginFormWithoutEnteringAnyDetails()`, which
calls `LoginPage.submit()`.

### `TestData.java` and `tui-challenge.json` - keep values out of Java

`TestData` uses Jackson to read the JSON resource and map it into Java records:

- `Login` contains the sample username and password.
- `Expected` contains the title, required-field message, and tab names.
- `Results` contains the expected hotel and holiday names.

Change expected labels or sample values in the JSON rather than duplicating
them in the step definitions. Do not put real user or production credentials
in this file.

### `ScenarioHooks.java` - setup and cleanup around each scenario

The Cucumber `@Before` hook starts the Appium session. The `@After` hook takes
a screenshot, writes it to `evidence/screenshots/`, attaches it to the
Cucumber report, and closes the session in a `finally` block. The `finally`
cleanup runs even if saving the screenshot encounters an I/O error.

### `RetryAnalyzer.java` - retry a failed scenario

TestNG calls this analyzer after a scenario fails. By default, it allows one
retry. Change this with `-Dtest.retry.count=0` to disable retries or another
non-negative integer to set a different count. Retries can help with
occasional device startup problems, but they do not fix a consistently
failing test.

### `TestRunner.java` - configure Cucumber and TestNG

The runner tells Cucumber where to find feature files and Java step
definitions. It also names the HTML and JSON report files. TestNG runs each
Cucumber scenario as a test invocation and calls the retry analyzer when
needed. Parallel data-provider support is enabled, while the configured
default thread count is one.

### `pom.xml` - tell Maven how to build and test

Maven is the build tool. The `groupId`, `artifactId`, and `version` near the
top identify this project. The dependencies section lists libraries the test
code needs; they use test scope because this repository contains an automation
suite rather than a production Java application:

| Dependency | Why the project needs it |
| --- | --- |
| Appium Java Client | Starts Android sessions and sends app interactions |
| Selenium support | Supplies explicit waits and expected conditions |
| Cucumber Java | Connects Gherkin steps to annotated Java methods |
| Cucumber TestNG | Runs Cucumber scenarios through TestNG |
| TestNG | Provides test execution, data-provider support, and retry hooks |
| Jackson databind and JDK 8 datatype module | Reads JSON test data and supports Cucumber report serialization |
| SLF4J simple | Writes framework messages to the terminal |

The compiler plugin sets Java 17. Maven Surefire discovers and runs
`TestRunner`; its data-provider thread count comes from the
`test.thread.count` Maven property, which defaults to one. The plugin also
keeps Cucumber's online publishing prompt quiet.

## 5. Understanding the feature file

`tui-challenge.feature` contains exactly five scenarios. Tags such as
`@smoke` and `@validation` label a scenario so it can be selected from the
command line.

Each scenario is written as:

```gherkin
Given the starting state
When the user does something
Then the expected result is visible
```

Cucumber matches each sentence to a Java method by its annotation text. Keep
the sentence and annotation wording in sync when changing a step. A feature
should describe behavior in plain language; locators and low-level taps belong
in Page Objects.

For a concrete example, the Hotels scenario's `When` sentence maps to
`iOpenTheHotelsResultsTab()` in `TuiChallengeSteps`. That method performs the
shared login flow and asks `SearchResultsPage` to select Hotels. The following
`Then` sentence maps to `hotelResultsAreShownWithoutHolidayCards()`, which
checks the selected tab, expected hotel, and absence of holiday cards.

## 6. The five release checks

1. Submit an empty login form and verify all three required fields report
   errors.
2. Enter credentials, cancel the date picker, and verify only date of birth
   remains missing.
3. Confirm a date and log in; verify the All tab contains both result types.
4. Select Hotels and verify hotel results appear without holiday cards.
5. Select Holidays and verify holiday results appear without hotel cards.

These scenarios cover the required form, date-picker behavior, successful
navigation, and both result filters without repeating the same check.

## 7. Running the tests

Start Appium in one terminal:

```bash
appium --address 127.0.0.1 --port 4723
```

With the `Medium_Phone` emulator booted and the APK in the project root, run
from another terminal:

```bash
APPIUM_DEVICE_NAME=Medium_Phone \
APPIUM_UDID=emulator-5554 \
mvn clean test
```

For the default device configuration, the shorter command is:

```bash
mvn clean test
```

`clean` removes Maven's previous `target/` build output. `test` compiles the
project and runs the tests. The HTML report, JSON report, and screenshots are
updated during the run.

Run only tagged scenarios, for example:

```bash
mvn clean test -Dcucumber.filter.tags="@validation"
mvn clean test -Dcucumber.filter.tags="@hotels or @holidays"
```

For all device and cloud settings, setup steps, and troubleshooting, see
[README.md](README.md).

## 8. Where to make common changes

| Change you want | Files to update |
| --- | --- |
| Add a test journey | Add a scenario to `tui-challenge.feature`, then add matching annotated methods in `TuiChallengeSteps.java` |
| Change a screen locator or action | The Page Object for that screen (`LoginPage` or `SearchResultsPage`) |
| Change a test value or expected label | `tui-challenge.json`; update `TestData.java` only if the JSON structure changes |
| Use a different app or device | Environment variables or Java properties; do not hard-code machine-specific paths |
| Change a report plugin or dependency | `pom.xml` and the Cucumber `plugin` list in `TestRunner.java` |
| Change screenshot behavior | `ScenarioHooks.java` |
| Change retry count | `-Dtest.retry.count=N` when running Maven |

After a failure, start with `evidence/cucumber-report.html` and the matching
screenshot. Then check `evidence/test-execution.log` and the Appium server
output. A session-creation error usually points to the device, Appium server,
APK path, or Android automation setup; a failed assertion usually points to an
expected value, app behavior, or locator.
