package org.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * PAGE OBJECT: Secure Area Page
 * URL: https://the-internet.herokuapp.com/secure
 *
 * This is the page you land on after successful login.
 */
public class SecureAreaPage {

    private final WebDriver driver;

    // ---- LOCATORS ----
    private final By successMessage = By.cssSelector(".flash.success");
    private final By logoutButton   = By.cssSelector("a.button");

    // ---- CONSTRUCTOR ----
    public SecureAreaPage(WebDriver driver) {
        this.driver = driver;
    }

    // ---- ACTIONS ----

    /** Click the Logout button */
    public void logout() {
        driver.findElement(logoutButton).click();
    }

    // ---- QUERIES ----

    /** Returns true if the green success flash is visible */
    public boolean isSuccessMessageDisplayed() {
        return driver.findElement(successMessage).isDisplayed();
    }

    /** Returns the text of the success flash message */
    public String getSuccessMessage() {
        return driver.findElement(successMessage).getText();
    }

    /** Returns the current page title */
    public String getPageTitle() {
        return driver.getTitle();
    }
}

