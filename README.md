# Selenium Hybrid Automation Framework

[![API tests](https://github.com/i-mahendra27/selenium-hybrid-automation-framework-dec2025/actions/workflows/api-tests.yml/badge.svg)](https://github.com/i-mahendra27/selenium-hybrid-automation-framework-dec2025/actions/workflows/api-tests.yml)

Test automation framework in Java for a web shop ([OpenCart](https://www.opencart.com/), UI) and a REST API ([Fake Store API](https://fakestoreapi.com/)), with one Allure report for both.

**[Open the latest API test report](https://i-mahendra27.github.io/selenium-hybrid-automation-framework-dec2025/)** (published by GitHub Actions, nothing to install)

![Allure overview of the API tests](docs/images/allure-overview.png)

Every API test shows its scenario, the request and response, and each check with the expected and actual value. Passwords and tokens are masked.

![Allure details of an API test](docs/images/allure-api-test.png)

## Coverage

| Layer | Application | Automated | Documented test cases |
|---|---|---|---|
| UI | OpenCart | 179 | 506 |
| API | Fake Store API | 58 | 58 |

- **UI, by module:** Register 24, Login 23, Search 20, Checkout 18, Shopping Cart 26, Wish List 17, Logout 11, Home Page 10, Order History 10, My Account 9, Add to Cart 8, Currencies 3.
- **API, by resource:** Products 22, Carts 17, Users 12, Login 7. Data-driven cases bring this to 78 test runs. They cover positive and negative scenarios and JSON schema validation.

The test cases are in [`docs/scenarios`](docs/scenarios), with the steps, expected results and the deviations found in the applications.

## Tech stack

Java 25, Maven, Selenium 4, TestNG, REST Assured, Allure, Apache POI, DataFaker, MySQL (JDBC), Log4j2, GitHub Actions.

## Architecture

```mermaid
flowchart TD
    T["Tests<br/>(TestNG)"] --> P["Page Objects<br/>(OpenCart)"]
    T --> C["API clients<br/>(Fake Store)"]
    P --> W["WebUI keywords"]
    W --> D["DriverManager<br/>local browser or Selenium Grid"]
    C --> R["REST Assured"]
    T --> L["Listeners<br/>retry, screenshots, grouping"]
    L --> A["Allure report"]
    R --> A
```

```text
src/main/java/com/mahendra/
  driver/      browser creation, one driver per thread
  keywords/    WebUI: Selenium actions, waits and checks
  helpers/     properties, Excel, database, screenshots, video
  reports/     Allure steps, API report, masking
src/test/java/com/
  listeners/                    retry, reporting, test groups
  mahendra/common/              base classes for the UI and API tests
  mahendra/projects/opencart/   page objects and UI tests
  mahendra/projects/fakestore/  API clients, models and API tests
src/test/resources/
  config/      settings and test data
  objects/     locators
  schemas/     JSON schemas of the API responses
```

## Running the tests

You need JDK 25 and Maven. First create the local password file, which Git ignores:

```bash
cp src/test/resources/config/secrets.properties.example src/test/resources/config/secrets.properties
```

### API tests

These need only an internet connection:

```bash
mvn test "-Dgroups=API"
```

### UI tests

These need Chrome and a local OpenCart with its MySQL database:

1. Install OpenCart with the [setup guide](docs/howto/opencart_setup.pdf).
2. Register the customer named in `data.properties` (`OPENCART_TEST_EMAIL`).
3. Fill in the passwords in `secrets.properties`, and check the URL in `config.properties` and the database settings in `data.properties`.

```bash
mvn test "-DexcludedGroups=API"
mvn test "-Dtest=LoginTest"
```

`HEADLESS`, `TARGET` (local or remote) and `RETRY_TEST_FAIL` are set in `config.properties`.

### Report

```bash
mvn allure:serve
```

## Continuous integration

[`api-tests.yml`](.github/workflows/api-tests.yml) runs the API tests on every push to `main` and publishes the Allure report to GitHub Pages, for failed runs too. The UI tests run locally, because they need an OpenCart installation.

## Author

Injas Mahendra Berutu, [@i-mahendra27](https://github.com/i-mahendra27)
