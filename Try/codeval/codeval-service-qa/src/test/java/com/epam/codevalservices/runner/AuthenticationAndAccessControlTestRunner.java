package com.epam.codevalservices.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features/api/authentication-and-access-control/",
        glue = {"com.epam.codevalservices.stepdefs", "com.epam.codevalservices.hooks"},
        tags = "@AuthenticationAndAccessControl",
        plugin = {
                "pretty",
                "html:test-output/cucumber-reports/authentication-and-access-control/cucumber-report.html",
                "json:test-output/cucumber-reports/authentication-and-access-control/cucumber-report.json"
        }
)
public class AuthenticationAndAccessControlTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}

