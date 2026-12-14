package com.example.mobile.runner;

import com.example.mobile.support.RetryAnalyzer;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import io.cucumber.testng.FeatureWrapper;
import io.cucumber.testng.PickleWrapper;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Connects Cucumber feature files to TestNG and configures result reports.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.example.mobile.steps", "com.example.mobile.support"},
        plugin = {
                "pretty",
                "html:evidence/cucumber-report.html",
                "json:evidence/cucumber-report.json"
        },
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios(ITestContext context) {
        return super.scenarios(context);
    }

    @Override
    @Test(dataProvider = "scenarios", retryAnalyzer = RetryAnalyzer.class)
    public void runScenario(PickleWrapper pickleWrapper, FeatureWrapper featureWrapper) {
        super.runScenario(pickleWrapper, featureWrapper);
        RetryAnalyzer.clear(pickleWrapper.getPickle().getName());
    }
}
