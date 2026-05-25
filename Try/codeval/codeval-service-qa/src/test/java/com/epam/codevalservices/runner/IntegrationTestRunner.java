package com.epam.codevalservices.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features/",
        glue = {"com.epam.codevalservices.stepdefs", "com.epam.codevalservices.hooks"},
        tags = "@integration",
        plugin = {
                "pretty",
                "html:test-output/cucumber-reports/integration/cucumber-report.html",
                "json:test-output/cucumber-reports/integration/cucumber-report.json"
        }
)
public class IntegrationTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}

