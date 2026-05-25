package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.apache.commons.io.FileUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * ============================================================
 *  LESSON 8 — Tables & Screenshots
 * ============================================================
 *  Topics covered:
 *   1. Reading HTML tables  → rows, columns, cell data
 *   2. Searching in a table → find a specific row
 *   3. Screenshots          → capture full-page screenshot on failure
 *
 *  NOTE: For screenshots, add this to pom.xml dependencies:
 *   <dependency>
 *       <groupId>commons-io</groupId>
 *       <artifactId>commons-io</artifactId>
 *       <version>2.15.1</version>
 *   </dependency>
 * ============================================================
 */
public class Lesson08_Tables_Screenshots extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: HTML TABLES
    // ----------------------------------------------------------

    @Test
    public void readTableData() {
        driver.get("https://the-internet.herokuapp.com/tables");

        // Find all rows in the table body (tbody > tr)
        List<WebElement> rows = driver.findElements(By.cssSelector("#table1 tbody tr"));
        System.out.println("Total rows: " + rows.size());

        // Iterate over each row
        for (WebElement row : rows) {
            // Get all cells (td) in the current row
            List<WebElement> cells = row.findElements(By.tagName("td"));

            // Print each cell's text separated by " | "
            for (WebElement cell : cells) {
                System.out.print(cell.getText() + " | ");
            }
            System.out.println(); // New line after each row
        }
    }

    @Test
    public void readSpecificCell() {
        driver.get("https://the-internet.herokuapp.com/tables");

        // Get the text of row 1, column 1 (1-based index using nth-child)
        // nth-child is 1-indexed; td at position 1 = Last Name
        String lastName = driver.findElement(
            By.cssSelector("#table1 tbody tr:nth-child(1) td:nth-child(1)")
        ).getText();

        System.out.println("Row 1, Col 1: " + lastName);
        Assert.assertEquals(lastName, "Smith");
    }

    @Test
    public void findRowByValue() {
        driver.get("https://the-internet.herokuapp.com/tables");

        List<WebElement> rows = driver.findElements(By.cssSelector("#table1 tbody tr"));

        for (WebElement row : rows) {
            String rowText = row.getText();

            // Find the row that belongs to "John Smith"
            if (rowText.contains("John") && rowText.contains("Smith")) {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                String email = cells.get(2).getText(); // 3rd column = Email (0-indexed)
                System.out.println("John Smith's email: " + email);
                Assert.assertEquals(email, "jsmith@wisc.edu");
                break;
            }
        }
    }

    @Test
    public void getTableHeaders() {
        driver.get("https://the-internet.herokuapp.com/tables");

        // Get all column header names
        List<WebElement> headers = driver.findElements(By.cssSelector("#table1 thead th"));

        System.out.println("Table columns:");
        for (WebElement header : headers) {
            System.out.println("  - " + header.getText());
        }

        Assert.assertEquals(headers.size(), 6); // Last Name, First Name, Email, Due, Website, Action
    }

    // ----------------------------------------------------------
    //  PART 2: SCREENSHOTS
    // ----------------------------------------------------------

    @Test
    public void takeScreenshot() throws IOException {
        driver.get("https://the-internet.herokuapp.com/tables");

        // Cast driver to TakesScreenshot interface
        TakesScreenshot camera = (TakesScreenshot) driver;

        // Capture the screenshot as a File
        File screenshot = camera.getScreenshotAs(OutputType.FILE);

        // Define where to save it
        File destination = new File("screenshots/table_screenshot.png");
        destination.getParentFile().mkdirs(); // Create the folder if it doesn't exist

        // Copy the temp file to the destination
        FileUtils.copyFile(screenshot, destination);
        System.out.println("Screenshot saved to: " + destination.getAbsolutePath());

        Assert.assertTrue(destination.exists(), "Screenshot file should exist");
    }

    @Test
    public void takeScreenshotAsBase64() {
        driver.get("https://www.google.com");

        TakesScreenshot camera = (TakesScreenshot) driver;

        // Get screenshot as a Base64 encoded String (useful for embedding in reports)
        String base64Screenshot = camera.getScreenshotAs(OutputType.BASE64);

        System.out.println("Base64 length: " + base64Screenshot.length());
        Assert.assertNotNull(base64Screenshot);
        Assert.assertTrue(base64Screenshot.length() > 0);
    }
}

