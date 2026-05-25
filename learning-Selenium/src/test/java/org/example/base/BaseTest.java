package org.example.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * ============================================================
 *  BASE TEST CLASS
 * ============================================================
 *  Every lesson class extends this.
 *  It handles:
 *    - Automatically downloading the correct ChromeDriver
 *    - Opening a new browser before each test
 *    - Closing the browser after each test
 * ============================================================
 */
public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        // WebDriverManager automatically downloads the ChromeDriver
        // that matches your installed Chrome version. No manual setup needed!
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        // options.addArguments("--headless");  // Uncomment to run without UI

        driver = new ChromeDriver(options);

        // Wait up to 10 seconds for elements to appear before throwing an error
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Maximize the browser window
        driver.manage().window().maximize();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit(); // Close browser and end the WebDriver session
        }
    }
}

