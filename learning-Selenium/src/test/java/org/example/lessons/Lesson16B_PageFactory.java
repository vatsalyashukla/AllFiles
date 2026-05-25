package org.example.lessons;

import org.example.base.BaseTest;
import org.example.pages.pagefactory.HomePagePF;
import org.example.pages.pagefactory.LoginPagePF;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * ============================================================
 *  LESSON 16B — PageFactory
 * ============================================================
 *  WHAT IS PAGEFACTORY?
 *   PageFactory is a built-in Selenium class that extends the
 *   Page Object Model by letting you declare WebElements
 *   using ANNOTATIONS instead of By locators.
 *
 *  REGULAR POM (Lesson 9):
 *   private final By usernameField = By.id("username");
 *   driver.findElement(usernameField).sendKeys("tom");
 *
 *  PAGEFACTORY POM (this lesson):
 *   @FindBy(id = "username")
 *   private WebElement usernameField;
 *   usernameField.sendKeys("tom");   ← cleaner!
 *
 *  KEY ANNOTATIONS (all in LoginPagePF.java):
 *   @FindBy(id/name/css/xpath/linkText/...)  → single element
 *   @FindBy on a List<WebElement>            → multiple elements
 *   @FindBys({ @FindBy, @FindBy })           → AND condition
 *   @FindAll({ @FindBy, @FindBy })           → OR  condition
 *   @CacheLookup                             → cache after first find
 *
 *  MANDATORY:
 *   PageFactory.initElements(driver, this) in the constructor.
 *   Without it, all @FindBy fields are null.
 *
 *  PAGEFACTORY vs REGULAR POM — when to use which:
 *  ┌─────────────────┬──────────────────┬──────────────────┐
 *  │ Feature         │ Regular POM      │ PageFactory      │
 *  ├─────────────────┼──────────────────┼──────────────────┤
 *  │ Syntax          │ By.id(...)       │ @FindBy(id=...)  │
 *  │ findElement()   │ explicit         │ hidden (proxy)   │
 *  │ List support    │ findElements()   │ List<WebElement> │
 *  │ Stale handling  │ manual re-find   │ lazy proxy helps │
 *  │ @CacheLookup    │ not available    │ available        │
 *  │ Popular in jobs │ ✅ very common    │ ✅ common         │
 *  └─────────────────┴──────────────────┴──────────────────┘
 *
 *  See page classes in: pages/pagefactory/
 * ============================================================
 */
public class Lesson16B_PageFactory extends BaseTest {

    // ----------------------------------------------------------
    //  PART 1: Basic @FindBy usage
    // ----------------------------------------------------------

    @Test
    public void pf_SuccessfulLogin() {
        LoginPagePF loginPage = new LoginPagePF(driver);
        loginPage.open();

        // Completely identical API to regular POM from the test's perspective
        loginPage.loginAs("tomsmith", "SuperSecretPassword!");

        Assert.assertTrue(loginPage.isSuccessMessageDisplayed());
        System.out.println("Success: " + loginPage.getSuccessMessage().trim());
    }

    @Test
    public void pf_FailedLogin() {
        LoginPagePF loginPage = new LoginPagePF(driver);
        loginPage.open();

        loginPage.loginAs("baduser", "badpassword");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed());
        System.out.println("Error: " + loginPage.getErrorMessage().trim());
    }

    @Test
    public void pf_FindByXPathAndCss() {
        LoginPagePF loginPage = new LoginPagePF(driver);
        loginPage.open();

        // pageHeading is found via @FindBy(xpath = "//h2")
        String heading = loginPage.getHeadingText();
        System.out.println("Page heading (@FindBy xpath): " + heading);
        Assert.assertFalse(heading.isEmpty(), "Heading should not be empty");
    }

    // ----------------------------------------------------------
    //  PART 2: @FindBy on List<WebElement>
    // ----------------------------------------------------------

    @Test
    public void pf_FindByOnList() {
        HomePagePF homePage = new HomePagePF(driver);
        homePage.open();

        // featureLinks is List<WebElement> annotated with @FindBy(css="ul li a")
        // PageFactory returns ALL matching elements into the list
        int count = homePage.getFeatureLinkCount();
        System.out.println("Feature links found (@FindBy on List): " + count);
        Assert.assertTrue(count > 0, "Should find at least one feature link");

        // Print all feature link texts
        homePage.getFeatureLinks().forEach(link ->
            System.out.println("  - " + link.getText())
        );
    }

    @Test
    public void pf_ClickFeatureLinkFromList() {
        HomePagePF homePage = new HomePagePF(driver);
        homePage.open();

        // Click "Form Authentication" from the feature links list
        homePage.clickFeatureLink("Form Authentication");

        // Should navigate to login page
        Assert.assertTrue(driver.getCurrentUrl().contains("login"),
            "Should navigate to login page");
        System.out.println("Navigated to: " + driver.getCurrentUrl());
    }

    // ----------------------------------------------------------
    //  PART 3: @FindBys (AND) vs @FindAll (OR)
    // ----------------------------------------------------------

    @Test
    public void pf_FindBysAndCondition() {
        LoginPagePF loginPage = new LoginPagePF(driver);
        loginPage.open();

        // @FindBys: element must match BOTH criteria
        // (tagName=input AND id=username)
        boolean found = loginPage.isUsernameFoundViaFindBys();
        System.out.println("@FindBys (AND) found username: " + found);
        Assert.assertTrue(found, "@FindBys should find the username field");
    }

    @Test
    public void pf_FindAllOrCondition() {
        LoginPagePF loginPage = new LoginPagePF(driver);
        loginPage.open();

        // @FindAll: elements matching id=username OR id=password
        // Returns 2 elements (one for each match)
        int count = loginPage.getInputFieldCount();
        System.out.println("@FindAll (OR) found " + count + " element(s)");
        Assert.assertEquals(count, 2, "Should find both username and password fields");
    }

    // ----------------------------------------------------------
    //  PART 4: @CacheLookup demonstration
    // ----------------------------------------------------------

    @Test
    public void pf_CacheLookupVsNormal() {
        LoginPagePF loginPage = new LoginPagePF(driver);
        loginPage.open();

        // Without @CacheLookup: each click() call triggers driver.findElement()
        // With    @CacheLookup: element is found once and cached
        // For static elements (never re-rendered), @CacheLookup is faster.

        // Click the button found via @CacheLookup (without filling fields)
        // The page will show an error, but the button was clicked — proving it works.
        loginPage.clickLogin();

        // Page reloads with error — the CACHED button reference would now be stale!
        // This is WHY you should NOT use @CacheLookup on elements that get
        // re-rendered or if the page navigates away and back.

        System.out.println("@CacheLookup lesson: safe ONLY for truly static elements");
        System.out.println("After page reload, cached element is STALE → avoid on dynamic pages");
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
            "Error should show after empty login attempt");
    }

    // ----------------------------------------------------------
    //  PART 5: Side-by-side comparison with regular POM
    // ----------------------------------------------------------

    @Test
    public void comparison_RegularPomVsPageFactory() {
        // ── REGULAR POM (Lesson 9) ──────────────────────────────
        org.example.pages.LoginPage regularPom = new org.example.pages.LoginPage(driver);
        regularPom.open();
        regularPom.loginAs("tomsmith", "SuperSecretPassword!");
        boolean regularSuccess = new org.example.pages.SecureAreaPage(driver)
            .isSuccessMessageDisplayed();
        System.out.println("Regular POM login success: " + regularSuccess);

        // Navigate back for second test
        driver.navigate().back();

        // ── PAGEFACTORY POM ─────────────────────────────────────
        LoginPagePF pfPom = new LoginPagePF(driver);
        // NOTE: no need to call open() again — already on the login page after back()
        pfPom.loginAs("tomsmith", "SuperSecretPassword!");
        boolean pfSuccess = pfPom.isSuccessMessageDisplayed();
        System.out.println("PageFactory POM login success: " + pfSuccess);

        Assert.assertTrue(regularSuccess, "Regular POM should succeed");
        Assert.assertTrue(pfSuccess,      "PageFactory POM should succeed");
        System.out.println("✅ Both approaches produce identical results!");
    }
}

