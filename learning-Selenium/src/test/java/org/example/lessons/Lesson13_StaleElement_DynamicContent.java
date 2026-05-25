package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * ============================================================
 *  LESSON 13 — Stale Elements & Dynamic Content
 * ============================================================
 *  WHAT IS A STALE ELEMENT?
 *   A WebElement object is a reference to a DOM node.
 *   If the DOM is refreshed/rebuilt after you found the element,
 *   your old reference is STALE (points to a node that no longer exists).
 *
 *   ERROR: StaleElementReferenceException
 *
 *  WHEN DOES IT HAPPEN?
 *   - After driver.navigate().refresh()
 *   - After an AJAX call rebuilds part of the page
 *   - After clicking a button that re-renders the list
 *
 *  HOW TO FIX IT?
 *   - Re-find the element each time you need it
 *   - Use ExpectedConditions.refreshed()
 *   - Use a retry loop
 * ============================================================
 */
public class Lesson13_StaleElement_DynamicContent extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: Reproducing a StaleElementReferenceException
    // ----------------------------------------------------------

    @Test
    public void demonstrateStaleElement() {
        driver.get("https://the-internet.herokuapp.com/dynamic_controls");

        // Find the checkbox BEFORE the DOM changes
        WebElement checkbox = driver.findElement(By.cssSelector("#checkbox input"));
        System.out.println("Found checkbox: " + checkbox.isDisplayed());

        // Click Remove — this rebuilds the DOM section
        driver.findElement(By.xpath("//button[text()='Remove']")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.invisibilityOf(checkbox));

        // Now try to use the OLD reference → StaleElementReferenceException!
        try {
            checkbox.isDisplayed(); // STALE!
            System.out.println("No exception — unexpected.");
        } catch (StaleElementReferenceException e) {
            System.out.println("Caught StaleElementReferenceException — as expected!");
            System.out.println("Reason: The checkbox was removed from DOM after we found it.");
        }
    }

    // ----------------------------------------------------------
    //  PART 2: Fix #1 — Re-find the element every time
    // ----------------------------------------------------------

    @Test
    public void fixStaleByRefinding() {
        driver.get("https://the-internet.herokuapp.com/dynamic_controls");

        // DON'T store the element before the DOM changes.
        // Find it fresh EACH time you need it.

        driver.findElement(By.xpath("//button[text()='Remove']")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("message")));

        // Click Add — DOM will change again
        driver.findElement(By.xpath("//button[text()='Add']")).click();

        // Re-find the checkbox fresh after re-add
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#checkbox input")));
        WebElement freshCheckbox = driver.findElement(By.cssSelector("#checkbox input")); // fresh!
        System.out.println("Checkbox back: " + freshCheckbox.isDisplayed());
        Assert.assertTrue(freshCheckbox.isDisplayed());
    }

    // ----------------------------------------------------------
    //  PART 3: Fix #2 — ExpectedConditions.refreshed()
    // ----------------------------------------------------------

    @Test
    public void fixStaleWithRefreshedCondition() {
        driver.get("https://the-internet.herokuapp.com/dynamic_content");

        // This page randomises content on each reload
        WebElement firstRow = driver.findElement(By.cssSelector(".row .large-10"));
        String textBefore = firstRow.getText();
        System.out.println("Text before refresh: " + textBefore.substring(0, 40));

        driver.navigate().refresh();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // refreshed() handles the StaleElementException automatically by re-finding
        WebElement refreshedRow = wait.until(
            ExpectedConditions.refreshed(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".row .large-10"))
            )
        );

        String textAfter = refreshedRow.getText();
        System.out.println("Text after refresh:  " + textAfter.substring(0, 40));
        // Content changes on refresh on this page
    }

    // ----------------------------------------------------------
    //  PART 4: Fix #3 — Retry loop (most robust)
    // ----------------------------------------------------------

    @Test
    public void fixStaleWithRetryLoop() {
        driver.get("https://the-internet.herokuapp.com/dynamic_table");

        int maxRetries = 3;
        String cpuText = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                // Re-find every iteration — safe against stale
                List<WebElement> rows = driver.findElements(By.cssSelector(".rt-tr-group .rt-tr"));
                for (WebElement row : rows) {
                    String text = row.getText();
                    if (text.contains("Chrome")) {
                        cpuText = text;
                        break;
                    }
                }
                break; // success — exit retry loop
            } catch (StaleElementReferenceException e) {
                System.out.println("Stale element on attempt " + attempt + ", retrying...");
            }
        }

        System.out.println("Chrome row: " + cpuText);
        Assert.assertNotNull(cpuText, "Should have found Chrome row");
    }

    // ----------------------------------------------------------
    //  PART 5: Dynamic Content (new elements added after page load)
    // ----------------------------------------------------------

    @Test
    public void handleDynamicallyAddedElement() {
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");

        // The finish div EXISTS in DOM but is hidden. It's shown after clicking Start.
        System.out.println("Before click — finish visible: " +
            !driver.findElements(By.id("finish")).isEmpty()
        );

        driver.findElement(By.cssSelector("#start button")).click();

        // Wait for the hidden element to become visible
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement finish = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );

        System.out.println("After wait — text: " + finish.getText());
        Assert.assertTrue(finish.isDisplayed());
    }
}

