package com.codeval.automation.ui.pages;

import com.codeval.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-btn");
    private static final By ERROR_MESSAGE = By.cssSelector(".login-error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToLoginPage(String baseUrl) {
        driver.get(baseUrl + "/login");
        log.info("Navigated to login page");
    }

    public void login(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
        log.info("Logged in as: {}", username);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_MESSAGE);
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }
}

