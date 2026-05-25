package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * ============================================================
 *  LESSON 3 — Interacting With Elements
 * ============================================================
 *  Topics covered:
 *   element.click()          → click a button/link/checkbox
 *   element.sendKeys("text") → type text into an input
 *   element.clear()          → clear an input field
 *   element.getText()        → get visible text of an element
 *   element.getAttribute()   → get an HTML attribute value
 *   element.isDisplayed()    → is the element visible?
 *   element.isEnabled()      → is the element enabled (not greyed out)?
 *   element.isSelected()     → is a checkbox/radio selected?
 * ============================================================
 */
public class Lesson03_InteractingWithElements extends BaseTest {

    @Test
    public void typeAndClick() {
        driver.get("https://the-internet.herokuapp.com/login");

        WebElement username = driver.findElement(By.id("username"));
        WebElement password = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button.radius"));

        // Type into the fields
        username.sendKeys("tomsmith");
        password.sendKeys("SuperSecretPassword!");

        // Click the login button
        loginButton.click();

        // Verify the login was successful
        WebElement successMessage = driver.findElement(By.cssSelector(".flash.success"));
        System.out.println("Message: " + successMessage.getText());
        Assert.assertTrue(successMessage.getText().contains("You logged into a secure area!"));
    }

    @Test
    public void clearAndRetype() {
        driver.get("https://the-internet.herokuapp.com/login");

        WebElement username = driver.findElement(By.id("username"));

        username.sendKeys("wronguser");
        System.out.println("Typed: " + username.getAttribute("value"));

        // Clear the field and type again
        username.clear();
        username.sendKeys("tomsmith");
        System.out.println("Retyped: " + username.getAttribute("value"));

        Assert.assertEquals(username.getAttribute("value"), "tomsmith");
    }

    @Test
    public void readTextAndAttributes() {
        driver.get("https://the-internet.herokuapp.com/login");

        WebElement loginButton = driver.findElement(By.cssSelector("button.radius"));

        // getText() returns the visible text
        System.out.println("Button text: " + loginButton.getText());

        // getAttribute() returns any HTML attribute
        WebElement usernameField = driver.findElement(By.id("username"));
        System.out.println("Placeholder: " + usernameField.getAttribute("placeholder"));
        System.out.println("Type attr: " + usernameField.getAttribute("type"));

        Assert.assertEquals(usernameField.getAttribute("type"), "text");
    }

    @Test
    public void checkCheckbox() {
        driver.get("https://the-internet.herokuapp.com/checkboxes");

        WebElement checkbox1 = driver.findElement(By.xpath("//input[@type='checkbox'][1]"));
        WebElement checkbox2 = driver.findElement(By.xpath("//input[@type='checkbox'][2]"));

        System.out.println("Checkbox1 selected: " + checkbox1.isSelected());
        System.out.println("Checkbox2 selected: " + checkbox2.isSelected());

        // Click checkbox1 to toggle it
        checkbox1.click();
        System.out.println("Checkbox1 after click: " + checkbox1.isSelected());

        Assert.assertTrue(checkbox1.isSelected());
    }
}

