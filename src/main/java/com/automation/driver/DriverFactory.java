package com.automation.driver;

import com.automation.config.AppiumCapabilities;
import com.automation.config.BrowserStackConfig;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.Capabilities;

import java.time.Duration;

public class DriverFactory {
    public AppiumDriver getDriver(String platform) {
        BrowserStackConfig.validateConfiguration();
        AppiumDriver driver;
        Capabilities caps;
        switch (platform.toLowerCase()) {
            case "ios":
                caps = AppiumCapabilities.getIOSCapabilities();
                driver = new IOSDriver(BrowserStackConfig.getBrowserStackUrl(), caps);
                System.out.println("iOS driver created successfully");
                break;
            case "android":
                caps = AppiumCapabilities.getAndroidCapabilities();
                driver = new AndroidDriver(BrowserStackConfig.getBrowserStackUrl(), caps);
                System.out.println("Android driver created successfully");
                break;
            default:
                throw new IllegalArgumentException("Invalid platform: " + platform + ". Supported platforms: iOS, Android");
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        return driver;
    }
}
