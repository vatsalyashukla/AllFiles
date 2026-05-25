package org.example.lessons;

import org.example.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * ============================================================
 *  LESSON 10 — TestNG Features: DataProvider & Groups
 * ============================================================
 *  Topics covered:
 *   1. @DataProvider  → run the same test with multiple sets of data
 *   2. @Test(groups)  → tag tests into groups (smoke, regression, etc.)
 *   3. @Test(dependsOnMethods) → test that runs only if another passes
 *   4. @Test(expectedExceptions) → test that expects an exception
 *   5. @Test(priority) → control execution order
 *
 *  WHY DataProvider?
 *   Without it, you copy-paste the same test for each input.
 *   With it, one test method runs N times with different data.
 * ============================================================
 */
public class Lesson10_TestNG_Features extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: @DataProvider — Data-Driven Testing
    // ----------------------------------------------------------

    /**
     * A @DataProvider method returns a 2D Object array.
     * Each inner array = one set of test inputs.
     */
    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return new Object[][] {
            // { username,    password,               expectedResult }
            { "tomsmith",  "SuperSecretPassword!",  true  },  // valid login
            { "wronguser", "wrongpassword",         false },  // invalid login
            { "tomsmith",  "wrongpassword",         false },  // wrong password
        };
    }

    /**
     * This single test method will run 3 times — once for each row in loginData.
     * TestNG injects the row values as method parameters automatically.
     */
    @Test(dataProvider = "loginData", groups = "regression")
    public void loginWithMultipleCredentials(String username, String password, boolean shouldSucceed) {
        driver.get("https://the-internet.herokuapp.com/login");

        driver.findElement(org.openqa.selenium.By.id("username")).sendKeys(username);
        driver.findElement(org.openqa.selenium.By.id("password")).sendKeys(password);
        driver.findElement(org.openqa.selenium.By.cssSelector("button.radius")).click();

        boolean successVisible;
        try {
            successVisible = driver.findElement(
                org.openqa.selenium.By.cssSelector(".flash.success")
            ).isDisplayed();
        } catch (Exception e) {
            successVisible = false;
        }

        System.out.printf("User: %-12s | Pass: %-22s | Expected: %-5s | Got: %s%n",
            username, password, shouldSucceed, successVisible);

        Assert.assertEquals(successVisible, shouldSucceed);
    }

    // ----------------------------------------------------------
    //  PART 2: @Test(groups) — Tagging Tests
    // ----------------------------------------------------------

    /**
     * "smoke" tests = quick sanity checks (run on every build)
     * Run only smoke tests: mvn test -Dgroups=smoke
     */
    @Test(groups = "smoke", priority = 1)
    public void verifyGoogleLoads() {
        driver.get("https://www.google.com");
        Assert.assertTrue(driver.getTitle().contains("Google"));
        System.out.println("[SMOKE] Google loaded OK");
    }

    @Test(groups = "smoke", priority = 2)
    public void verifyLoginPageLoads() {
        driver.get("https://the-internet.herokuapp.com/login");
        Assert.assertEquals(driver.getTitle(), "The Internet");
        System.out.println("[SMOKE] Login page loaded OK");
    }

    /**
     * "regression" tests = full test suite (run before releases)
     * Run only regression: mvn test -Dgroups=regression
     */
    @Test(groups = "regression", priority = 3)
    public void verifyDropdownPageLoads() {
        driver.get("https://the-internet.herokuapp.com/dropdown");
        Assert.assertTrue(driver.getTitle().contains("The Internet"));
        System.out.println("[REGRESSION] Dropdown page loaded OK");
    }

    // ----------------------------------------------------------
    //  PART 3: @Test(dependsOnMethods) — Test Dependencies
    // ----------------------------------------------------------

    @Test(groups = "smoke", priority = 4)
    public void openLoginPage() {
        driver.get("https://the-internet.herokuapp.com/login");
        Assert.assertNotNull(driver.findElement(org.openqa.selenium.By.id("username")));
        System.out.println("Login page opened");
    }

    /**
     * This test only runs if openLoginPage() PASSED.
     * If openLoginPage() fails → this is automatically SKIPPED.
     */
    @Test(dependsOnMethods = "openLoginPage", groups = "smoke", priority = 5)
    public void performLogin() {
        // Since openLoginPage already navigated us here, we can continue
        driver.findElement(org.openqa.selenium.By.id("username")).sendKeys("tomsmith");
        driver.findElement(org.openqa.selenium.By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(org.openqa.selenium.By.cssSelector("button.radius")).click();

        Assert.assertTrue(
            driver.findElement(org.openqa.selenium.By.cssSelector(".flash.success")).isDisplayed()
        );
        System.out.println("Login performed successfully");
    }
}

