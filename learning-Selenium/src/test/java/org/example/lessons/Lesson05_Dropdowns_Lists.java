package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * ============================================================
 *  LESSON 5 — Dropdowns, Multiple Elements & Screenshots
 * ============================================================
 *  Topics covered:
 *   1. Select class         → interact with <select> dropdowns
 *   2. findElements()       → find multiple elements at once (returns a List)
 *   3. TakesScreenshot      → capture a screenshot
 * ============================================================
 */
public class Lesson05_Dropdowns_Lists extends BaseTest {

    @Test
    public void workWithDropdown() {
        driver.get("https://the-internet.herokuapp.com/dropdown");

        // Find the <select> element
        WebElement dropdownElement = driver.findElement(By.id("dropdown"));

        // Wrap it in Selenium's Select class
        Select dropdown = new Select(dropdownElement);

        // --- 3 ways to select an option ---

        // 1. By visible text
        dropdown.selectByVisibleText("Option 1");
        System.out.println("Selected: " + dropdown.getFirstSelectedOption().getText());

        // 2. By value attribute
        dropdown.selectByValue("2");
        System.out.println("Selected: " + dropdown.getFirstSelectedOption().getText());

        // 3. By index (0-based)
        dropdown.selectByIndex(1);
        System.out.println("Selected: " + dropdown.getFirstSelectedOption().getText());

        Assert.assertEquals(dropdown.getFirstSelectedOption().getText(), "Option 1");
    }

    @Test
    public void getAllDropdownOptions() {
        driver.get("https://the-internet.herokuapp.com/dropdown");

        Select dropdown = new Select(driver.findElement(By.id("dropdown")));

        // Get all options in the dropdown
        List<WebElement> options = dropdown.getOptions();
        System.out.println("Total options: " + options.size());

        for (WebElement option : options) {
            System.out.println("  Option: " + option.getText());
        }

        // There should be 3 options (1 placeholder + 2 real options)
        Assert.assertEquals(options.size(), 3);
    }

    @Test
    public void findMultipleElements() {
        driver.get("https://the-internet.herokuapp.com/");

        // findElements() returns ALL matching elements as a List
        List<WebElement> links = driver.findElements(By.tagName("a"));
        System.out.println("Total links on page: " + links.size());

        // Print first 5 links
        for (int i = 0; i < 5 && i < links.size(); i++) {
            System.out.println("Link " + i + ": " + links.get(i).getText());
        }

        Assert.assertTrue(links.size() > 0, "Page should have at least one link");
    }
}

