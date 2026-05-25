package org.example.lessons;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * ============================================================
 *  LESSON 19 — Parallel Test Execution (Thread-Safe WebDriver)
 * ============================================================
 *  PROBLEM with parallel tests:
 *   If two tests share one WebDriver instance (as in BaseTest),
 *   they will interfere with each other — race conditions!
 *
 *  SOLUTION: ThreadLocal<WebDriver>
 *   ThreadLocal stores a separate copy of a variable FOR EACH THREAD.
 *   So thread-1 gets its own Chrome, thread-2 gets its own Chrome, etc.
 *
 *  RUN WITH:
 *   mvn test -DsuiteXmlFile=testng-parallel.xml
 *
 *  You'll see multiple Chrome windows open simultaneously!
 * ============================================================
 */
public class Lesson19_ParallelTests {

    // ThreadLocal: each thread (each parallel test) gets its own WebDriver
    private static final ThreadLocal<WebDriver> threadDriver = new ThreadLocal<>();

    // Convenience getter
    protected WebDriver getDriver() {
        return threadDriver.get();
    }

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        // options.addArguments("--headless"); // uncomment for CI — no windows popping
        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Store in ThreadLocal — this thread's private copy
        threadDriver.set(driver);

        System.out.println("[Thread " + Thread.currentThread().getId() + "] Browser opened");
    }

    @AfterMethod
    public void tearDown() {
        WebDriver driver = threadDriver.get();
        if (driver != null) {
            driver.quit();
            threadDriver.remove(); // IMPORTANT: always clean up ThreadLocal
        }
        System.out.println("[Thread " + Thread.currentThread().getId() + "] Browser closed");
    }

    // ----------------------------------------------------------
    //  These 4 tests will run simultaneously (3 at a time)
    //  Each in its own thread with its own browser window
    // ----------------------------------------------------------

    @Test(groups = "smoke")
    public void testGoogle() {
        long threadId = Thread.currentThread().getId();
        System.out.println("[Thread " + threadId + "] → testGoogle starting");

        getDriver().get("https://www.google.com");
        String title = getDriver().getTitle();

        System.out.println("[Thread " + threadId + "] Google title: " + title);
        Assert.assertTrue(title.contains("Google"));
    }

    @Test(groups = "smoke")
    public void testWikipedia() {
        long threadId = Thread.currentThread().getId();
        System.out.println("[Thread " + threadId + "] → testWikipedia starting");

        getDriver().get("https://www.wikipedia.org");
        String title = getDriver().getTitle();

        System.out.println("[Thread " + threadId + "] Wikipedia title: " + title);
        Assert.assertTrue(title.contains("Wikipedia"));
    }

    @Test(groups = "smoke")
    public void testInternetHomePage() {
        long threadId = Thread.currentThread().getId();
        System.out.println("[Thread " + threadId + "] → testInternetHomePage starting");

        getDriver().get("https://the-internet.herokuapp.com");
        Assert.assertEquals(getDriver().getTitle(), "The Internet");
        System.out.println("[Thread " + threadId + "] The Internet loaded OK");
    }

    @Test(groups = "smoke")
    public void testLoginPage() {
        long threadId = Thread.currentThread().getId();
        System.out.println("[Thread " + threadId + "] → testLoginPage starting");

        getDriver().get("https://the-internet.herokuapp.com/login");
        boolean visible = getDriver().findElement(By.id("username")).isDisplayed();

        System.out.println("[Thread " + threadId + "] Username field visible: " + visible);
        Assert.assertTrue(visible);
    }
}

