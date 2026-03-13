# Insider QA Test Automation

Selenium WebDriver-based UI test automation project for the Insider website (insiderone.com).  
Written in **Java 11** with **TestNG** and follows the **Page Object Model (POM)** design pattern.

---

## Prerequisites

- Java 11+
- Maven 3.6+
- Chrome or Firefox browser installed

## Project Structure

```
src/main/java/com/insider/
├── base/
│   └── BasePage.java               # Abstract base page with common utilities
├── pages/
│   ├── HomePage.java                # Insider home page
│   ├── CareersPage.java            # Careers page & QA team navigation
│   └── JobsListPage.java           # Job listings page with filters & validations
└── utils/
    └── Driver.java                  # WebDriver singleton factory (ThreadLocal)

src/test/java/com/insider/tests/
├── BaseTest.java                    # Test setup/teardown with screenshot on failure
└── InsiderJobsTest.java             # End-to-end test case
```

## Running Tests

### Chrome (default)
```bash
mvn test
```

### Firefox
```bash
mvn test -Dbrowser=firefox
```

### Run both browsers via testng.xml
```bash
mvn test -Dsurefire.suiteXmlFiles=testng.xml
```

> The `testng.xml` suite defines both Chrome and Firefox test entries. You can also override the browser from the command line with `-Dbrowser=chrome` or `-Dbrowser=firefox` for a single-browser run.

## Test Scenario

| Step | Action |
|------|--------|
| 1 | Open Insider home page, verify it is loaded and all main blocks are visible |
| 2 | Go to `https://insiderone.com/careers/quality-assurance/`, click "See all QA jobs", filter jobs by Location - Istanbul, Turkey and department - Quality Assurance, check presence of jobs list |
| 3 | Check that all jobs’ Position contains “Quality Assurance” or "QA", Department contains “Quality Assurance”, Location contains “Istanbul, Turkey” |
| 4 | Click “View Role” button and check that this action redirects to Lever Application form page |

All steps are implemented in a single end-to-end test method: `testInsiderQAJobsEndToEnd`.

## Key Features

- **Page Object Model (POM)** — each page is encapsulated in its own class
- **Cross-browser support** — Chrome and Firefox, configurable via `-Dbrowser`
- **Automatic screenshot** — captured on test failure and saved to `screenshots/`
- **Explicit waits** — `WebDriverWait` used throughout instead of `Thread.sleep`
- **Locale-safe** — `Locale.ENGLISH` used for string comparisons to avoid Turkish locale issues
- **TestNG** framework
