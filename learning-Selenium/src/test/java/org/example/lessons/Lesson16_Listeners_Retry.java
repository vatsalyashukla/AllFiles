package org.example.lessons;

import org.example.base.BaseTest;
import org.example.listeners.RetryAnalyzer;
import org.example.listeners.TestListener;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * ============================================================
 *  LESSON 16 — Listeners & Retry Analyzer
 * ============================================================
 *  TWO THINGS DEMONSTRATED HERE:
 *
 *  1) @Listeners(TestListener.class)
 *     Attaches our custom listener to this test class.
 *     The listener will print START / PASS / FAIL / SKIP
 *     and auto-screenshot on any failure.
 *
 *  2) @Test(retryAnalyzer = RetryAnalyzer.class)
 *     Marks a test as "retry-able" — if it fails, it will
 *     automatically be rerun up to MAX_RETRIES times.
 *
 *  IMPORTANT:
 *   - See TestListener.java  for the listener implementation
 *   - See RetryAnalyzer.java for the retry implementation
 * ============================================================
 */
@Listeners(TestListener.class)  // Attach the listener to this class
public class Lesson16_Listeners_Retry extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: Listener in action (all events will be printed)
    // ----------------------------------------------------------

    @Test(groups = "smoke")
    public void passingTest() {
        driver.get("https://www.google.com");
        Assert.assertTrue(driver.getTitle().contains("Google"));
        // Listener will log: [PASS] ✅ passingTest (XXms)
    }

    @Test(groups = "smoke")
    public void anotherPassingTest() {
        driver.get("https://the-internet.herokuapp.com");
        Assert.assertEquals(driver.getTitle(), "The Internet");
    }

    // Intentionally fails to show listener + screenshot behavior
    // (Remove the expected failure comment when you want to actually see the failure output)
    @Test(groups = "regression", expectedExceptions = AssertionError.class)
    public void demonstrateFailureListener() {
        driver.get("https://www.google.com");
        // This assertion will fail — listener will fire onTestFailure
        Assert.assertEquals(driver.getTitle(), "This title does not exist");
        // Listener will log: [FAIL] ❌ demonstrateFailureListener
        //                    Screenshot will be saved automatically
    }

    // ----------------------------------------------------------
    //  PART 2: Retry Analyzer in action
    // ----------------------------------------------------------

    private static int callCount = 0; // simulate a flaky test

    /**
     * This test is "flaky" — it fails the first 2 times and passes on the 3rd.
     * With retryAnalyzer, TestNG will automatically rerun it.
     */
    @Test(retryAnalyzer = RetryAnalyzer.class, groups = "regression")
    public void flakyTest() {
        callCount++;
        System.out.println("flakyTest → call #" + callCount);

        if (callCount < 3) {
            // Simulate a flaky failure
            Assert.fail("Simulated intermittent failure on call #" + callCount);
        }

        // Passes on the 3rd attempt
        System.out.println("flakyTest passed on attempt #" + callCount);
        Assert.assertTrue(true);
    }

    // ----------------------------------------------------------
    //  PART 3: Skipped test (to show onTestSkipped in listener)
    // ----------------------------------------------------------

    @Test(dependsOnMethods = "nonExistentMethod", groups = "regression")
    public void skippedTest() {
        // This will be SKIPPED because nonExistentMethod doesn't exist
        // Listener will log: [SKIP] ⚠️ skippedTest
        driver.get("https://www.google.com");
    }

    @Test(groups = "smoke")
    public void loginPageLoads() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement usernameField = driver.findElement(By.id("username"));
        Assert.assertTrue(usernameField.isDisplayed());
        System.out.println("Login page loaded and username field visible");
    }
}

