# Book Store Automation Tests
[![Run Automation Tests](https://github.com/Valeriya-hub/java-rest-assured-framework/actions/workflows/tests.yml/badge.svg?branch=main)](https://github.com/Valeriya-hub/java-rest-assured-framework/actions/workflows/tests.yml)
[![Nightly Regression](https://github.com/Valeriya-hub/java-rest-assured-framework/actions/workflows/nightly.yml/badge.svg?branch=main)](https://github.com/Valeriya-hub/java-rest-assured-framework/actions/workflows/nightly.yml)
![Total](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fvaleriya-hub.github.io%2Fjava-rest-assured-framework%2Flatest%2Fwidgets%2Fsummary.json&query=%24.statistic.total&label=test%20executions&color=blue)
![Passed](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fvaleriya-hub.github.io%2Fjava-rest-assured-framework%2Flatest%2Fwidgets%2Fsummary.json&query=%24.statistic.passed&label=passed&color=brightgreen)
![Skipped](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fvaleriya-hub.github.io%2Fjava-rest-assured-framework%2Flatest%2Fwidgets%2Fsummary.json&query=%24.statistic.skipped&label=skipped%20%28known%20issues%29&color=lightgrey)
![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Selenide](https://img.shields.io/badge/Selenide-7.17.0-blue)
![RestAssured](https://img.shields.io/badge/REST--Assured-5.5.0-green)
![Allure](https://img.shields.io/badge/Allure-2.35.5-red?logo=qameta)

This project contains automated tests for the Book Store application using a hybrid approach combining UI and API testing.

## ✨ Key Highlights

- **Hybrid API + UI approach**: test data is created and cleaned up via API, the UI is used only for the user journey under test.
- **Cross-browser nightly regression**: Chrome, Firefox and Edge matrix on GitHub Actions, with a separate Allure report per browser and trend history.
- **Smart infra-retry**: `InfraRetryAnalyzer` retries a test once, and only for known browser-infrastructure errors. Assertion failures are never retried, and every retry stays visible in Allure.
- **`KnownIssue` mechanism**: tests assert the *desired* behaviour and are reported as skipped while a product defect exists. When the defect is fixed, the test fails as a reminder to remove the marker.
- **14 documented findings** in the application under test (security exposure, unhandled 500s, non-standard status codes): see [Findings](#findings-in-the-application-under-test).

## 📊 Test Reports
- [Latest report (main, Chrome, full suite)](https://valeriya-hub.github.io/java-rest-assured-framework/latest/)
- Nightly regression: [Chrome](https://valeriya-hub.github.io/java-rest-assured-framework/nightly/chrome/) · [Firefox](https://valeriya-hub.github.io/java-rest-assured-framework/nightly/firefox/) · [Edge](https://valeriya-hub.github.io/java-rest-assured-framework/nightly/edge/)

Reports include trend history and failure categories (product defects, test defects, infrastructure).

## Tech Stack

- **Java 21** - Programming language
- **Maven** - Build tool and dependency management
- **Selenide 7.17.0** - UI automation framework (wrapper around Selenium WebDriver)
- **TestNG 7.10.2** - Test framework
- **Rest Assured 5.5.0** - API testing library
- **Allure 2.35.5** - Test reporting framework
- **AssertJ 3.27.7** - Assertion library
- **Jackson 2.22.4** - JSON processing
- **Log4j2** - request/response logging
- **GitHub Actions** - CI/CD (PR smoke, full suite on `main`, nightly cross-browser regression)
- **Dependabot** - automated dependency updates

## Project Structure

```
java-rest-assured-framework/
├── .github/
│   ├── allure/
│   │   └── categories.json
│   ├── pages/
│   │   └── index.html
│   ├── workflows/
│   │   ├── nightly.yml
│   │   └── tests.yml
│   └── dependabot.yml
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── api/
│   │       │   ├── client/         # API clients (Rest Assured)
│   │       │   └── model/          # Request/response models (Java records)
│   │       ├── auth/               # Session & token management
│   │       ├── config/             # Configurations (ConfigReader, Browser, Logging)
│   │       │   └── constants/      # Constants (API, UI, Auth)
│   │       └── ui/                 # Page Object models (Selenide)
│   └── test/
│       ├── java/
│       │   ├── api.assertions/     # Custom API assertions
│       │   ├── data/
│       │   │   ├── model/          # Reference data & test user (Book, TestUser)
│       │   │   ├── factory/        # Credentials factory & invalid payload builders
│       │   │   └── provider/       # TestNG data providers
│       │   ├── listener/           # Allure listeners, retry analyzer & custom attachments
│       │   └── tests/
│       │       ├── api/            # API tests
│       │       ├── base/           # Base test classes
│       │       ├── e2e/            # End-to-End scenarios (API + UI)
│       │       └── ui/             # UI tests (Selenide)
│       └── resources/              # Configuration files (properties, log4j2, JSON schemas)
├── pom.xml
├── testng.xml
└── README.md
```

## Test Coverage

Live numbers (executions, passed, skipped) are shown by the badges above and in the
**Behaviors** tab of the [latest Allure report](https://valeriya-hub.github.io/java-rest-assured-framework/latest/).
Some test methods are expanded by data providers into several executions (*Runs* column below).
Skipped tests are `KnownIssue` tests that track open application defects
(see [Findings](#findings-in-the-application-under-test)).

Legend: 🔥 = has a smoke test · 🐞 = known application defect · *Runs* = executions including data-provider rows
Sections follow the package structure (`tests.api`, `tests.ui`, `tests.e2e`); TestNG groups (`-Dgroups`) can overlap.

### API

| Epic | Endpoint | Positive | Negative / edge scenarios | Smoke | Methods / Runs | Class |
|------|----------|:--------:|---------------------------|:-----:|:--------------:|-------|
| Account | `POST /Account/v1/User` | 1 | duplicate username, missing fields (3), empty values (3) | 🔥 | 4 / 8 | `CreateUserApiTest` |
| Account | `POST /Account/v1/GenerateToken` | 1 | invalid password | 🔥 | 2 / 2 | `GenerateTokenApiTest` |
| Account | `POST /Account/v1/Login` | 1 | invalid password, non-existing user, empty values (3), missing fields (3) 🐞 #5, password exposed in response 🐞 #1 | 🔥 | 6 / 10 | `LoginApiTest` |
| Account | `GET /Account/v1/User/{id}` | 2 | no token, another user's id, non-existing id | 🔥 | 5 / 5 | `GetUserApiTest` |
| Catalog | `GET /BookStore/v1/Books` | 1 (incl. JSON schema) | - | 🔥 | 1 / 1 | `GetBooksApiTest` |
| Catalog | `GET /BookStore/v1/Book` | 1 | unavailable ISBN (3), missing ISBN parameter 🐞 #7 | 🔥 | 3 / 5 | `GetBookApiTest` |
| Collection | `POST /BookStore/v1/Books` | 1 | no token, another user's collection, unavailable ISBN (4), duplicate book, incorrect userId (2), empty collection, missing `userId` 🐞 #8, missing `collectionOfIsbns` 🐞 #9 | 🔥 | 9 / 13 | `AddBookApiTest` |
| Collection | `DELETE /BookStore/v1/Book` | 1 | no/malformed token (2), book not in collection (3), double delete, another user's collection, incorrect userId (2), missing `isbn` 🐞 #11, missing `userId` 🐞 #12 | 🔥 | 8 / 12 | `DeleteBookApiTest` |
| Collection | `PUT /BookStore/v1/Books/{isbn}` | 2 (incl. JSON schema) | not-allowed ISBNs (2), non-existent ISBN, incorrect userId (2), invalid body (4), another user's collection | 🔥 | 7 / 12 | `ReplaceBookApiTest` |

### UI

| Epic | Feature | Scenarios | Smoke | Methods / Runs | Class |
|------|---------|-----------|:-----:|:--------------:|-------|
| Catalog | Books page layout | URL, title, logo, search, table, required columns, pagination | 🔥 | 1 / 1 | `BookStoreTest` |
| Catalog | Book search | by full title, by partial text, non-existing book | | 3 / 3 | `BookSearchTest` |
| Catalog | Book details | URL, title, author, publisher, description, ISBN | | 1 / 1 | `BookDetailsTest` |
| Catalog | Cover integrity | covers stay bound to their book after search by full / partial title 🐞 #13 | | 2 / 2 | `BookCoverIntegrityTest` |
| Account | Guest access | unauthenticated user sees the Login button | 🔥 | 1 / 1 | `GuestAccessTest` |

### End-to-End (API setup + UI + API verification)

| Epic | Flow | Scenarios | Smoke | Methods / Runs | Class |
|------|------|-----------|:-----:|:--------------:|-------|
| Account | Login / logout | successful login (UI + cookie token), wrong password, empty password, logout and session not restored | 🔥 | 4 / 4 | `AuthorizationTest` |
| Collection | Add book | add via UI, verify via API | | 1 / 1 | `AddBookToCollectionTest` |
| Collection | Delete book | delete via UI (modal confirm), verify via API | | 1 / 1 | `DeleteBookFromCollectionTest` |

## Configuration

Settings live in `src/test/resources/config-{env}.properties` (default env: `qa`):

```properties
# Base URLs
ui.base.url=https://demoqa.com
api.base.url=https://demoqa.com

# UI routes
ui.path.books=/books
ui.path.login=/login
ui.path.profile=/profile

# Browser
browser=chrome
browser.size=1920x1080
headless.enabled=false

# Timeouts
ui.timeout.ms=8000
ui.polling.ms=200
ui.pageload.timeout.ms=45000
long.operation.timeout.sec=20
```

Any property can be overridden with `-D` (precedence: `-D` → properties file → default).

| Option | Default | Notes |
|--------|---------|-------|
| `-Dbrowser` | `chrome` | `chrome`, `firefox`, `edge` |
| `-Dheadless` | `false` locally, `true` when `CI` is set | |
| `-Dui.pageload.strategy` | `eager` | `normal`, `eager`, `none` |
| `-Dbrowser.no.sandbox` | `false` | CI-only fallback for Chromium sandbox problems |

## Running Tests

### Run all tests:
```bash
mvn clean test
```

### Run specific test class:
```bash
mvn test -Dtest=AuthorizationTest
```

### Run specific test method:
```bash
mvn test -Dtest=AuthorizationTest#authorizedUserSeesUsernameAndProfileIcon
```

### Run tests in Headless mode:
```bash
mvn clean test -Dheadless=true
```

## Test Groups

Tests are organized into TestNG groups so they can be run selectively,
without executing the full suite every time. 

Groups let CI run `smoke` on every pull request for fast feedback, the full suite on every push to `main`,
and `regression` nightly across browsers.

| Group        | Description                                           |
|--------------|-------------------------------------------------------|
| `smoke`      | Fast, critical-path checks                            |
| `regression` | Full coverage, including negative scenarios           |
| `ui`         | Tests that interact with the browser via Selenide     |
| `api`        | Pure API tests, no browser involved                   |
| `e2e`        | Cross-layer flows: UI action verified through the API |

### Running tests by group

```bash
# Run only smoke tests
mvn test -Dgroups=smoke

# Run only regression tests
mvn test -Dgroups=regression

# Run multiple groups at once (OR logic)
mvn test -Dgroups=smoke,api

# Exclude a group
mvn test -Dgroups=regression -DexcludedGroups=e2e
```

## Cross-browser execution

Supported browsers: **Chrome** (default), **Firefox**, **Edge**.

```bash
mvn test -Dbrowser=firefox
mvn test -Dbrowser=edge -Dheadless=true
```

| Trigger | Browsers | Scope | Report |
|---------|----------|-------|--------|
| Pull request | Chrome | `smoke` | workflow artifact |
| Push to `main` | Chrome | full suite | `/latest/` on GitHub Pages |
| Nightly (02:00 UTC) / manual | Chrome, Firefox, Edge (matrix) | `regression` (configurable) | `/nightly/<browser>/` |

Manual runs (`workflow_dispatch`) let you choose the browser, TestNG group and environment.
Reports are published only from the default branch.

**Page load strategy.** UI tests use `eager`: the public demo site loads ads and trackers that make
the full `load` event slow and unreliable on CI runners. Selenide waits explicitly for the elements
each test needs.

> **Note on Edge in CI:** Edge run with `--no-sandbox` flag in the GitHub Actions Linux environment to bypass AppArmor security restrictions and container memory limits.

## Handling infrastructure flakiness

The nightly run executes the suite on Chrome, Edge and Firefox against the shared public demo
site (demoqa.com), so it occasionally hits problems that have nothing to do with the product
under test, for example a freshly started Edge not answering within the page load timeout
(`Timed out receiving message from renderer`).

To keep such failures from masking real defects, the framework has a narrow retry policy:

- `listener.InfraRetryAnalyzer` retries a failed test **once**, and only when the error (or one
  of its causes) matches a known browser-infrastructure signature:
  `Timed out receiving message from renderer`, `Chrome instance exited`, `session not created`.
- Assertion failures, locator errors and any other exception are **never** retried.
- `listener.RetryTransformer` attaches the analyzer to every `@Test`, so tests do not need a
  `retryAnalyzer` attribute. It is registered in `testng.xml` (`<listeners>`), because TestNG
  ignores annotation transformers declared via `@Listeners`.
- Every retried attempt stays visible in the Allure report (the **Retries** tab) and a warning
  is written to the log, so retries are tracked rather than hidden.

To disable retries, remove the `<listener class-name="listener.RetryTransformer"/>` entry
from `testng.xml`.

### Failure diagnostics

On any UI test failure `AllureAttachmentListener` attaches the screenshot, page source, current
URL, browser console log, names of the cookies present in the browser and, on Chromium browsers,
the network log of the demoqa API calls (status codes and timings). In the nightly workflow, a
failed Edge job additionally uploads the `msedgedriver` log and prints runner diagnostics.

## Environment Configuration

Base URLs and other environment-specific settings are externalized into per-environment properties files, so the same test suite can run against different environments without touching the code. 

The same suite can run against different environments by switching -Denv; currently only qa is configured.

Properties are loaded from `src/test/resources/config-{env}.properties`.
If `-Denv` is not provided, `qa` is used by default.

| Environment | Properties file           | Notes                          |
|-------------|----------------------------|---------------------------------|
| `qa`        | `config-qa.properties`     | Default environment (demoqa.com) |

### Running tests against a specific environment

```bash
# Explicit (same as default)
mvn test -Denv=qa

# Combine with group filtering
mvn test -Dgroups=smoke -Denv=qa
```

### Overriding a single property

Any individual property can be overridden on the command line without
switching the whole environment file:

```bash
mvn test -Dapi.base.url=https://staging.demoqa.com
```

### Adding a new environment

1. Copy config-qa.properties and change the values.
2. Run with `-Denv={env}`.

## Logging & Reporting
- Request/response logging via Log4j2, configured in `log4j2.xml`
- Failed requests are logged automatically via `log().ifValidationFails()`
- Full request/response history attached to Allure reports for every test run

After running tests, generate and view the Allure report:

```bash
mvn clean test
mvn allure:serve
```

Or generate a static report:
```bash
allure generate target/allure-results --clean -o target/allure-report
allure open target/allure-report
```

In CI the report additionally contains:
- **Environment widget**: browser, headless mode, environment, OS, Java version;
- **Trend history**, carried over between runs via the `gh-pages` branch;
- **Categories**: known product defects (skipped `KnownIssue` tests), infrastructure problems, product defects, test defects.

## Test Approach

This project follows a hybrid testing approach:

1. **API for test data setup** - Test users are created via API to ensure clean state and faster execution
2. **UI for actual test execution** - Login and UI interactions are performed through the browser to test the actual user flow
3. **API for cleanup** - Test data is cleaned up via API after each test

This approach ensures:
- Faster test execution (API is faster than UI for setup/teardown)
- Isolated test scenarios
- Realistic UI testing for the actual user journey
- Clean test environment after each run

## Dependency security

Dependencies are scanned by IntelliJ (Mend.io) and Dependabot. Direct dependencies are kept
up to date. Remaining warnings come from transitive libraries of Selenium/Selenide, RestAssured
and Allure; the framework is a test tool that runs against a public demo application and does
not process untrusted XML or polymorphic JSON, so the practical risk is low. Dependabot PRs
are verified by the CI suite before merging.

Dependabot opens weekly grouped PRs (Allure modules and Maven plugins are updated together); major Allure upgrades are ignored and done deliberately. Every PR runs the smoke suite on Chrome before merging.

## Findings in the application under test

While automating the demoqa API, the following behaviours were observed.
They are application defects (or deviations from common API conventions),
not framework problems.

| #  | Target / Feature | Observation | Why it matters | How the framework handles it |
|----|----------|-------------|----------------|------------------------------|
| 1  | `POST /Account/v1/Login` | The response body contains the user's password in plain text. | Sensitive data exposure (OWASP API3:2023, Broken Object Property Level Authorization). An API must never return passwords. | `LoginResponse` deliberately does not map `password`; the test `loginResponseDoesNotExposePassword` asserts the desired behaviour via `KnownIssue.expectFailure` (skipped while the defect exists, fails once it is fixed). |
| 2  | `DELETE /Account/v1/User/{id}` for an already deleted user | Responds with HTTP 200 and an error body (code 1207) instead of a 4xx status. | Clients cannot rely on status codes to detect errors. | Cleanup treats only 204 and 401 as expected and fails on anything else. |
| 3  | `POST /Account/v1/User` with an existing username | Responds with 406 Not Acceptable; 409 Conflict would be conventional. | Non-standard status codes complicate client code. | `ApiErrors.USER_EXISTS` documents the actual contract. |
| 4  | `POST /Account/v1/Login` with empty fields | Responds with HTTP 200 OK and an empty body instead of a 4xx validation error status. | Masks validation errors behind a success status code, making standard error handling impossible. | Tests explicitly assert HTTP 200 and a blank response body for these invalid payload scenarios. |
| 5  | `POST /Account/v1/Login` with a missing field | Responds with HTTP 500 and an HTML page containing a stack trace: internal file paths, the ORM and database in use, and the failing query condition. | Unhandled exception on malformed input and information disclosure (CWE-209, OWASP API8:2023). `POST /Account/v1/User` handles the same input correctly (400), so validation is inconsistent. | The test asserts the desired behaviour inside `KnownIssue.expectFailure(...)`: it is reported as skipped while the defect exists and fails once it is fixed. |
| 6  | `GET /Account/v1/User/{id}` with a non-existing id or the id of another user | Responds with HTTP 401 and "User not found!" (code 1207). | 401 means "not authenticated", but the caller is authenticated; 404 (or 403) would be conventional. A client may mistake a missing resource for an expired session and refresh the token or log the user out. | `ApiError.USER_NOT_FOUND` documents the observed contract and the tests pin it. Both cases return an identical response, so no data of other users is exposed and the API does not reveal whether an id exists. |
| 7  | `GET /BookStore/v1/Book` without the `ISBN` parameter | Responds with HTTP 500 and an HTML page containing a stack trace with internal file paths, technology stack (Node.js, Sequelize, MySQL), and the failing query condition. | Unhandled exception on missing input validation and information disclosure (CWE-209, OWASP API8:2023). | `GetBookApiTest.getBookWithoutIsbnParameter` asserts the desired behaviour inside `KnownIssue.expectFailure(...)`: it is reported as skipped while the defect exists and fails once it is fixed. |
| 8  | `POST /BookStore/v1/Books` without the `userId` field | Responds with HTTP 500 and an HTML page containing a stack trace with internal file paths, the ORM and database in use (Sequelize, MySQL) and the failing query condition (`WHERE parameter "user_id" has invalid "undefined" value`). | Unhandled exception on missing input validation and information disclosure (CWE-209, OWASP API8:2023). An empty or unknown `userId` is handled correctly (401, code 1207), so validation is inconsistent. | `AddBookApiTest.addBookWithoutUserId` asserts the desired behaviour inside `KnownIssue.expectFailure(...)`: it is reported as skipped while the defect exists and fails once it is fixed. |
| 9  | `POST /BookStore/v1/Books` without the `collectionOfIsbns` field | Responds with HTTP 500 and an HTML page containing a stack trace (`TypeError: Cannot read properties of undefined (reading 'length')`) and internal file paths. | The code reads `.length` of an absent field without a check (CWE-209, OWASP API8:2023). An empty array is handled correctly (400, code 1207), so a missing field and an empty value are treated differently. | `AddBookApiTest.addBookWithoutCollectionOfIsbns` asserts the desired behaviour inside `KnownIssue.expectFailure(...)`: it is reported as skipped while the defect exists and fails once it is fixed. |
| 10 | Error code `1207` across endpoints | The same code is used for different errors: “User Id not correct!” (401), “Collection of books required.” (400), “User not found!” (401), and the error of a repeated DELETE (200). | Clients cannot rely on the code field to identify an error type; they have to compare messages as well. | `assertApiError` compares status, code and message together, so the tests distinguish these errors. |
| 11 | `DELETE /BookStore/v1/Book` without `isbn` | Responds with HTTP 500 and an HTML page containing a stack trace with internal file paths, Sequelize ORM details, and the failing query condition (`WHERE parameter "isbn" has invalid "undefined" value`). | Unhandled exception on missing input validation and information disclosure (CWE-209, OWASP API8:2023). | `DeleteBookApiTest.deleteBookWithoutIsbn` asserts the desired behaviour inside `KnownIssue.expectFailure(...)`: it is reported as skipped while the defect exists and fails once it is fixed. |
| 12 | `DELETE /BookStore/v1/Book` without `userId` | Responds with HTTP 500 and an HTML page containing a stack trace with internal file paths and Sequelize ORM details (`WHERE parameter "user_id" has invalid "undefined" value`). | Unhandled exception on missing input validation and information disclosure (CWE-209, OWASP API8:2023). | `DeleteBookApiTest.deleteBookWithoutUserId` asserts the desired behaviour inside `KnownIssue.expectFailure(...)`: it is reported as skipped while the defect exists and fails once it is fixed. |
| 13 | Book search/grid table row bindings | Book covers and metadata in the search/grid table are bound strictly to row index positions rather than unique book identifiers. Sorting or filtering can cause image artifacts or mismatched associations. | UI data integrity issue: row-bound rendering instead of stable ID tracking leads to flaky behavior and incorrect visual mapping during dynamic UI state changes. | `BookCoverIntegrityTest` asserts the correct behavior via `KnownIssue.expectFailure(...)`: it is reported as skipped while the defect exists and fails once it is fixed. |
| 14 | **UI Authentication Flow & Firefox on CI** (`POST /Account/v1/Login` latency) | High response latency and intermittent slow redirects during UI authentication in Firefox containerized runners on GitHub Actions. | Default UI timeouts (e.g., 8s) cause flaky test failures specifically for `authorizedUserSeesUsernameAndProfileIcon` when waiting for redirect to `/profile`. | Avoided increasing the global Selenide timeout. Instead, applied explicit targeted wait in `ProfilePage.shouldBeOpened()` using `Config.longOperationTimeout()` to gracefully handle CI environment backend spikes without slowing down overall test suite execution. |

## CI/CD

- `tests.yml`: PR → `smoke` on Chrome; push to `main` → full suite + report on GitHub Pages.
- `nightly.yml`: `regression` on a Chrome/Firefox/Edge matrix, a separate report per browser.
- Least privilege: workflows run with read-only `contents`; only the publish job can write to `gh-pages`.
- Failure diagnostics: Allure attaches a screenshot to the failed step; Surefire reports are uploaded on failure.