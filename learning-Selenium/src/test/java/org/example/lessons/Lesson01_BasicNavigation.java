package org.example.lessons;

import org.example.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * ============================================================
 *  LESSON 1 — Launch a Browser & Basic Navigation
 * ============================================================
 *  Topics covered:
 *   1. driver.get()         → navigate to a URL
 *   2. driver.getTitle()    → get the page title
 *   3. driver.getCurrentUrl() → get the current URL
 *   4. driver.navigate()    → back, forward, refresh
 * ============================================================
 */
public class Lesson01_BasicNavigation extends BaseTest {

    @Test
    public void openWebsite() {
        // 1. Navigate to a URL
        driver.get("https://www.google.com");

        // 2. Get and print the title of the page
        String title = driver.getTitle();
        System.out.println("Page Title: " + title);

        // 3. Assert that the title contains "Google"
        Assert.assertTrue(title.contains("Google"), "Title should contain 'Google'");
    }

    @Test
    public void navigationCommands() {
        // Visit first page
        driver.get("https://www.wikipedia.org");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Visit second page
        driver.get("https://www.google.com");
        System.out.println("After navigation: " + driver.getCurrentUrl());

        // Go back to Wikipedia
        driver.navigate().back();
        System.out.println("After back: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("wikipedia"));

        // Go forward to Google
        driver.navigate().forward();
        System.out.println("After forward: " + driver.getCurrentUrl());

        // Refresh the current page
        driver.navigate().refresh();
        System.out.println("After refresh: " + driver.getCurrentUrl());
    }
}

