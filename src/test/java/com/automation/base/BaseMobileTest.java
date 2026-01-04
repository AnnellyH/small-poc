package com.automation.base;

import com.automation.driver.DriverFactory;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.OutputType;
import org.testng.annotations.*;

public abstract class BaseMobileTest extends BaseTest {
    protected AppiumDriver driver;
    protected DriverFactory driverFactory;

    @BeforeMethod
    @Parameters({"platformName"})
    @Step("Setting up {platformName} driver")
    public void setUp(@Optional("iOS") String platformName) {
        super.beforeMethod();
         driverFactory = new DriverFactory();
        driver = driverFactory.getDriver(platformName);

    }

    @AfterMethod
    @Step("Tearing down driver")
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    protected byte[] takeScreenshot() {
        if (driver != null) {
            return driver.getScreenshotAs(OutputType.BYTES);
        }
        return new byte[0];
    }
}
