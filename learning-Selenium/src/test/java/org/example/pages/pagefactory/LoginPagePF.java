package org.example.pages.pagefactory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.CacheLookup;
import org.openqa.selenium.support.FindAll;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.FindBys;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

/**
 * ============================================================
 *  PAGE FACTORY VERSION: Login Page
 * ============================================================
 *  KEY DIFFERENCE from regular POM (LoginPage.java):
 *
 *  Regular POM:
 *    private final By usernameField = By.id("username");
 *    driver.findElement(usernameField).sendKeys("...");
 *
 *  PageFactory POM:
 *    @FindBy(id = "username")
 *    private WebElement usernameField;
 *    usernameField.sendKeys("...");   ← no findElement() call needed!
 *
 *  HOW DOES IT WORK?
 *   PageFactory.initElements(driver, this) scans this class for
 *   all @FindBy annotations and creates lazy WebElement proxies.
 *   Each proxy calls driver.findElement() only when you first
 *   interact with it (lazy evaluation).
 * ============================================================
 */
public class LoginPagePF {

    private final WebDriver driver;

    // ----------------------------------------------------------
    //  @FindBy — replaces By.* locators
    //  Supports all the same strategies as By.*
    // ----------------------------------------------------------

    @FindBy(id = "username")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    // CSS selector
    @FindBy(css = "button.radius")
    private WebElement loginButton;

    // XPath
    @FindBy(xpath = "//h2")
    private WebElement pageHeading;

    // Flash messages
    @FindBy(css = ".flash.success")
    private WebElement successFlash;

    @FindBy(css = ".flash.error")
    private WebElement errorFlash;

    // ----------------------------------------------------------
    //  @FindBy with linkText and partialLinkText
    // ----------------------------------------------------------

    @FindBy(linkText = "Elemental Selenium")
    private WebElement elementalSeleniumLink;

    // ----------------------------------------------------------
    //  @FindBys — AND condition
    //  Element must match ALL listed @FindBy criteria
    //  (useful for very precise targeting)
    // ----------------------------------------------------------

    @FindBys({
        @FindBy(tagName = "input"),
        @FindBy(id = "username")
    })
    private WebElement usernameViaFindBys;  // must be BOTH an input AND id=username

    // ----------------------------------------------------------
    //  @FindAll — OR condition
    //  Returns elements matching ANY of the listed @FindBy criteria
    // ----------------------------------------------------------

    @FindAll({
        @FindBy(id = "username"),
        @FindBy(id = "password")
    })
    private List<WebElement> allInputFields;  // username OR password field

    // ----------------------------------------------------------
    //  @CacheLookup
    //  Tells PageFactory: once found, CACHE the element reference.
    //  Re-uses the same WebElement object without calling
    //  driver.findElement() again on every interaction.
    //
    //  USE WHEN: element is static and never re-rendered by JS/AJAX
    //  AVOID WHEN: element can go stale (dynamic page, AJAX updates)
    // ----------------------------------------------------------

    @FindBy(css = "button.radius")
    @CacheLookup
    private WebElement cachedLoginButton;

    // ----------------------------------------------------------
    //  CONSTRUCTOR — MANDATORY call to PageFactory.initElements()
    // ----------------------------------------------------------

    public LoginPagePF(WebDriver driver) {
        this.driver = driver;
        // This single line wires all @FindBy fields to the driver.
        // Without this, every @FindBy field will be null!
        PageFactory.initElements(driver, this);
    }

    // ----------------------------------------------------------
    //  ACTIONS — same as regular POM but use @FindBy fields directly
    // ----------------------------------------------------------

    public void open() {
        driver.get("https://the-internet.herokuapp.com/login");
    }

    public void enterUsername(String username) {
        usernameField.clear();
        usernameField.sendKeys(username);  // no driver.findElement() needed!
    }

    public void enterPassword(String password) {
        passwordField.clear();
        passwordField.sendKeys(password);
    }

    public void clickLogin() {
        loginButton.click();
    }

    public void loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    // ----------------------------------------------------------
    //  QUERIES
    // ----------------------------------------------------------

    public boolean isSuccessMessageDisplayed() {
        try {
            return successFlash.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getSuccessMessage() {
        return successFlash.getText();
    }

    public boolean isErrorMessageDisplayed() {
        try {
            return errorFlash.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessage() {
        return errorFlash.getText();
    }

    public String getHeadingText() {
        return pageHeading.getText();
    }

    /** Demonstrates @FindAll — returns count of username + password fields found */
    public int getInputFieldCount() {
        return allInputFields.size();
    }

    /** Demonstrates @FindBys — returns true if usernameViaFindBys resolved correctly */
    public boolean isUsernameFoundViaFindBys() {
        return usernameViaFindBys.isDisplayed();
    }
}

