package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * ============================================================
 *  LESSON 6 — Handling Alerts, Frames & Windows
 * ============================================================
 *  Topics covered:
 *   1. Alerts      → JavaScript alert/confirm/prompt popups
 *   2. iFrames     → switch into embedded frames
 *   3. Windows     → handle multiple browser tabs/windows
 * ============================================================
 */
public class Lesson06_Alerts_Frames_Windows extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: ALERTS
    // ----------------------------------------------------------

    @Test
    public void handleSimpleAlert() {
        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        // Click the button that triggers a simple alert
        driver.findElement(By.xpath("//button[text()='Click for JS Alert']")).click();

        // Switch to the alert
        Alert alert = driver.switchTo().alert();
        System.out.println("Alert text: " + alert.getText());

        // Accept (click OK)
        alert.accept();

        String result = driver.findElement(By.id("result")).getText();
        System.out.println("Result: " + result);
        Assert.assertEquals(result, "You successfully clicked an alert");
    }

    @Test
    public void handleConfirmAlert() {
        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        driver.findElement(By.xpath("//button[text()='Click for JS Confirm']")).click();

        Alert alert = driver.switchTo().alert();
        System.out.println("Alert text: " + alert.getText());

        // Dismiss = click Cancel
        alert.dismiss();

        String result = driver.findElement(By.id("result")).getText();
        System.out.println("Result: " + result);
        Assert.assertEquals(result, "You clicked: Cancel");
    }

    @Test
    public void handlePromptAlert() {
        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        driver.findElement(By.xpath("//button[text()='Click for JS Prompt']")).click();

        Alert alert = driver.switchTo().alert();
        System.out.println("Alert text: " + alert.getText());

        // Type text into the prompt, then accept
        alert.sendKeys("Hello Selenium!");
        alert.accept();

        String result = driver.findElement(By.id("result")).getText();
        System.out.println("Result: " + result);
        Assert.assertEquals(result, "You entered: Hello Selenium!");
    }

    // ----------------------------------------------------------
    //  PART 2: iFRAMES
    // ----------------------------------------------------------

    @Test
    public void switchIntoIframe() {
        driver.get("https://the-internet.herokuapp.com/iframe");

        // Switch into the iframe by its id
        driver.switchTo().frame("mce_0_ifr");

        // Now we can interact with elements inside the iframe
        String bodyText = driver.findElement(By.id("tinymce")).getText();
        System.out.println("iFrame content: " + bodyText);

        // Clear and type new content
        driver.findElement(By.id("tinymce")).clear();
        driver.findElement(By.id("tinymce")).sendKeys("Selenium iFrame test!");

        // Switch BACK to the main page
        driver.switchTo().defaultContent();

        // Now we are on the main page again
        System.out.println("Back on main page, title: " + driver.getTitle());
    }

    // ----------------------------------------------------------
    //  PART 3: MULTIPLE WINDOWS / TABS
    // ----------------------------------------------------------

    @Test
    public void handleMultipleWindows() {
        driver.get("https://the-internet.herokuapp.com/windows");

        // Store the handle of the original window
        String originalWindow = driver.getWindowHandle();
        System.out.println("Original window: " + originalWindow);

        // Click the link that opens a new window
        driver.findElement(By.linkText("Click Here")).click();

        // Wait for a new window to open and switch to it
        for (String windowHandle : driver.getWindowHandles()) {
            if (!windowHandle.equals(originalWindow)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }

        System.out.println("New window title: " + driver.getTitle());
        Assert.assertEquals(driver.getTitle(), "New Window");

        // Close the new window and switch back
        driver.close();
        driver.switchTo().window(originalWindow);
        System.out.println("Back to original: " + driver.getTitle());
    }
}

