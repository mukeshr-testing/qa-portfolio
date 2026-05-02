import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.time.Duration;

/**
 * Selenium WebDriver Test Suite
 * Author  : Mukesh R — QA Analyst
 * Site    : https://the-internet.herokuapp.com
 * Tool    : Selenium WebDriver + TestNG
 *
 * Tests Covered:
 *   TC_SEL_001 — Valid login
 *   TC_SEL_002 — Invalid login (negative)
 *   TC_SEL_003 — Checkbox interaction
 *   TC_SEL_004 — Dropdown selection
 *   TC_SEL_005 — Dynamic element presence
 */
public class LoginAndUITests {

    WebDriver driver;
    WebDriverWait wait;
    final String BASE_URL = "https://the-internet.herokuapp.com";

    // ── Setup & Teardown ──────────────────────────────────────────────────────

    @BeforeMethod
    public void setUp() {
        // Set path to your chromedriver before running
        // System.setProperty("webdriver.chrome.driver", "/path/to/chromedriver");
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ── TC_SEL_001 — Valid Login ──────────────────────────────────────────────

    @Test(priority = 1, description = "TC_SEL_001: Verify successful login with valid credentials")
    public void testValidLogin() {
        driver.get(BASE_URL + "/login");

        WebElement username = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("username"))
        );
        WebElement password = driver.findElement(By.id("password"));
        WebElement loginBtn = driver.findElement(By.cssSelector("button[type='submit']"));

        username.sendKeys("tomsmith");
        password.sendKeys("SuperSecretPassword!");
        loginBtn.click();

        WebElement successMsg = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".flash.success"))
        );

        Assert.assertTrue(
            successMsg.getText().contains("You logged into a secure area!"),
            "Login success message not displayed"
        );
        System.out.println("TC_SEL_001 PASSED — Valid login successful");
    }

    // ── TC_SEL_002 — Invalid Login (Negative) ────────────────────────────────

    @Test(priority = 2, description = "TC_SEL_002: Verify error message for invalid credentials")
    public void testInvalidLogin() {
        driver.get(BASE_URL + "/login");

        WebElement username = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("username"))
        );
        WebElement password = driver.findElement(By.id("password"));
        WebElement loginBtn = driver.findElement(By.cssSelector("button[type='submit']"));

        username.sendKeys("wronguser");
        password.sendKeys("wrongpassword");
        loginBtn.click();

        WebElement errorMsg = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".flash.error"))
        );

        Assert.assertTrue(
            errorMsg.getText().contains("Your username is invalid!"),
            "Error message not displayed for invalid credentials"
        );
        System.out.println("TC_SEL_002 PASSED — Invalid login error shown correctly");
    }

    // ── TC_SEL_003 — Checkbox Interaction ────────────────────────────────────

    @Test(priority = 3, description = "TC_SEL_003: Verify checkbox can be checked and unchecked")
    public void testCheckboxInteraction() {
        driver.get(BASE_URL + "/checkboxes");

        WebElement checkbox1 = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[type='checkbox']:nth-child(1)")
            )
        );
        WebElement checkbox2 = driver.findElement(
            By.cssSelector("input[type='checkbox']:nth-child(3)")
        );

        // Checkbox 1 — check it
        if (!checkbox1.isSelected()) {
            checkbox1.click();
        }
        Assert.assertTrue(checkbox1.isSelected(), "Checkbox 1 should be checked");

        // Checkbox 2 — uncheck it
        if (checkbox2.isSelected()) {
            checkbox2.click();
        }
        Assert.assertFalse(checkbox2.isSelected(), "Checkbox 2 should be unchecked");

        System.out.println("TC_SEL_003 PASSED — Checkbox interactions verified");
    }

    // ── TC_SEL_004 — Dropdown Selection ──────────────────────────────────────

    @Test(priority = 4, description = "TC_SEL_004: Verify dropdown option selection")
    public void testDropdownSelection() {
        driver.get(BASE_URL + "/dropdown");

        WebElement dropdown = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("dropdown"))
        );

        org.openqa.selenium.support.ui.Select select =
            new org.openqa.selenium.support.ui.Select(dropdown);

        select.selectByVisibleText("Option 1");
        Assert.assertEquals(
            select.getFirstSelectedOption().getText(),
            "Option 1",
            "Option 1 was not selected"
        );

        select.selectByVisibleText("Option 2");
        Assert.assertEquals(
            select.getFirstSelectedOption().getText(),
            "Option 2",
            "Option 2 was not selected"
        );

        System.out.println("TC_SEL_004 PASSED — Dropdown selection verified");
    }

    // ── TC_SEL_005 — Dynamic Content Presence ────────────────────────────────

    @Test(priority = 5, description = "TC_SEL_005: Verify dynamic element is present on page")
    public void testDynamicElementPresence() {
        driver.get(BASE_URL + "/dynamic_loading/1");

        WebElement startBtn = wait.until(
            ExpectedConditions.elementToBeClickable(By.cssSelector("#start button"))
        );
        startBtn.click();

        WebElement finishText = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );

        Assert.assertTrue(
            finishText.isDisplayed(),
            "Dynamic finish element is not visible after loading"
        );
        Assert.assertTrue(
            finishText.getText().contains("Hello World!"),
            "Expected 'Hello World!' text not found"
        );

        System.out.println("TC_SEL_005 PASSED — Dynamic element loaded and verified");
    }
}
