# Riddhesh Portfolio — Selenium & TestNG Automation

Automated end-to-end UI test suite built with **Java 17**, **Selenium WebDriver (4.35.0)**, **TestNG (7.12.0)**, and **Maven**.

## Project Structure

```text
OJT_SPRINT_3/
├── pom.xml                                              # Maven build & dependency configuration
├── README.md
├── Riddhesh_Portfolio_Selenium_TestNG_Documentation.pdf # Sprint documentation
└── src/
    ├── main/
    │   └── resources/
    │       └── custom-login.html                        # Local custom login page under test
    └── test/
        ├── java/
        │   └── riddhesh/
        │       └── RiddheshPortfolioTest.java           # Selenium + TestNG test suite
        └── resources/
            └── testng.xml                               # TestNG suite configuration
```

## Test Cases

All tests are in `src/test/java/riddhesh/RiddheshPortfolioTest.java` and run sequentially in a single Chrome session:

1. **`testCustomLoginTextCheckboxKeysAndButton` (`priority = 1`)**
   - Opens `custom-login.html` and verifies the page title.
   - Types `"wrong"` in the username field, selects all (`Ctrl+A` / `Cmd+A`), overwrites with `riddhesh@riddheshkeni.in`, and tabs to the password field.
   - Enters the password, selects the `#rememberMe` checkbox, submits the form, and verifies the `"Login successful"` status message.
2. **`testWindowsSwitchToRiddheshPortfolio` (`priority = 2`)**
   - Clicks `#portalLink` to open `https://riddheshkeniportfolio.netlify.app/` in a new tab.
   - Switches to the new window, verifies the URL and page title, closes the login tab, and switches back to the portfolio tab.
3. **`testNavigationButtonsAndModalOnPortfolio` (`priority = 3`)**
   - Navigates to `#contact` and exercises `back()`, `forward()`, `back()`, and `refresh()`.
   - Opens the `"WANNA HIRE ME!!!?"` modal (`button.nav-cta`), verifies modal content is visible, and closes it (`button.modal-close`).

## Prerequisites

- **Java 17+**
- **Apache Maven 3.9+**
- **Google Chrome** and internet access (for `https://riddheshkeniportfolio.netlify.app/`)

## How to Run

Run the full suite from the `OJT_SPRINT_3` directory:

```bash
mvn test
```

### Optional Flags

- **Adjust step delay** (default is `2000` ms so actions are easy to watch and explain in Chrome):
  ```bash
  mvn test -DslowMs=0      # Run at full speed
  mvn test -DslowMs=2000   # Run slower (2s pause between actions)
  ```
- **Run in headless mode** (no visible browser window):
  ```bash
  mvn test -Dheadless=true
  ```

## Test Reports

- **Console:** `testng.xml` is configured with `verbose="2"`, so TestNG prints per-test pass/fail status in the console.
- **HTML & XML Reports:** Generated in `target/surefire-reports/`:
  - `target/surefire-reports/emailable-report.html` — Compact pass/fail summary table.
  - `target/surefire-reports/index.html` — Full interactive TestNG HTML report.
  - `target/surefire-reports/TestSuite.txt` — Plain-text summary.
