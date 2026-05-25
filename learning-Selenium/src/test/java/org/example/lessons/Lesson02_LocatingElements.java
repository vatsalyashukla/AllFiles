package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * ============================================================
 *  LESSON 2 — Locating Elements (Locator Strategies)
 * ============================================================
 *  Topics covered:
 *   Selenium finds HTML elements using "locators":
 *
 *   By.id("...")          → fastest, most reliable
 *   By.name("...")        → uses the HTML name attribute
 *   By.className("...")   → uses a CSS class name
 *   By.tagName("...")     → finds all elements by tag (e.g., "a", "input")
 *   By.linkText("...")    → exact text of a link
 *   By.partialLinkText("...") → partial text of a link
 *   By.cssSelector("...") → CSS selector (very powerful)
 *   By.xpath("...")       → XPath expression (most flexible)
 *
 *  We use https://the-internet.herokuapp.com — a free test site.
 * ============================================================
 */
public class Lesson02_LocatingElements extends BaseTest {

    @Test
    public void findByIdAndName() {
        driver.get("https://the-internet.herokuapp.com/login");

        // Find the username field by its "id" attribute
        WebElement usernameField = driver.findElement(By.id("username"));
        System.out.println("Found by ID — Tag: " + usernameField.getTagName());

        // Find the password field by its "name" attribute
        WebElement passwordField = driver.findElement(By.name("password"));
        System.out.println("Found by Name — Tag: " + passwordField.getTagName());

        Assert.assertTrue(usernameField.isDisplayed(), "Username field should be visible");
    }

    @Test
    public void findByCssSelector() {
        driver.get("https://the-internet.herokuapp.com/login");

        // CSS selector: input with id="username"
        WebElement usernameField = driver.findElement(By.cssSelector("input#username"));

        // CSS selector: button that contains class "radius"
        WebElement loginButton = driver.findElement(By.cssSelector("button.radius"));

        System.out.println("Login button text: " + loginButton.getText());
        Assert.assertNotNull(loginButton);
    }

    @Test
    public void findByXPath() {
        driver.get("https://the-internet.herokuapp.com/login");

        // XPath: find input element where id = "username"
        WebElement usernameField = driver.findElement(By.xpath("//input[@id='username']"));

        // XPath: find button that contains the text "Login"
        WebElement loginButton = driver.findElement(By.xpath("//button[contains(text(),'Login')]"));

        System.out.println("Found button: " + loginButton.getText());
        Assert.assertTrue(usernameField.isEnabled());
    }

    @Test
    public void findByLinkText() {
        driver.get("https://the-internet.herokuapp.com");

        // Find a link with exact text
        WebElement link = driver.findElement(By.linkText("Form Authentication"));
        System.out.println("Link href: " + link.getAttribute("href"));
        Assert.assertTrue(link.isDisplayed());
    }
}

