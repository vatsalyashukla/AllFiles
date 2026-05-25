package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * ============================================================
 *  LESSON 7 — Actions & JavaScript Executor
 * ============================================================
 *  Topics covered:
 *   1. Actions class      → mouse hover, drag & drop, keyboard combos
 *   2. JavascriptExecutor → run JS in the browser, scroll, click via JS
 * ============================================================
 */
public class Lesson07_Actions_JS extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: ACTIONS CLASS
    // ----------------------------------------------------------

    @Test
    public void mouseHover() {
        driver.get("https://the-internet.herokuapp.com/hovers");

        Actions actions = new Actions(driver);
        WebElement firstAvatar = driver.findElement(By.cssSelector(".figure:nth-child(3) img"));

        // Move the mouse over the element (hover)
        actions.moveToElement(firstAvatar).perform();

        // The hidden caption should now be visible
        WebElement caption = driver.findElement(By.cssSelector(".figure:nth-child(3) .figcaption"));
        System.out.println("Caption visible: " + caption.isDisplayed());
        Assert.assertTrue(caption.isDisplayed());
    }

    @Test
    public void dragAndDrop() {
        driver.get("https://the-internet.herokuapp.com/drag_and_drop");

        WebElement source = driver.findElement(By.id("column-a"));
        WebElement target = driver.findElement(By.id("column-b"));

        System.out.println("Before drag - Column A header: " + source.findElement(By.tagName("header")).getText());

        Actions actions = new Actions(driver);
        actions.dragAndDrop(source, target).perform();

        System.out.println("After drag - Column A header: " + source.findElement(By.tagName("header")).getText());
    }

    @Test
    public void keyboardShortcuts() {
        driver.get("https://the-internet.herokuapp.com/key_presses");

        WebElement input = driver.findElement(By.id("target"));

        // Send a keyboard key
        input.sendKeys(Keys.ENTER);
        String result = driver.findElement(By.id("result")).getText();
        System.out.println("Key pressed: " + result);
        Assert.assertTrue(result.contains("RETURN"));
    }

    // ----------------------------------------------------------
    //  PART 2: JAVASCRIPT EXECUTOR
    // ----------------------------------------------------------

    @Test
    public void scrollWithJavaScript() {
        driver.get("https://the-internet.herokuapp.com/large");

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Scroll down by 500 pixels
        js.executeScript("window.scrollBy(0, 500);");
        System.out.println("Scrolled down 500px");

        // Scroll to the bottom of the page
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
        System.out.println("Scrolled to bottom");

        // Scroll back to top
        js.executeScript("window.scrollTo(0, 0);");
        System.out.println("Scrolled back to top");
    }

    @Test
    public void clickWithJavaScript() {
        driver.get("https://the-internet.herokuapp.com/login");

        JavascriptExecutor js = (JavascriptExecutor) driver;

        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");

        // Click the login button using JavaScript (useful when normal click fails)
        WebElement loginButton = driver.findElement(By.cssSelector("button.radius"));
        js.executeScript("arguments[0].click();", loginButton);

        WebElement flash = driver.findElement(By.cssSelector(".flash.success"));
        Assert.assertTrue(flash.getText().contains("You logged into a secure area!"));
    }

    @Test
    public void getPageTitleWithJS() {
        driver.get("https://www.google.com");

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Execute JavaScript and capture return value
        String title = (String) js.executeScript("return document.title;");
        System.out.println("Title via JS: " + title);
        Assert.assertTrue(title.contains("Google"));
    }
}

