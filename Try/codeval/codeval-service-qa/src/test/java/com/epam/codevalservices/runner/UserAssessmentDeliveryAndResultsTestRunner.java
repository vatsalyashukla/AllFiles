package com.epam.codevalservices.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features/api/user-assessment-delivery-and-results/",
        glue = {"com.epam.codevalservices.stepdefs", "com.epam.codevalservices.hooks"},
        tags = "@UserAssessmentDeliveryAndResults",
        plugin = {
                "pretty",
                "html:test-output/cucumber-reports/user-assessment-delivery-and-results/cucumber-report.html",
                "json:test-output/cucumber-reports/user-assessment-delivery-and-results/cucumber-report.json"
        }
)
public class UserAssessmentDeliveryAndResultsTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}

