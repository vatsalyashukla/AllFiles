# 🏆 Selenium Automation Challenge
## Build a Complete Framework from Scratch

---

## 🎯 Target Website
**https://www.saucedemo.com** — a real practice e-commerce site built for automation practice.

Credentials available:
| Username             | Password       | Behaviour            |
|----------------------|----------------|----------------------|
| `standard_user`      | `secret_sauce` | Normal user          |
| `locked_out_user`    | `secret_sauce` | Gets locked out      |
| `problem_user`       | `secret_sauce` | Images are broken    |
| `performance_glitch_user` | `secret_sauce` | Slow load times |

---

## 📋 Your Tasks

### ✅ Task 1 — Page Objects (Lesson 9)
Create Page Object classes for each page:
- `LoginPage`      → login form
- `InventoryPage`  → product listing page (after login)
- `CartPage`       → shopping cart
- `CheckoutPage`   → checkout form
- `OrderConfirmPage` → order confirmation

Each class must have:
- All locators as private `By` fields
- Methods for every user action on that page
- No `By.*` locators in test classes

---

### ✅ Task 2 — Test Suite (Lessons 3, 4, 10)
Write tests covering:

**Login Tests** (`LoginTests.java`)
- [ ] Successful login with `standard_user`
- [ ] `locked_out_user` shows correct error message
- [ ] Empty username shows error
- [ ] Empty password shows error
- [ ] Login with all 4 valid users using `@DataProvider`

**Inventory Tests** (`InventoryTests.java`)
- [ ] Page title is "Swag Labs"
- [ ] 6 products are displayed
- [ ] Products can be sorted (A→Z, Z→A, Price Low→High, Price High→Low)
- [ ] Verify product names are actually sorted after selecting each sort option

**Cart Tests** (`CartTests.java`)
- [ ] Add a product → cart badge shows "1"
- [ ] Add 3 products → cart badge shows "3"
- [ ] Remove a product from cart → badge updates
- [ ] Cart persists after navigating away and back

**Checkout Tests** (`CheckoutTests.java`)
- [ ] Complete full checkout flow end-to-end
- [ ] Leaving First Name blank shows error
- [ ] Leaving Last Name blank shows error
- [ ] Leaving Zip blank shows error
- [ ] Successful order shows "Thank you for your order!"

---

### ✅ Task 3 — Waits & Reliability (Lessons 4, 12, 13)
- Use **Explicit Waits** (not Thread.sleep!) wherever elements load dynamically
- Handle any **StaleElementReferenceException** that arises during sorting
- Your tests must pass 3 runs in a row without flakiness

---

### ✅ Task 4 — Listener + Retry + Reports (Lessons 16, 17)
- Attach `TestListener` to all test classes
- Add `RetryAnalyzer` to flaky-prone tests
- Generate an **ExtentReports** HTML report after each run
- Screenshots must be embedded in the report for ALL failures

---

### ✅ Task 5 — TestNG XML Suite (Lessons 10, 18, 19)
Create `testng-saucedemo.xml` with:
- A **smoke** group: login + 6 products visible + successful checkout
- A **regression** group: everything else
- Run smoke tests in **parallel** with `thread-count=2`
- Run Command: `mvn test -DsuiteXmlFile=testng-saucedemo.xml -Dgroups=smoke`

---

### ✅ Task 6 (Bonus) — Cross-Browser (Lesson 18)
- Run the smoke suite on **Chrome AND Firefox** simultaneously
- Both must produce their own ExtentReports HTML files

---

## 📁 Expected Project Structure
```
src/test/java/org/example/
├── base/
│   └── BaseTest.java            ← thread-safe (ThreadLocal driver)
├── pages/
│   ├── LoginPage.java
│   ├── InventoryPage.java
│   ├── CartPage.java
│   ├── CheckoutPage.java
│   └── OrderConfirmPage.java
├── tests/
│   ├── LoginTests.java
│   ├── InventoryTests.java
│   ├── CartTests.java
│   └── CheckoutTests.java
├── listeners/
│   ├── TestListener.java
│   └── RetryAnalyzer.java
└── reports/
    └── ExtentReportManager.java  ← centralised report setup
testng-saucedemo.xml
```

---

## ✅ Definition of Done
Your challenge is complete when:
- [ ] All tests pass with `mvn test -DsuiteXmlFile=testng-saucedemo.xml`
- [ ] `target/extent-report/TestReport.html` is generated with screenshots
- [ ] No `Thread.sleep()` anywhere — only proper Selenium waits
- [ ] No `By.*` locators inside test classes — only in Page Objects
- [ ] Tests are independent (no test depends on another test's state)

---

## 🔗 What to Learn Next (Beyond Selenium)

| Topic | Tool | Why |
|-------|------|-----|
| CI/CD Pipeline | GitHub Actions / Jenkins | Auto-run tests on every code push |
| Selenium Grid | Docker + Selenium Grid 4 | Run tests on 10 browsers at once on remote machines |
| BDD Framework | Cucumber + Gherkin | Write tests in plain English (`Given / When / Then`) |
| Mobile Testing | Appium | Selenium for Android & iOS apps |
| Performance | JMeter / Gatling | Load-test your APIs and UIs |
| Cloud Testing | BrowserStack / Sauce Labs | Real device/browser cloud for cross-browser |

---

> 💡 **Tip:** Attempt the challenge WITHOUT looking at the lesson files.
> Use them only as reference if you get stuck.
> That's how real automation engineers work.

