package org.example.lessons;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

/**
 * ============================================================
 *  LESSON 18 — Cross-Browser Testing
 * ============================================================
 *  WHY CROSS-BROWSER?
 *   Websites can behave differently in Chrome vs Firefox vs Edge.
 *   A real test suite must run on ALL supported browsers.
 *
 *  HOW IT WORKS HERE:
 *   @Parameters({"browser"}) reads the browser name from testng.xml
 *   WebDriverManager handles driver download for each browser.
 *
 *  TO RUN:
 *   Use the testng-crossbrowser.xml file in the project root.
 *   Each <test> node in the XML passes a different "browser" param.
 *
 *   mvn test -DsuiteXmlFile=testng-crossbrowser.xml
 *
 *  SUPPORTED BROWSERS HERE:
 *   - chrome  → ChromeDriver
 *   - firefox → GeckoDriver
 *   - edge    → EdgeDriver
 * ============================================================
 */
public class Lesson18_CrossBrowser {

    protected WebDriver driver;

    @Parameters({"browser"})
    @BeforeMethod
    public void setUp(@Optional("chrome") String browser) {
        System.out.println("\n🌐 Setting up browser: " + browser.toUpperCase());

        switch (browser.toLowerCase()) {

            case "chrome" -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                // chromeOptions.addArguments("--headless"); // uncomment for headless
                driver = new ChromeDriver(chromeOptions);
            }

            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                // firefoxOptions.addArguments("-headless"); // uncomment for headless
                driver = new FirefoxDriver(firefoxOptions);
            }

            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                driver = new EdgeDriver(edgeOptions);
            }

            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ----------------------------------------------------------
    //  TESTS (run on every configured browser)
    // ----------------------------------------------------------

    @Test
    public void verifyHomePageTitle() {
        driver.get("https://the-internet.herokuapp.com");
        String title = driver.getTitle();
        System.out.println("Browser: " + driver.getClass().getSimpleName() + " | Title: " + title);
        Assert.assertEquals(title, "The Internet");
    }

    @Test
    public void verifyLoginPageElements() {
        driver.get("https://the-internet.herokuapp.com/login");

        boolean usernameVisible = driver.findElement(By.id("username")).isDisplayed();
        boolean passwordVisible = driver.findElement(By.id("password")).isDisplayed();
        boolean buttonVisible   = driver.findElement(By.cssSelector("button.radius")).isDisplayed();

        System.out.println("Browser: " + driver.getClass().getSimpleName());
        System.out.println("  Username field: " + usernameVisible);
        System.out.println("  Password field: " + passwordVisible);
        System.out.println("  Login button  : " + buttonVisible);

        Assert.assertTrue(usernameVisible && passwordVisible && buttonVisible,
            "All login elements should be visible");
    }

    @Test
    public void loginAndVerify() {
        driver.get("https://the-internet.herokuapp.com/login");

        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button.radius")).click();

        String flash = driver.findElement(By.cssSelector(".flash.success")).getText();
        System.out.println("[" + driver.getClass().getSimpleName() + "] " + flash.trim());

        Assert.assertTrue(flash.contains("You logged into a secure area!"));
    }
}

