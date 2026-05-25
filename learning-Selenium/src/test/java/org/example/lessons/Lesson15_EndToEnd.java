package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.example.pages.LoginPage;
import org.example.pages.SecureAreaPage;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import org.apache.commons.io.FileUtils;
import java.io.File;
import java.io.IOException;
import java.time.Duration;

/**
 * ============================================================
 *  LESSON 15 — End-to-End Project (Putting It All Together)
 * ============================================================
 *  This lesson simulates a real-world test suite by combining:
 *   ✅ Page Object Model        (Lesson 9)
 *   ✅ Explicit Waits           (Lesson 4 & 12)
 *   ✅ DataProvider             (Lesson 10)
 *   ✅ Screenshot on failure    (Lesson 8)
 *   ✅ Cookies                  (Lesson 11)
 *   ✅ Actions                  (Lesson 7)
 *   ✅ Dynamic content handling (Lesson 13)
 *
 *  SCENARIO: Test the login flow of The Internet app end-to-end.
 * ============================================================
 */
public class Lesson15_EndToEnd extends BaseTest {

    // ----------------------------------------------------------
    //  SCREENSHOT ON FAILURE — a must-have in real projects
    //  @AfterMethod receives the test result so we know if it failed
    // ----------------------------------------------------------

    @AfterMethod(alwaysRun = true)
    public void captureScreenshotOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            System.out.println("Test FAILED: " + result.getName() + " — taking screenshot...");
            try {
                File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                String path = "screenshots/failures/" + result.getName() + "_" +
                              System.currentTimeMillis() + ".png";
                File dest = new File(path);
                dest.getParentFile().mkdirs();
                FileUtils.copyFile(screenshot, dest);
                System.out.println("Screenshot saved: " + dest.getAbsolutePath());
            } catch (IOException e) {
                System.out.println("Could not save screenshot: " + e.getMessage());
            }
        }
    }

    // ----------------------------------------------------------
    //  TEST 1: Full happy-path login → verify secure area → logout
    // ----------------------------------------------------------

    @Test(groups = "smoke")
    public void e2e_LoginAndLogout() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();

        // Fill and submit using POM methods
        loginPage.loginAs("tomsmith", "SuperSecretPassword!");

        // Verify we landed on the secure area
        SecureAreaPage secureArea = new SecureAreaPage(driver);
        Assert.assertTrue(secureArea.isSuccessMessageDisplayed(),
            "Should show success message after login");
        System.out.println("✅ Login success: " + secureArea.getSuccessMessage().trim());

        // Logout
        secureArea.logout();

        // Should be back on the login page
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlContains("/login"));
        System.out.println("✅ Logout successful, URL: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    // ----------------------------------------------------------
    //  TEST 2: Failed login shows correct error
    // ----------------------------------------------------------

    @Test(groups = "regression")
    public void e2e_InvalidLoginShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAs("invalid_user", "invalid_pass");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
            "Error message should appear for wrong credentials");

        String error = loginPage.getErrorMessage();
        System.out.println("✅ Correct error shown: " + error.trim());
        Assert.assertTrue(error.contains("Your username is invalid!"),
            "Error text mismatch: " + error);
    }

    // ----------------------------------------------------------
    //  TEST 3: Data-driven login test (multiple users)
    // ----------------------------------------------------------

    @org.testng.annotations.DataProvider(name = "users")
    public Object[][] users() {
        return new Object[][] {
            { "tomsmith", "SuperSecretPassword!",  true  },
            { "baduser",  "badpassword",           false },
        };
    }

    @Test(dataProvider = "users", groups = "regression")
    public void e2e_LoginDataDriven(String user, String pass, boolean expectSuccess) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAs(user, pass);

        if (expectSuccess) {
            SecureAreaPage secureArea = new SecureAreaPage(driver);
            Assert.assertTrue(secureArea.isSuccessMessageDisplayed());
            System.out.println("✅ [" + user + "] Login succeeded as expected");
        } else {
            Assert.assertTrue(loginPage.isErrorMessageDisplayed());
            System.out.println("✅ [" + user + "] Error shown as expected");
        }
    }

    // ----------------------------------------------------------
    //  TEST 4: Bypass login using cookie (fast path)
    // ----------------------------------------------------------

    @Test(groups = "regression")
    public void e2e_BypassLoginWithCookie() {
        // Step 1: Login once to get the session cookie
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAs("tomsmith", "SuperSecretPassword!");

        org.openqa.selenium.Cookie session = driver.manage().getCookieNamed("rack.session");

        if (session == null) {
            System.out.println("⚠️  Session cookie not found, skipping cookie bypass test");
            return;
        }

        // Step 2: Clear session and re-inject cookie
        driver.manage().deleteAllCookies();
        driver.get("https://the-internet.herokuapp.com");
        driver.manage().addCookie(session);

        // Step 3: Navigate directly to the secure area — no login form
        driver.get("https://the-internet.herokuapp.com/secure");

        SecureAreaPage secureArea = new SecureAreaPage(driver);
        Assert.assertTrue(secureArea.isSuccessMessageDisplayed());
        System.out.println("✅ Accessed secure area via cookie — no login form needed!");
    }

    // ----------------------------------------------------------
    //  TEST 5: Dynamic loading with wait (full realistic scenario)
    // ----------------------------------------------------------

    @Test(groups = "smoke")
    public void e2e_DynamicLoadingFlow() {
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");

        WebElement startButton = driver.findElement(By.cssSelector("#start button"));
        System.out.println("Clicking Start...");
        startButton.click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement result = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );

        System.out.println("✅ Dynamic content loaded: " + result.getText());
        Assert.assertEquals(result.getText(), "Hello World!");
    }
}

