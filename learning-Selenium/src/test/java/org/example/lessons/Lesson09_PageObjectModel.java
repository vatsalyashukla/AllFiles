package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * ============================================================
 *  LESSON 9 — Page Object Model (POM)
 * ============================================================
 *  THE PROBLEM with writing tests directly:
 *   - Locators are scattered everywhere
 *   - If a locator changes, you update it in 10 test files
 *   - Tests are hard to read
 *
 *  THE SOLUTION — Page Object Model (POM):
 *   - Create one class per page (e.g., LoginPage, HomePage)
 *   - That class holds ALL locators and actions for that page
 *   - Tests just call methods like: loginPage.loginAs("user", "pass")
 *   - If a locator changes → fix it in ONE place only
 *
 *  STRUCTURE:
 *   - Pages are in:  src/test/java/org/example/pages/
 *   - Tests  are in: src/test/java/org/example/lessons/
 *
 *  See the pages/ package for LoginPage.java and HomePage.java
 * ============================================================
 */
public class Lesson09_PageObjectModel extends BaseTest {

    @Test
    public void successfulLogin() {
        // Without POM you'd do:
        //   driver.get("https://the-internet.herokuapp.com/login");
        //   driver.findElement(By.id("username")).sendKeys("tomsmith");
        //   driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        //   driver.findElement(By.cssSelector("button.radius")).click();
        //   Assert.assertTrue(driver.findElement(By.cssSelector(".flash.success")).isDisplayed());
        //
        // WITH POM:
        org.example.pages.LoginPage loginPage = new org.example.pages.LoginPage(driver);
        loginPage.open();
        loginPage.enterUsername("tomsmith");
        loginPage.enterPassword("SuperSecretPassword!");
        loginPage.clickLogin();

        org.example.pages.SecureAreaPage secureArea = new org.example.pages.SecureAreaPage(driver);
        Assert.assertTrue(secureArea.isSuccessMessageDisplayed());
        System.out.println("Message: " + secureArea.getSuccessMessage());
    }

    @Test
    public void failedLogin() {
        org.example.pages.LoginPage loginPage = new org.example.pages.LoginPage(driver);
        loginPage.open();
        loginPage.loginAs("wronguser", "wrongpassword");

        // Should stay on the login page and show error
        Assert.assertTrue(loginPage.isErrorMessageDisplayed());
        System.out.println("Error: " + loginPage.getErrorMessage());
    }

    @Test
    public void checkLoginPageTitle() {
        org.example.pages.LoginPage loginPage = new org.example.pages.LoginPage(driver);
        loginPage.open();

        Assert.assertEquals(driver.getTitle(), "The Internet");
    }
}

