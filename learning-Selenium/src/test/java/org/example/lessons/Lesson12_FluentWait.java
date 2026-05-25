package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.function.Function;

/**
 * ============================================================
 *  LESSON 12 — FluentWait & Advanced Wait Strategies
 * ============================================================
 *  RECAP:
 *   - Implicit Wait  → blanket wait on ALL findElement calls
 *   - Explicit Wait  → wait for a condition on a SPECIFIC element
 *
 *  NEW:
 *   - FluentWait     → explicit wait with custom POLLING INTERVAL
 *                      and the ability to IGNORE certain exceptions
 *
 *  WHEN TO USE FluentWait?
 *   When the element appears intermittently (e.g., loading spinners,
 *   animations, AJAX responses that don't follow a fixed pattern).
 *
 *  FluentWait vs WebDriverWait:
 *   WebDriverWait polls every 500ms by default.
 *   FluentWait lets you set exactly how often to check (e.g., every 200ms).
 * ============================================================
 */
public class Lesson12_FluentWait extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: FluentWait — Basic Usage
    // ----------------------------------------------------------

    @Test
    public void fluentWaitForElement() {
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");

        driver.findElement(By.cssSelector("#start button")).click();

        // Build a FluentWait:
        FluentWait<org.openqa.selenium.WebDriver> wait = new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(15))      // max wait time
            .pollingEvery(Duration.ofMillis(300))     // check every 300ms (vs 500ms default)
            .ignoring(NoSuchElementException.class);  // don't fail if element not found yet

        // Define WHAT to wait for using a Function<WebDriver, WebElement>
        WebElement result = wait.until(new Function<>() {
            @Override
            public WebElement apply(org.openqa.selenium.WebDriver driver) {
                WebElement el = driver.findElement(By.id("finish"));
                // return null = "not ready yet, keep polling"
                // return non-null = "condition met, stop waiting"
                return el.isDisplayed() ? el : null;
            }
        });

        System.out.println("FluentWait found: " + result.getText());
        Assert.assertEquals(result.getText(), "Hello World!");
    }

    @Test
    public void fluentWaitWithLambda() {
        // Same as above but using a lambda (cleaner syntax)
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");

        driver.findElement(By.cssSelector("#start button")).click();

        FluentWait<org.openqa.selenium.WebDriver> wait = new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(15))
            .pollingEvery(Duration.ofMillis(500))
            .ignoring(NoSuchElementException.class);

        // Lambda version: driver -> { ... }
        WebElement result = wait.until(d -> {
            WebElement el = d.findElement(By.id("finish"));
            return el.isDisplayed() ? el : null;
        });

        Assert.assertTrue(result.getText().contains("Hello World!"));
    }

    // ----------------------------------------------------------
    //  PART 2: Combining Waits Properly
    // ----------------------------------------------------------

    /**
     * BEST PRACTICE: Never mix implicit + explicit waits.
     * If you set both, behavior becomes unpredictable.
     *
     * In BaseTest we set implicit wait = 10s.
     * For tests that need explicit wait, override with 0 first.
     */
    @Test
    public void waitForElementToDisappear() {
        driver.get("https://the-internet.herokuapp.com/dynamic_controls");

        // Click Remove button — this removes the checkbox after a delay
        driver.findElement(By.xpath("//button[text()='Remove']")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait for the checkbox to become INVISIBLE (disappear from DOM)
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("checkbox")));
        System.out.println("Checkbox is gone!");

        // Now wait for Add button to become clickable
        WebElement addButton = wait.until(
            ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Add']"))
        );
        System.out.println("Add button is now clickable: " + addButton.isEnabled());
        Assert.assertTrue(addButton.isEnabled());
    }

    @Test
    public void waitForUrlToChange() {
        driver.get("https://the-internet.herokuapp.com/login");

        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button.radius")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait until the URL contains "/secure"
        wait.until(ExpectedConditions.urlContains("/secure"));
        System.out.println("URL changed to: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("/secure"));
    }

    @Test
    public void waitForTitleToChange() {
        driver.get("https://the-internet.herokuapp.com");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.findElement(By.linkText("Dynamic Loading")).click();

        // Wait until the page title no longer equals the old title
        wait.until(ExpectedConditions.not(
            ExpectedConditions.titleIs("The Internet")
        ));

        System.out.println("New title: " + driver.getTitle());
    }
}

