package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Set;

/**
 * ============================================================
 *  LESSON 11 — Cookies & Browser Storage
 * ============================================================
 *  Topics covered:
 *   1. Read cookies         → getAllCookies(), getCookieNamed()
 *   2. Add a cookie         → addCookie()
 *   3. Delete cookies       → deleteCookie(), deleteAllCookies()
 *   4. Use cookies to skip login (a real-world trick!)
 *
 *  WHY COOKIES MATTER IN SELENIUM?
 *   - Authentication state is stored in cookies
 *   - You can inject a cookie to appear "already logged in"
 *     without going through the UI login flow every test
 *   - Faster tests, fewer UI interactions needed
 * ============================================================
 */
public class Lesson11_Cookies extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: READ COOKIES
    // ----------------------------------------------------------

    @Test
    public void readAllCookies() {
        driver.get("https://the-internet.herokuapp.com/login");

        // Login first so a session cookie is created
        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button.radius")).click();

        // Get all cookies the browser holds for this site
        Set<Cookie> cookies = driver.manage().getCookies();
        System.out.println("Total cookies: " + cookies.size());

        for (Cookie cookie : cookies) {
            System.out.println("  Name  : " + cookie.getName());
            System.out.println("  Value : " + cookie.getValue());
            System.out.println("  Domain: " + cookie.getDomain());
            System.out.println("  Path  : " + cookie.getPath());
            System.out.println("  ---");
        }

        Assert.assertTrue(cookies.size() > 0, "Should have at least one cookie after login");
    }

    @Test
    public void getSpecificCookie() {
        driver.get("https://the-internet.herokuapp.com/login");
        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button.radius")).click();

        // Get the session cookie by name
        Cookie sessionCookie = driver.manage().getCookieNamed("rack.session");

        if (sessionCookie != null) {
            System.out.println("Session cookie found!");
            System.out.println("Value: " + sessionCookie.getValue());
        } else {
            System.out.println("No cookie named 'rack.session' found.");
        }
    }

    // ----------------------------------------------------------
    //  PART 2: ADD & DELETE COOKIES
    // ----------------------------------------------------------

    @Test
    public void addCustomCookie() {
        driver.get("https://the-internet.herokuapp.com");

        // Create a new cookie
        Cookie myCookie = new Cookie("my_test_cookie", "hello_selenium");
        driver.manage().addCookie(myCookie);

        // Read it back
        Cookie retrieved = driver.manage().getCookieNamed("my_test_cookie");
        System.out.println("Retrieved cookie: " + retrieved.getValue());

        Assert.assertEquals(retrieved.getValue(), "hello_selenium");
    }

    @Test
    public void deleteCookie() {
        driver.get("https://the-internet.herokuapp.com");

        // Add a cookie first
        driver.manage().addCookie(new Cookie("temp_cookie", "temp_value"));
        System.out.println("Added: " + driver.manage().getCookieNamed("temp_cookie").getValue());

        // Delete it by name
        driver.manage().deleteCookieNamed("temp_cookie");

        // Verify it's gone
        Cookie deleted = driver.manage().getCookieNamed("temp_cookie");
        System.out.println("After delete: " + deleted);  // Should print: null

        Assert.assertNull(deleted, "Cookie should be null after deletion");
    }

    @Test
    public void deleteAllCookies() {
        driver.get("https://the-internet.herokuapp.com/login");
        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button.radius")).click();

        System.out.println("Cookies before clear: " + driver.manage().getCookies().size());

        // Delete ALL cookies
        driver.manage().deleteAllCookies();

        System.out.println("Cookies after clear: " + driver.manage().getCookies().size());
        Assert.assertEquals(driver.manage().getCookies().size(), 0);
    }

    // ----------------------------------------------------------
    //  PART 3: USE COOKIES TO BYPASS LOGIN (Real-World Trick)
    // ----------------------------------------------------------

    @Test
    public void bypassLoginWithCookie() {
        // Step 1: Login normally once to get the session cookie
        driver.get("https://the-internet.herokuapp.com/login");
        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button.radius")).click();

        // Step 2: Grab the session cookie
        Cookie sessionCookie = driver.manage().getCookieNamed("rack.session");

        if (sessionCookie == null) {
            System.out.println("Session cookie not found — skipping bypass test");
            return;
        }

        System.out.println("Captured session cookie: " + sessionCookie.getValue().substring(0, 20) + "...");

        // Step 3: Clear everything and navigate away
        driver.manage().deleteAllCookies();
        driver.get("https://the-internet.herokuapp.com");

        // Step 4: Re-inject the cookie BEFORE navigating to the secure page
        driver.manage().addCookie(sessionCookie);

        // Step 5: Navigate directly to the secure area — NO LOGIN FORM
        driver.get("https://the-internet.herokuapp.com/secure");

        // Step 6: Verify we're actually logged in
        WebElement flash = driver.findElement(By.cssSelector(".flash.success"));
        System.out.println("Bypassed login! Message: " + flash.getText());
        Assert.assertTrue(flash.isDisplayed());
    }
}

