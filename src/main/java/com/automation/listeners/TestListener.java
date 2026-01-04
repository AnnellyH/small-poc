package com.automation.listeners;

import com.automation.integration.ConfluenceIntegration;
import com.automation.integration.JiraIntegration;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

public class TestListener implements ITestListener {

    private final JiraIntegration jiraIntegration;
    private final ConfluenceIntegration confluenceIntegration;

    public TestListener() {
        this.jiraIntegration = new JiraIntegration();
        this.confluenceIntegration = new ConfluenceIntegration();
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("Starting test: " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("Test passed: " + result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("Test failed: " + result.getName());
        System.out.println("Failure reason: " + result.getThrowable().getMessage());

        // Screenshot when test fail
        Object testClass = result.getInstance();
        AppiumDriver driver = getDriverFromTestClass(testClass);

        if (driver != null) {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            saveScreenshot(screenshot);
            Allure.addAttachment("Failed Screenshot", "image/png",
                    new ByteArrayInputStream(screenshot), "png");
        }

        // Create Jira defect
        try {
            String testName = result.getMethod().getMethodName();
            String errorMessage = result.getThrowable().getMessage();
            String stackTrace = getStackTrace(result.getThrowable());

            String issueKey = jiraIntegration.createDefect(testName, errorMessage, stackTrace);

            if (issueKey != null) {
                System.out.println("Created Jira defect: " + issueKey);
            } else {
                System.out.println("Jira integration not configured or failed. Set JIRA_HOST, JIRA_EMAIL, JIRA_API_TOKEN to enable.");
            }
        } catch (Exception e) {
            System.err.println("Failed to create Jira defect: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("Test skipped: " + result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        int totalTests = context.getAllTestMethods().length;
        int passedTests = context.getPassedTests().size();
        int failedTests = context.getFailedTests().size();
        int skippedTests = context.getSkippedTests().size();

        System.out.println("\n=== Test Execution Summary ===");
        System.out.println("Total tests: " + totalTests);
        System.out.println("Passed: " + passedTests);
        System.out.println("Failed: " + failedTests);
        System.out.println("Skipped: " + skippedTests);
        System.out.println("=== Test Suite Completed ===");

        // Doc test result in Confluence
        try {
            String pageTitle = "Test Execution Results - " + context.getSuite().getName();
            String pageContent = confluenceIntegration.generateTestResultsHtml(
                    totalTests, passedTests, failedTests, skippedTests);

            String pageUrl = confluenceIntegration.createOrUpdatePage(pageTitle, pageContent);

            if (pageUrl != null) {
                System.out.println("Test results documented in Confluence: " + pageUrl);
            } else {
                System.out.println("Confluence integration not configured. Set CONFLUENCE_HOST, CONFLUENCE_EMAIL, CONFLUENCE_API_TOKEN to enable.");
            }
        } catch (Exception e) {
            System.err.println("Failed to document results in Confluence: " + e.getMessage());
        }
    }

    @Attachment(value = "Screenshot", type = "image/png")
    public byte[] saveScreenshot(byte[] screenshot) {
        return screenshot;
    }

    private AppiumDriver getDriverFromTestClass(Object testClass) {
        try {
            return (AppiumDriver) testClass.getClass()
                    .getSuperclass()
                    .getDeclaredField("driver")
                    .get(testClass);
        } catch (Exception e) {
            return null;
        }
    }

    private String getStackTrace(Throwable throwable) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        return sw.toString();
    }
}
