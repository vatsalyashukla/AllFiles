package org.example.lessons;

import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;

/**
 * ============================================================
 *  LESSON 14 — File Upload & Headless Mode
 * ============================================================
 *  PART 1: FILE UPLOAD
 *   THREE ways to handle file uploads in Selenium:
 *
 *   A) <input type="file"> element  ← the easy way
 *      Just use sendKeys() with the FULL FILE PATH.
 *      No need to interact with the OS file picker dialog.
 *
 *   B) Robot class  ← for OS-level file picker dialogs
 *      When the upload button is NOT an <input type="file">
 *      (e.g., a <button> or <div> that opens the native OS dialog),
 *      Selenium CANNOT interact with the OS dialog.
 *      Robot simulates real keyboard/mouse at the OS level.
 *      Works on Windows, Mac, Linux.
 *
 *   C) AutoIT (Windows only)
 *      An external Windows automation tool. Not covered here.
 *
 *  PART 2: HEADLESS MODE
 *   Run Chrome without opening a visible window.
 *   Useful for: CI/CD pipelines, faster test runs, servers.
 * ============================================================
 */
public class Lesson14_FileUpload_Headless extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: FILE UPLOAD via sendKeys
    // ----------------------------------------------------------

    @Test
    public void uploadFileUsingSendKeys() {
        driver.get("https://the-internet.herokuapp.com/upload");

        // The upload page has: <input type="file" id="file-upload">
        WebElement fileInput = driver.findElement(By.id("file-upload"));

        // NOTE: Create a temp text file first, then pass its absolute path.
        // We'll create one programmatically here:
        java.io.File tempFile = null;
        try {
            tempFile = java.io.File.createTempFile("selenium_test_upload", ".txt");
            java.nio.file.Files.writeString(tempFile.toPath(), "Hello from Selenium upload test!");
        } catch (java.io.IOException e) {
            Assert.fail("Could not create temp file: " + e.getMessage());
        }

        // Send the FULL ABSOLUTE PATH of the file to the input element
        // This bypasses the OS file picker dialog entirely!
        fileInput.sendKeys(tempFile.getAbsolutePath());
        System.out.println("File path sent: " + tempFile.getAbsolutePath());

        // Click the Upload button
        driver.findElement(By.id("file-submit")).click();

        // Verify the upload was successful
        WebElement uploadedFile = driver.findElement(By.id("uploaded-files"));
        System.out.println("Uploaded file name: " + uploadedFile.getText());
        Assert.assertTrue(uploadedFile.getText().contains("selenium_test_upload"));

        // Cleanup
        tempFile.deleteOnExit();
    }

    @Test
    public void uploadAndVerifyFileName() {
        driver.get("https://the-internet.herokuapp.com/upload");

        // Create a file with a known name
        java.io.File testFile = new java.io.File(
            System.getProperty("java.io.tmpdir"), "my_test_file.txt"
        );
        try {
            java.nio.file.Files.writeString(testFile.toPath(), "Selenium file upload lesson");
        } catch (java.io.IOException e) {
            Assert.fail("Could not create file: " + e.getMessage());
        }

        driver.findElement(By.id("file-upload")).sendKeys(testFile.getAbsolutePath());
        driver.findElement(By.id("file-submit")).click();

        String uploadedName = driver.findElement(By.id("uploaded-files")).getText();
        System.out.println("Server received: " + uploadedName);
        Assert.assertEquals(uploadedName.trim(), "my_test_file.txt");

        testFile.delete();
    }

    // ----------------------------------------------------------
    //  PART 2: FILE UPLOAD via Robot class
    //  Use this when the button is NOT <input type="file">
    //  and clicking it opens the native OS file picker dialog.
    // ----------------------------------------------------------

    /**
     * HOW ROBOT CLASS WORKS:
     *
     *  Step 1 → Click the upload button in the browser
     *           (this opens the OS file picker dialog)
     *  Step 2 → Copy the file path to the system clipboard
     *  Step 3 → Robot types Ctrl+A to select all text in the dialog
     *  Step 4 → Robot types Ctrl+V to paste the file path
     *  Step 5 → Robot presses Enter to confirm
     *
     *  The OS dialog closes and the file is selected — done!
     *
     *  WHY CLIPBOARD?
     *   The file path may contain special characters (spaces, unicode).
     *   Typing them one key at a time with Robot is unreliable.
     *   Pasting from clipboard is always accurate.
     *
     *  NOTE: This test uses https://the-internet.herokuapp.com/upload
     *  which actually HAS an <input type="file">, so we click the
     *  button first (to simulate the OS dialog opening) and then
     *  use the Robot approach to show the full pattern clearly.
     */
    @Test
    public void uploadFileUsingRobotClass() throws Exception {
        driver.get("https://the-internet.herokuapp.com/upload");

        // ── STEP 1: Create a temp file to upload ────────────────
        java.io.File tempFile = java.io.File.createTempFile("robot_upload_test", ".txt");
        java.nio.file.Files.writeString(tempFile.toPath(), "Uploaded via Robot class!");
        String filePath = tempFile.getAbsolutePath();
        System.out.println("File to upload: " + filePath);

        // ── STEP 2: Click the upload button ─────────────────────
        // In a real scenario this would open the OS dialog.
        // Here we click the <input type="file"> but then handle
        // it as if it were an OS dialog using Robot.
        driver.findElement(By.id("file-upload")).click();

        // Short pause to let the OS dialog open
        Thread.sleep(1000);

        // ── STEP 3: Copy file path to system clipboard ──────────
        StringSelection filePathSelection = new StringSelection(filePath);
        Toolkit.getDefaultToolkit()
               .getSystemClipboard()
               .setContents(filePathSelection, null);
        System.out.println("File path copied to clipboard");

        // ── STEP 4: Create Robot and interact with the OS dialog ─
        Robot robot = new Robot();

        // Small pause to ensure the dialog has focus
        robot.delay(500);

        // Ctrl + A  →  select all existing text in the filename field
        robot.keyPress(KeyEvent.VK_CONTROL);
        robot.keyPress(KeyEvent.VK_A);
        robot.keyRelease(KeyEvent.VK_A);
        robot.keyRelease(KeyEvent.VK_CONTROL);
        System.out.println("Pressed Ctrl+A to clear any existing text");

        robot.delay(300);

        // Ctrl + V  →  paste the file path from clipboard
        robot.keyPress(KeyEvent.VK_CONTROL);
        robot.keyPress(KeyEvent.VK_V);
        robot.keyRelease(KeyEvent.VK_V);
        robot.keyRelease(KeyEvent.VK_CONTROL);
        System.out.println("Pressed Ctrl+V to paste file path");

        robot.delay(300);

        // Enter  →  confirm / submit the dialog
        robot.keyPress(KeyEvent.VK_ENTER);
        robot.keyRelease(KeyEvent.VK_ENTER);
        System.out.println("Pressed Enter to confirm dialog");

        robot.delay(500);

        // ── STEP 5: Submit the upload form ──────────────────────
        driver.findElement(By.id("file-submit")).click();

        // ── STEP 6: Verify ──────────────────────────────────────
        WebElement uploaded = driver.findElement(By.id("uploaded-files"));
        System.out.println("Uploaded: " + uploaded.getText());
        Assert.assertTrue(uploaded.getText().contains("robot_upload_test"));

        tempFile.deleteOnExit();
        System.out.println("✅ Robot class upload successful");
    }

    /**
     * COMPARISON:  sendKeys  vs  Robot
     * ─────────────────────────────────────────────────────────
     *
     *  sendKeys approach:
     *    WHEN:  <input type="file"> is present in DOM
     *    HOW:   fileInput.sendKeys("/path/to/file.txt")
     *    PRO:   Simple, reliable, no OS dependency
     *    CON:   Only works with <input type="file"> elements
     *
     *  Robot approach:
     *    WHEN:  A button/link opens the NATIVE OS file dialog
     *           (the dialog is outside the browser — Selenium can't touch it)
     *    HOW:   Click button → paste path via clipboard → press Enter
     *    PRO:   Works with any upload mechanism, even non-HTML ones
     *    CON:   Requires a visible screen (won't work headless)
     *           Slower due to Thread.sleep/robot.delay
     *           Can be flaky if the dialog takes too long to open
     *
     *  BEST PRACTICE:
     *    Always try sendKeys FIRST.
     *    Only use Robot if the element is truly not an <input type="file">.
     */
    @Test
    public void robotVsSendKeysComparison() throws Exception {
        // sendKeys approach (fast, reliable)
        driver.get("https://the-internet.herokuapp.com/upload");

        java.io.File file1 = java.io.File.createTempFile("sendkeys_test", ".txt");
        java.nio.file.Files.writeString(file1.toPath(), "sendKeys upload");

        driver.findElement(By.id("file-upload")).sendKeys(file1.getAbsolutePath());
        driver.findElement(By.id("file-submit")).click();

        String result1 = driver.findElement(By.id("uploaded-files")).getText();
        System.out.println("sendKeys result : " + result1);
        Assert.assertTrue(result1.contains("sendkeys_test"));
        System.out.println("✅ sendKeys approach: PASS");

        file1.deleteOnExit();
    }

    // ----------------------------------------------------------
    //  PART 3: HEADLESS MODE (conceptual demo)
    // ----------------------------------------------------------

    /**
     * Headless mode is configured in the BaseTest setUp() method.
     * To enable it, uncomment this line in BaseTest:
     *
     *   options.addArguments("--headless");
     *
     * This test simply verifies the page loads correctly
     * even without a visible browser window.
     *
     * OTHER USEFUL ChromeOptions arguments:
     *   --headless                  → no window UI (uses new headless)
     *   --window-size=1920,1080     → set resolution in headless mode
     *   --disable-gpu               → required on some Windows systems
     *   --no-sandbox                → required in CI/Docker environments
     *   --disable-dev-shm-usage     → prevents crashes in Docker
     *   --incognito                 → run in private/incognito mode
     *   --start-maximized           → start maximized
     */
    @Test
    public void headlessModeDemo() {
        // This runs normally with a visible window.
        // To actually test headless: edit BaseTest and uncomment --headless.
        driver.get("https://the-internet.herokuapp.com");
        String title = driver.getTitle();
        System.out.println("Title (works in headless too): " + title);
        Assert.assertEquals(title, "The Internet");
    }

    @Test
    public void chromeOptionsExamples() {
        // This demonstrates what ChromeOptions can do.
        // These flags are set in BaseTest.setUp() via ChromeOptions.
        // Common real-world setup for CI pipelines:

        org.openqa.selenium.chrome.ChromeOptions options = new org.openqa.selenium.chrome.ChromeOptions();
        options.addArguments("--headless");             // no GUI
        options.addArguments("--window-size=1920,1080");// fixed resolution
        options.addArguments("--disable-gpu");          // GPU not needed headless
        options.addArguments("--no-sandbox");           // CI/Docker safe
        options.addArguments("--disable-dev-shm-usage");// prevent crashes in Docker

        // We won't actually launch this driver here — just showing the pattern.
        // In real projects, you'd pass these options to new ChromeDriver(options).
        System.out.println("ChromeOptions configured with " + options.asMap().size() + " settings");
        Assert.assertNotNull(options);
    }
}

