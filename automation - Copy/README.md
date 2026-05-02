# Automation — Selenium WebDriver (Java + TestNG)

## Overview
Selenium WebDriver automation scripts testing the-internet.herokuapp.com — a standard QA practice site.

## Setup Instructions
1. Install Java JDK 11+
2. Install Maven
3. Download ChromeDriver matching your Chrome version from https://chromedriver.chromium.org
4. Update the chromedriver path in `setUp()` method
5. Run: `mvn test`

## Test Cases

| ID | Test | Description |
|---|---|---|
| TC_SEL_001 | Valid Login | Verifies successful login with correct credentials |
| TC_SEL_002 | Invalid Login | Verifies error message shown for wrong credentials |
| TC_SEL_003 | Checkbox | Verifies checkbox check/uncheck interaction |
| TC_SEL_004 | Dropdown | Verifies dropdown option selection |
| TC_SEL_005 | Dynamic Element | Verifies dynamically loaded element appears after trigger |

## Concepts Demonstrated
- WebDriver setup and teardown with TestNG `@BeforeMethod` / `@AfterMethod`
- Explicit waits using `WebDriverWait` and `ExpectedConditions`
- Locators: ID, CSS Selector, nth-child
- Assertions with TestNG `Assert`
- Dropdown handling with `Select` class
- Positive and negative test scenarios
