# appium_poc_sonata

## Appium + Cucumber Android Test Framework

A Java 17, Maven, Appium, and Cucumber BDD framework using Page Objects, external JSON test data, scenario screenshots, retry handling, and a thread-local driver.

> **Target app:** `TUIChallengeApp.apk` (package `com.tui.qa.challenge`, activity `com.tui.qa.challenge.MainActivity`). The APK is intentionally excluded from Git; obtain the assignment artifact separately and place it in the project root before running from a fresh clone.

The verified local stack is Appium Server 4.1.0, UiAutomator2 10.8.2,
and Appium Java Client 11.1.0 (latest stable Maven release checked on
2026-12-12). All five scenarios passed on the `Medium_Phone` Android emulator
on 2026-12-14; see [`evidence/`](evidence/) for the report, screenshots, and log.

## Requirements

- Java 17 or newer (`java --version`)
- Maven 3.9 or newer (`mvn --version`)
- Node.js 20 or newer and npm
- Android SDK Platform Tools and an Android emulator or USB-connected device
- Appium Server and the UiAutomator2 driver
- `TUIChallengeApp.apk` in the project root (or set `APPIUM_APP` to another local APK or cloud app ID)

For an Android device, enable Developer options and USB debugging, connect it, then confirm it appears in `adb devices`. For an emulator, create/start an Android Virtual Device in Android Studio.

## Quick start (about 10-15 minutes)

1. Install Java 17, Maven, Node.js, and Android Studio/SDK if they are not already installed.
2. Install Appium and its Android driver:

   ```bash
   npm install --global appium
   appium driver install uiautomator2
   appium --version
   ```

3. Start an emulator or connect a device. Confirm `adb devices` lists it as `device`.
4. Put the separately supplied `TUIChallengeApp.apk` in the repository root.
5. Start Appium in a terminal:

   ```bash
   appium --address 127.0.0.1 --port 4723
   ```

6. In another terminal, from the repository root, run:

   ```bash
   mvn clean test
   ```

The test runner installs and launches the APK when creating each Appium session. The default local server is `http://127.0.0.1:4723`; the default APK path is `TUIChallengeApp.apk`.

The printable quick-start guide is available as [`RUNNING_THE_TESTS.docx`](RUNNING_THE_TESTS.docx).
For a beginner-friendly explanation of the execution flow, Java classes,
feature steps, JSON data, and where to make changes, see
[`FRAMEWORK_GUIDE.md`](FRAMEWORK_GUIDE.md).

## Push code and run GitHub Actions

The workflow at [`.github/workflows/android-tests.yml`](.github/workflows/android-tests.yml)
compiles the test code for pushes and pull requests to `main` or `master`.
The Android emulator end-to-end job is optional because the APK is excluded
from Git:

1. In GitHub, add an Actions repository secret named `TUI_APK_URL` containing
   a direct download URL for `TUIChallengeApp.apk`. If the download needs
   authentication, add `TUI_APK_AUTH_HEADER` with the required HTTP header.
2. Add the Actions repository variable `RUN_ANDROID_E2E` with value `true`.
   The workflow will download the APK, start an Android emulator and Appium,
   run the five scenarios, and upload reports/screenshots as an artifact.
3. If you have not connected this local repository to GitHub yet, create an
   empty GitHub repository, then set its remote and push the branch:

   ```bash
   git remote add origin https://github.com/<owner>/<repository>.git
   git add .
   git commit -m "Add TUI Appium test framework"
   git push -u origin main
   ```

Use your GitHub CLI/browser login or an approved credential manager to
authenticate Git pushes; do not put a token in the remote URL or source files.
The workflow can also be started manually from the GitHub Actions tab.

## Configuration

System properties take precedence over environment variables. Environment-variable names are the property names in uppercase with dots changed to underscores.

| Property | Environment variable | Default | Purpose |
| --- | --- | --- | --- |
| `appium.server.url` | `APPIUM_SERVER_URL` | `http://127.0.0.1:4723` | Local Appium or cloud endpoint |
| `appium.device.name` | `APPIUM_DEVICE_NAME` | `Android Emulator` | Device name |
| `appium.platform.version` | `APPIUM_PLATFORM_VERSION` | unset | Android OS version |
| `appium.udid` | `APPIUM_UDID` | unset | Connected device/emulator ID |
| `appium.app` | `APPIUM_APP` | `TUIChallengeApp.apk` | Local APK path or supported cloud app reference |
| `appium.app.package` | `APPIUM_APP_PACKAGE` | `com.tui.qa.challenge` | Existing installed app package (when no APK is supplied) |
| `appium.app.activity` | `APPIUM_APP_ACTIVITY` | `com.tui.qa.challenge.MainActivity` | Launch activity (when no APK is supplied) |
| `appium.cloud.options.json` | `APPIUM_CLOUD_OPTIONS_JSON` | unset | JSON object for provider capabilities |
| `appium.cloud.options.capability` | `APPIUM_CLOUD_OPTIONS_CAPABILITY` | `bstack:options` | Vendor capability key for cloud options |
| `test.wait.seconds` | `TEST_WAIT_SECONDS` | `15` | Explicit element wait |
| `test.retry.count` | n/a | `1` | Maximum retries after a scenario failure |
| `test.thread.count` | n/a | `1` | TestNG parallel data-provider thread count |

Example using a different local APK and a particular device:

```bash
APPIUM_APP=/path/to/another-app.apk \
APPIUM_UDID=emulator-5554 \
mvn clean test
```

For an already-installed app, unset `APPIUM_APP` and provide `APPIUM_APP_PACKAGE` and `APPIUM_APP_ACTIVITY`. For a cloud device, set `APPIUM_SERVER_URL`, use the provider's remote app ID in `APPIUM_APP`, and supply its vendor options as JSON. Put cloud credentials in your secret manager/environment, never in source control. The default options key is for BrowserStack; change it for your provider. The driver accepts provider-style remote app references and options, but a cloud session has not been run because provider credentials and an uploaded app artifact are not available in this workspace.

The driver is stored in a `ThreadLocal`. Local execution defaults to one scenario thread so a single device is never shared concurrently. Increase `-Dtest.thread.count=N` only when the Appium endpoint provisions a distinct device/session for each concurrent worker.

## Scenarios and tags

Exactly five scenarios are defined in [`tui-challenge.feature`](src/test/resources/features/tui-challenge.feature):

1. Empty-login validation across username, password, and date of birth.
2. Date-picker cancellation leaves only the date-of-birth field in error.
3. Complete login opens mixed hotel/holiday results.
4. The Hotels tab filters out holiday cards.
5. The Holidays tab filters out hotel cards.

Run all five:

```bash
mvn clean test
```

Run selected categories:

```bash
mvn clean test -Dcucumber.filter.tags="@smoke"
mvn clean test -Dcucumber.filter.tags="@hotels or @holidays"
```

Tags are `@android`, `@release`, `@smoke`, `@validation`, `@date-picker`, `@login`, `@results`, `@hotels`, and `@holidays`.

## Reports and execution evidence

Each run generates:

- [`evidence/cucumber-report.html`](evidence/cucumber-report.html) — Cucumber HTML report with end-of-scenario screenshots attached.
- `evidence/cucumber-report.json` — machine-readable Cucumber results.
- `evidence/screenshots/` — one PNG per executed scenario.
- `evidence/test-execution.log` — terminal output from the recorded verification run.
- `target/surefire-reports/` — Maven/TestNG results.

To retain a terminal log for another run:

```bash
mvn clean test 2>&1 | tee evidence/test-execution.log
```

## Project layout

```text
src/test/java/com/example/mobile/
  driver/       Appium driver creation and ThreadLocal lifecycle
  pages/        Login and results Page Objects with app-specific locators/actions
  runner/       Cucumber + TestNG runner
  steps/        BDD step definitions and assertions
  support/      Configuration, JSON data loading, hooks, retry analyzer
src/test/resources/
  features/     Five release-critical Gherkin scenarios
  testdata/     External login fixture and expected-result JSON
evidence/       Generated HTML/JSON reports, screenshots, and run log
FRAMEWORK_GUIDE.md  Beginner walkthrough of the framework and scripts
DECISIONS.md    Architecture, AI decisions, scenario rationale, CI proposal
RUNNING_THE_TESTS.docx  Word-format setup and execution guide
.github/workflows/android-tests.yml  GitHub Actions compile and Android E2E workflow
```

The driver/configuration layer is reusable for other Android apps. App-specific screens, Compose test-tag resource IDs, test data, and scenarios live in the page objects, JSON, and feature files. iOS requires an iOS app artifact plus an `IOSDriver`/XCUITest configuration and iOS-specific locators; this assignment run is Android-only.

## Troubleshooting

- **No devices found:** run `adb devices`; authorize the USB debugging prompt or boot an AVD.
- **APK not found:** copy `TUIChallengeApp.apk` to the repository root or set `APPIUM_APP` to its absolute path.
- **Could not start a session:** verify Appium is running at `APPIUM_SERVER_URL`, the UiAutomator2 driver is installed, and the Android SDK is configured.
- **Appium driver compatibility warning:** update the installed UiAutomator2 driver for the selected Appium server version with `appium driver update uiautomator2`.
- **Cloud session rejected:** check the endpoint, app ID, provider-specific capability key, and secret values.
- **A scenario fails:** inspect the HTML report, attached screenshot, `evidence/test-execution.log`, and Appium server log.
