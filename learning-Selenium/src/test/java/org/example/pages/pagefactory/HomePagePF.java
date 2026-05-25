package org.example.pages.pagefactory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.CacheLookup;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

/**
 * PAGE FACTORY VERSION: Home Page (the-internet.herokuapp.com)
 * Demonstrates @FindBy with tagName and a List of WebElements.
 */
public class HomePagePF {

    private final WebDriver driver;

    // Find ALL <a> tags on the page into a List
    @FindBy(tagName = "a")
    private List<WebElement> allLinks;

    // The main heading
    @FindBy(tagName = "h1")
    @CacheLookup
    private WebElement mainHeading;

    // All list items (the feature links)
    @FindBy(css = "ul li a")
    private List<WebElement> featureLinks;

    public HomePagePF(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void open() {
        driver.get("https://the-internet.herokuapp.com");
    }

    public String getHeading() {
        return mainHeading.getText();
    }

    public int getLinkCount() {
        return allLinks.size();
    }

    public int getFeatureLinkCount() {
        return featureLinks.size();
    }

    public void clickFeatureLink(String linkText) {
        featureLinks.stream()
            .filter(l -> l.getText().equalsIgnoreCase(linkText))
            .findFirst()
            .ifPresent(WebElement::click);
    }

    public List<WebElement> getFeatureLinks() {
        return featureLinks;
    }
}

