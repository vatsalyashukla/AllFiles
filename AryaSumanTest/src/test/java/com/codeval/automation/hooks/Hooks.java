package com.codeval.automation.hooks;

import com.codeval.automation.config.ConfigReader;
import com.codeval.automation.utils.ScreenshotHelper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private final ConfigReader config = ConfigReader.getInstance();

    @Before(value = "@ui or @e2e", order = 0)
    public void setupBrowser(Scenario scenario) {
        log.info("Setting up browser for scenario: {}", scenario.getName());
        WebDriver driver = createDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        driver.manage().window().maximize();
        driverThreadLocal.set(driver);
    }

    @Before(order = 1)
    public void logScenarioStart(Scenario scenario) {
        log.info("========== STARTING SCENARIO: {} ==========", scenario.getName());
        log.info("Tags: {}", scenario.getSourceTagNames());
    }

    @After(value = "@ui or @e2e", order = 1)
    public void captureScreenshotOnFailure(Scenario scenario) {
        WebDriver driver = driverThreadLocal.get();
        if (scenario.isFailed() && driver != null) {
            byte[] screenshot = ScreenshotHelper.takeScreenshot(driver);
            if (screenshot.length > 0) {
                scenario.attach(screenshot, "image/png", "failure-screenshot");
                log.info("Screenshot captured for failed scenario: {}", scenario.getName());
            }
        }
    }

    @After(value = "@ui or @e2e", order = 0)
    public void teardownBrowser(Scenario scenario) {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            log.info("Closing browser for scenario: {}", scenario.getName());
            driver.quit();
            driverThreadLocal.remove();
        }
    }

    @After(order = 2)
    public void logScenarioEnd(Scenario scenario) {
        log.info("========== FINISHED SCENARIO: {} | Status: {} ==========",
                scenario.getName(), scenario.getStatus());
    }

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    private WebDriver createDriver() {
        String browser = config.getBrowser().toLowerCase();
        boolean headless = config.isHeadless();

        switch (browser) {
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = new FirefoxOptions();
                if (headless) options.addArguments("--headless");
                return new FirefoxDriver(options);
            }
            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions options = new EdgeOptions();
                if (headless) options.addArguments("--headless");
                return new EdgeDriver(options);
            }
            default -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                if (headless) options.addArguments("--headless=new");
                options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
                return new ChromeDriver(options);
            }
        }
    }
}

