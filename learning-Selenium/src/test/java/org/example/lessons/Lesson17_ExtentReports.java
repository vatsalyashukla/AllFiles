package org.example.lessons;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import org.apache.commons.io.FileUtils;
import java.io.File;
import java.io.IOException;
import java.time.Duration;

/**
 * ============================================================
 *  LESSON 17 — Extent Reports (Rich HTML Reports)
 * ============================================================
 *  WHAT IS EXTENTREPORTS?
 *   A reporting library that generates beautiful, interactive
 *   HTML reports showing test results, logs, screenshots,
 *   and metadata — much better than plain console output.
 *
 *  KEY CLASSES:
 *   ExtentReports      → the report manager (one per suite)
 *   ExtentSparkReporter → defines the output file (HTML)
 *   ExtentTest         → represents a single test in the report
 *
 *  REPORT OUTPUT: target/extent-report/TestReport.html
 *   Open this file in any browser after running tests.
 *
 *  NOTE: This class manages its own driver lifecycle (not BaseTest)
 *  because we need precise control over when to take screenshots.
 * ============================================================
 */
public class Lesson17_ExtentReports {

    private WebDriver driver;

    // One ExtentReports instance shared across all tests (static)
    private static ExtentReports extent;

    // One ExtentTest per @Test method (holds logs for that test)
    private ExtentTest test;

    // ----------------------------------------------------------
    //  SETUP: Create the report once before the entire class
    // ----------------------------------------------------------

    @BeforeClass
    public static void setUpReport() {
        // Define where the HTML report will be saved
        ExtentSparkReporter sparkReporter =
            new ExtentSparkReporter("target/extent-report/TestReport.html");
        sparkReporter.config().setReportName("Selenium Learning — Test Report");
        sparkReporter.config().setDocumentTitle("Test Results");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        // Add system/environment info to the report
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        extent.setSystemInfo("Browser", "Chrome");
        extent.setSystemInfo("Tester", "Learning Selenium");
    }

    @BeforeMethod
    public void setUpDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    // ----------------------------------------------------------
    //  AFTER EACH TEST: log PASS/FAIL and attach screenshot on fail
    // ----------------------------------------------------------

    @AfterMethod
    public void logResult(ITestResult result) {
        if (result.getStatus() == ITestResult.SUCCESS) {
            test.log(Status.PASS, "✅ Test passed");

        } else if (result.getStatus() == ITestResult.FAILURE) {
            test.log(Status.FAIL, "❌ Test failed: " + result.getThrowable().getMessage());

            // Attach screenshot to the report
            try {
                String screenshotPath = captureScreenshot(result.getName());
                test.addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
            } catch (IOException e) {
                test.log(Status.WARNING, "Could not attach screenshot: " + e.getMessage());
            }

        } else if (result.getStatus() == ITestResult.SKIP) {
            test.log(Status.SKIP, "⚠️ Test skipped");
        }

        if (driver != null) {
            driver.quit();
        }
    }

    // ----------------------------------------------------------
    //  TEARDOWN: Write the report to disk after all tests finish
    // ----------------------------------------------------------

    @AfterClass
    public static void tearDownReport() {
        extent.flush(); // IMPORTANT: writes all data to the HTML file
        System.out.println("\n📊 Report saved to: target/extent-report/TestReport.html");
        System.out.println("   Open it in your browser to view results!\n");
    }

    // ----------------------------------------------------------
    //  TESTS — each creates an ExtentTest node in the report
    // ----------------------------------------------------------

    @Test
    public void googleLoads() {
        test = extent.createTest("Google Homepage Test",
                                 "Verify Google homepage loads and title is correct");

        test.log(Status.INFO, "Navigating to https://www.google.com");
        driver.get("https://www.google.com");

        String title = driver.getTitle();
        test.log(Status.INFO, "Page title: " + title);

        Assert.assertTrue(title.contains("Google"));
        test.log(Status.PASS, "Title contains 'Google' ✅");
    }

    @Test
    public void loginSuccess() {
        test = extent.createTest("Login — Valid Credentials",
                                 "Verify login succeeds with correct credentials");

        test.log(Status.INFO, "Navigating to login page");
        driver.get("https://the-internet.herokuapp.com/login");

        test.log(Status.INFO, "Entering credentials: tomsmith / SuperSecretPassword!");
        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button.radius")).click();

        String message = driver.findElement(By.cssSelector(".flash.success")).getText();
        test.log(Status.INFO, "Flash message: " + message.trim());

        Assert.assertTrue(message.contains("You logged into a secure area!"));
    }

    @Test
    public void loginFailure() {
        test = extent.createTest("Login — Invalid Credentials",
                                 "Verify error message appears for wrong credentials");

        driver.get("https://the-internet.herokuapp.com/login");
        driver.findElement(By.id("username")).sendKeys("wronguser");
        driver.findElement(By.id("password")).sendKeys("wrongpass");
        driver.findElement(By.cssSelector("button.radius")).click();

        test.log(Status.INFO, "Submitted wrong credentials");
        String error = driver.findElement(By.cssSelector(".flash.error")).getText();
        test.log(Status.INFO, "Error message: " + error.trim());

        Assert.assertTrue(error.contains("Your username is invalid!"));
    }

    // Intentionally fails to show a failure entry with screenshot in the report
    @Test
    public void intentionalFailForDemoOnly() {
        test = extent.createTest("Intentional Failure (Demo)",
                                 "This test fails on purpose to show the screenshot attachment in report");

        test.log(Status.INFO, "This test will fail intentionally");
        driver.get("https://www.google.com");
        test.log(Status.WARNING, "About to assert something wrong...");

        // This will fail → screenshot gets attached to the HTML report
        Assert.assertEquals(driver.getTitle(), "Not Google");
    }

    // ----------------------------------------------------------
    //  Helper: capture screenshot, return path
    // ----------------------------------------------------------

    private String captureScreenshot(String testName) throws IOException {
        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        String path = "target/extent-report/screenshots/" + testName + "_" +
                      System.currentTimeMillis() + ".png";
        File dest = new File(path);
        dest.getParentFile().mkdirs();
        FileUtils.copyFile(src, dest);
        return dest.getAbsolutePath();
    }
}

