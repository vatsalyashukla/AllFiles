package com.codeval.automation.base;

import com.codeval.automation.config.ConfigReader;
import com.codeval.automation.utils.WaitHelper;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected WebDriver driver;
    protected WaitHelper waitHelper;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitHelper = new WaitHelper(driver, ConfigReader.getInstance().getExplicitWait());
        PageFactory.initElements(driver, this);
    }

    protected void click(By locator) {
        waitHelper.waitForClickable(locator).click();
        log.debug("Clicked element: {}", locator);
    }

    protected void type(By locator, String text) {
        WebElement element = waitHelper.waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into element: {}", text, locator);
    }

    protected String getText(By locator) {
        return waitHelper.waitForVisible(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitHelper.waitForVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isEnabled(By locator) {
        try {
            return waitHelper.waitForVisible(locator).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public void navigateTo(String path) {
        String url = ConfigReader.getInstance().getUiBaseUrl() + path;
        driver.get(url);
        log.info("Navigated to: {}", url);
    }
}

