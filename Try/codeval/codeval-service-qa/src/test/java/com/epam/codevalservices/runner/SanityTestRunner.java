package com.epam.codevalservices.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features/",
        glue = {"com.epam.codevalservices.stepdefs", "com.epam.codevalservices.hooks"},
        tags = "@sanity",
        plugin = {
                "pretty",
                "html:test-output/cucumber-reports/sanity/cucumber-report.html",
                "json:test-output/cucumber-reports/sanity/cucumber-report.json"
        }
)
public class SanityTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}

