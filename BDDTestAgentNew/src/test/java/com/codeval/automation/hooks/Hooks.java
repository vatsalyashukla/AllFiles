package com.codeval.automation.hooks;

import com.codeval.automation.context.ScenarioContext;
import com.codeval.automation.utils.ConfigReader;
import com.codeval.automation.utils.RestAssuredHelper;
import com.codeval.automation.utils.ScreenshotUtils;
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
    private final ScenarioContext scenarioContext;
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    public Hooks(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
    }

    @Before(value = "@ui", order = 0)
    public void setUpBrowser(Scenario scenario) {
        log.info("Setting up browser for scenario: {}", scenario.getName());
        ConfigReader config = ConfigReader.getInstance();
        WebDriver driver = createDriver(config.getBrowser(), config.isHeadless());
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(config.getInt("implicit.wait.seconds", 10)));
        driver.manage().window().maximize();
        driverThreadLocal.set(driver);
        scenarioContext.set("driver", driver);
    }

    @Before(value = "@api", order = 0)
    public void setUpApi(Scenario scenario) {
        log.info("Setting up API context for scenario: {}", scenario.getName());
        RestAssuredHelper.getBaseSpec();
    }

    @Before(order = 1)
    public void logScenarioStart(Scenario scenario) {
        log.info("========== STARTING: {} ==========", scenario.getName());
        log.info("Tags: {}", scenario.getSourceTagNames());
    }

    @After(value = "@ui", order = 1)
    public void captureScreenshotOnFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            WebDriver driver = driverThreadLocal.get();
            if (driver != null && ConfigReader.getInstance().getBoolean("screenshot.on.failure", true)) {
                ScreenshotUtils.captureAndAttach(driver, scenario);
            }
        }
    }

    @After(value = "@ui", order = 0)
    public void tearDownBrowser(Scenario scenario) {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            log.info("Closing browser for scenario: {}", scenario.getName());
            driver.quit();
            driverThreadLocal.remove();
        }
    }

    @After(order = 2)
    public void logScenarioEnd(Scenario scenario) {
        log.info("========== FINISHED: {} | Status: {} ==========",
                scenario.getName(), scenario.getStatus());
    }

    @After(order = 3)
    public void clearContext() {
        scenarioContext.clear();
    }

    private WebDriver createDriver(String browser, boolean headless) {
        switch (browser.toLowerCase()) {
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

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }
}

