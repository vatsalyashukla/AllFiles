package org.example.listeners;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

/**
 * ============================================================
 *  LESSON 16 — TestNG Listeners
 * ============================================================
 *  WHAT IS A LISTENER?
 *   A Listener hooks into the TestNG lifecycle and lets you
 *   run custom code when test events happen, WITHOUT touching
 *   the test classes themselves.
 *
 *  ITestListener events (in order):
 *   onStart()           → before any test in the suite starts
 *   onTestStart()       → before each @Test method
 *   onTestSuccess()     → after a @Test passes
 *   onTestFailure()     → after a @Test fails
 *   onTestSkipped()     → after a @Test is skipped
 *   onFinish()          → after all tests in the suite finish
 *
 *  HOW TO ATTACH A LISTENER:
 *   Option A (class-level):  @Listeners(TestListener.class) on test class
 *   Option B (suite-level):  in testng.xml  <listener class-name="..."/>
 *   Option C (programmatic): via ServiceLoader (advanced)
 * ============================================================
 */
public class TestListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        System.out.println("\n====================================");
        System.out.println("▶  Suite starting: " + context.getName());
        System.out.println("====================================");
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("\n[START] " + result.getTestClass().getName()
                           + " → " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[PASS ] ✅ " + result.getName()
                           + " (" + getElapsedTime(result) + "ms)");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("[FAIL ] ❌ " + result.getName());
        System.out.println("         Reason: " + result.getThrowable().getMessage());

        // Auto-screenshot on failure
        takeScreenshot(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[SKIP ] ⚠️  " + result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("\n====================================");
        System.out.println("✅ Passed : " + context.getPassedTests().size());
        System.out.println("❌ Failed : " + context.getFailedTests().size());
        System.out.println("⚠️  Skipped: " + context.getSkippedTests().size());
        System.out.println("====================================\n");
    }

    // ---- Helper: take screenshot ----
    private void takeScreenshot(ITestResult result) {
        // Get the WebDriver instance from the test class (must extend BaseTest)
        Object testInstance = result.getInstance();
        WebDriver driver = null;

        try {
            // Grab the "driver" field via reflection
            java.lang.reflect.Field driverField =
                testInstance.getClass().getSuperclass().getDeclaredField("driver");
            driverField.setAccessible(true);
            driver = (WebDriver) driverField.get(testInstance);
        } catch (Exception e) {
            System.out.println("Could not get driver from test class: " + e.getMessage());
            return;
        }

        if (driver == null) return;

        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String path = "screenshots/listener/" + result.getName() + "_" +
                          System.currentTimeMillis() + ".png";
            File dest = new File(path);
            dest.getParentFile().mkdirs();
            FileUtils.copyFile(src, dest);
            System.out.println("         Screenshot: " + dest.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Could not save screenshot: " + e.getMessage());
        }
    }

    private long getElapsedTime(ITestResult result) {
        return result.getEndMillis() - result.getStartMillis();
    }
}

