package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * ============================================================
 *  LESSON 4 — Waits (Implicit vs Explicit)
 * ============================================================
 *  WHY WAITS?
 *   Web pages load asynchronously. If you try to click
 *   an element before it's ready, you get NoSuchElementException
 *   or ElementNotInteractableException.
 *
 *  TWO TYPES:
 *
 *  1. IMPLICIT WAIT (set in BaseTest)
 *     - Tells WebDriver: "wait up to N seconds when finding elements"
 *     - Set once, applies to all findElement() calls
 *     - driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10))
 *
 *  2. EXPLICIT WAIT (WebDriverWait)
 *     - More precise: wait for a SPECIFIC CONDITION on a SPECIFIC element
 *     - Uses ExpectedConditions
 *     - Preferred approach for dynamic content
 * ============================================================
 */
public class Lesson04_Waits extends BaseTest {

    @Test
    public void explicitWait_waitForElementVisible() {
        // This page has a button that reveals a message after a delay
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");

        // Click Start
        driver.findElement(By.cssSelector("#start button")).click();

        // Create an explicit wait — maximum 10 seconds
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait until the #finish element is VISIBLE
        WebElement finishElement = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );

        System.out.println("Text appeared: " + finishElement.getText());
        Assert.assertTrue(finishElement.getText().contains("Hello World!"));
    }

    @Test
    public void explicitWait_waitForElementClickable() {
        driver.get("https://the-internet.herokuapp.com/dynamic_controls");

        // Click "Remove" to remove the checkbox
        driver.findElement(By.xpath("//button[text()='Remove']")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait until the message "It's gone!" appears
        WebElement message = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("message"))
        );

        System.out.println("Message: " + message.getText());
        Assert.assertEquals(message.getText(), "It's gone!");
    }


    @Test
    public void explicitWait_waitForTextInElement() {
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");

        driver.findElement(By.cssSelector("#start button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait until the text "Hello World!" appears in the finish div
        wait.until(
            ExpectedConditions.textToBePresentInElementLocated(By.id("finish"), "Hello World!")
        );

        String text = driver.findElement(By.id("finish")).getText();
        System.out.println("Loaded text: " + text);
        Assert.assertEquals(text, "Hello World!");
    }
}

