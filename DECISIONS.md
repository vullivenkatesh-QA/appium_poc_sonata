# Decisions

## Project structure

- `driver/` owns session construction and a `ThreadLocal` driver lifecycle, keeping session details out of test steps.
- `pages/` holds screen locators and user actions. Tests describe journeys rather than embedding selectors.
- `steps/` translates Gherkin into page actions and release assertions.
- `support/` contains external configuration/data loading, scenario lifecycle evidence, and the TestNG retry analyzer.
- `features/` and `testdata/` separate business-readable scenarios and expected values from Java code.
- The Maven test runner is Cucumber-on-TestNG so its retry analyzer can be attached directly to each scenario invocation. The data provider is parallel-capable, while the default thread count is one to protect a single local device.
- APKs and credentials are excluded from source control. The artifact is supplied locally or provisioned by a CI/cloud job.

## AI tool use and corrections

AI assistance was used to draft the framework layout, Maven dependencies, page-object boundaries, BDD scenarios, and the first pass of the setup/run documentation. The Android package, launch activity, and UI hierarchy were checked against `TUIChallengeApp.apk` using `aapt dump badging`, `adb shell dumpsys package`, and UI hierarchy inspection. Corrections made from that evidence included:

- Replacing guessed selectors with the app's observed Compose test-tag resource IDs for login, date-picker, results, category tabs, and result cards.
- Matching the app's actual validation text (`Required`) and treating date-picker cancel as distinct from confirmation.
- Using actual result names and card labels observed in the rendered All, Hotels, and Holidays tabs instead of inventing a booking/purchase flow.
- Integrating retry handling on the Cucumber TestNG runner method rather than leaving an unused TestNG retry utility.

The SharePoint link initially required sign-in, but the intended TUI APK was subsequently made available in the workspace. The implementation and five scenarios target that TUI challenge app.

## Why these five scenarios

The selected scenarios cover the highest-value risks visible in the challenge app, with breadth across its entry form and core search-result categories:

1. **Empty-form validation** catches a broken login gate and verifies all three required fields are identified.
2. **Date-picker cancellation** ensures dismissing the DOB picker does not silently satisfy the required date.
3. **Successful challenge login** covers DOB confirmation and verifies the initial mixed All results.
4. **Hotel-only results** checks the Hotels tab and guards against holiday cards leaking into that category.
5. **Holiday-only results** checks the Holidays tab and guards against hotel cards leaking into that category.

Together these exercise form validation, date-picker state, login navigation, mixed result rendering, and both category filters. The five are distinct Gherkin scenarios with no scenario outline expansion.

## What I would add with more time (not built here)

- A platform abstraction with `IOSDriver`/XCUITest options and iOS-specific page locators, then port the journeys to the iOS app.
- A configurable device pool and cloud-provider profiles, plus safer test-data reset/isolation for larger parallel suites.
- API-backed state setup where available, accessibility checks, and additional negative/boundary coverage after reviewing the real product requirements.
- Trend/history reporting, broader device coverage, and a retention policy beyond the current 14-day evidence artifact.

## CI plan: parallel iOS and Android

The repository includes `.github/workflows/android-tests.yml`. It compiles on pushes and pull requests. Once `TUI_APK_URL` and `RUN_ANDROID_E2E=true` are configured in repository Actions settings, it also runs the Android scenarios on a Linux emulator and uploads test evidence. To extend this to iOS, first add iOS driver support and obtain an iOS app artifact, then add a separate macOS/iOS simulator job. Each platform job should:

1. Install a pinned Java, Maven, Node, Appium server, and matching platform driver.
2. Fetch the platform app artifact from protected storage and start an isolated simulator/device session.
3. Inject the Appium endpoint, app ID/path, device identity, and cloud secrets as environment variables.
4. Run `mvn clean test` with platform-specific tags and one test thread per allocated device. To parallelize scenarios further, allocate separate devices/sessions rather than sharing a simulator.
5. Upload the Cucumber HTML/JSON reports, screenshots, Surefire results, and Appium logs even when tests fail.

The Android and iOS jobs can run concurrently in a platform matrix, while per-platform scenario parallelism should be bounded by the number of available devices. Credentials and app artifacts should be stored in CI secrets/protected artifact storage, not committed to the repository.
