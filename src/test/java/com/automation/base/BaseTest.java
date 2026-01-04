package com.automation.base;

import com.automation.config.ConfigurationManager;
import io.qameta.allure.Allure;
import org.testng.ITestResult;
import org.testng.annotations.*;

@Listeners(com.automation.listeners.TestListener.class)
public abstract class BaseTest {
    protected ConfigurationManager config;

    @BeforeSuite
    public void beforeSuite() {
        config = ConfigurationManager.getInstance();
        Allure.epic("Mobile Automation POC");
        System.out.println("=== Test Suite Starting ===");
        System.out.println("Environment: " + config.getEnvironment());
    }

    @AfterSuite
    public void afterSuite() {
        System.out.println(" - - - Test Suite Completed - - - ");
    }

    @BeforeMethod
    public void beforeMethod() {
        System.out.println("- - - Test Method Starting - - -");
    }

    @AfterMethod
    public void afterMethod(ITestResult result) {
        if (result.getStatus() == ITestResult.SUCCESS) {
            System.out.println("Test PASSED: " + result.getName());
        } else if (result.getStatus() == ITestResult.FAILURE) {
            System.out.println("Test FAILED: " + result.getName());
            if (result.getThrowable() != null) {
                System.out.println("Error: " + result.getThrowable().getMessage());
            }
        } else if (result.getStatus() == ITestResult.SKIP) {
            System.out.println("Test SKIPPED: " + result.getName());
        }
        System.out.println("- - - Test Method Completed - - -\n");
    }
}
