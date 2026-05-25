package org.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * PAGE OBJECT: Login Page
 * URL: https://the-internet.herokuapp.com/login
 *
 * This class represents the Login page.
 * It holds all locators and all actions you can do on this page.
 * Tests NEVER use By.id(...) directly — they call methods on this class.
 */
public class LoginPage {

    private final WebDriver driver;

    // ---- LOCATORS (all in one place) ----
    private final By usernameField  = By.id("username");
    private final By passwordField  = By.id("password");
    private final By loginButton    = By.cssSelector("button.radius");
    private final By errorMessage   = By.cssSelector(".flash.error");

    // ---- CONSTRUCTOR ----
    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // ---- ACTIONS ----

    /** Navigate to the login page */
    public void open() {
        driver.get("https://the-internet.herokuapp.com/login");
    }

    /** Type into the username field */
    public void enterUsername(String username) {
        driver.findElement(usernameField).clear();
        driver.findElement(usernameField).sendKeys(username);
    }

    /** Type into the password field */
    public void enterPassword(String password) {
        driver.findElement(passwordField).clear();
        driver.findElement(passwordField).sendKeys(password);
    }

    /** Click the Login button */
    public void clickLogin() {
        driver.findElement(loginButton).click();
    }

    /** Shortcut: fill credentials and click login in one call */
    public void loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    // ---- ASSERTIONS / QUERIES ----

    /** Returns true if the error flash message is shown */
    public boolean isErrorMessageDisplayed() {
        return driver.findElement(errorMessage).isDisplayed();
    }

    /** Returns the text of the error flash message */
    public String getErrorMessage() {
        return driver.findElement(errorMessage).getText();
    }
}

