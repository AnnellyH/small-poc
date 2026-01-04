package com.automation.config;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.util.HashMap;
import java.util.Map;

public class AppiumCapabilities {
    private static final ConfigurationManager config = ConfigurationManager.getInstance();

    public static MutableCapabilities getIOSCapabilities() {
        MutableCapabilities caps = new MutableCapabilities();
        caps.setCapability("platformName", "iOS");
        Map<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("userName", config.getBrowserStackUsername());
        bstackOptions.put("accessKey", config.getBrowserStackAccessKey());
        bstackOptions.put("deviceName", config.getIOSDeviceName());
        bstackOptions.put("osVersion", config.getIOSPlatformVersion());
        bstackOptions.put("projectName", "iOS Automation POC");
        bstackOptions.put("debug", true);
        bstackOptions.put("networkLogs", true);
        bstackOptions.put("appiumLogs", true);
        bstackOptions.put("video", true);
        bstackOptions.put("consoleLogs", "verbose");
        bstackOptions.put("gpsLocation", config.getIOSInitialLatitude() + "," + config.getIOSInitialLongitude());
        bstackOptions.put("appiumVersion", "2.0.0");
        caps.setCapability("bstack:options", bstackOptions);
        caps.setCapability("appium:automationName", config.getIOSAutomationName());
        String appId = config.getIOSAppId();
        if (appId != null && !appId.trim().isEmpty()) {
            caps.setCapability("appium:app", appId);
        }
        caps.setCapability("appium:bundleId", config.getIOSBundleId());
        caps.setCapability("appium:newCommandTimeout", 300);
        caps.setCapability("appium:noReset", true);
        return caps;
    }

    public static MutableCapabilities getAndroidCapabilities() {
        MutableCapabilities caps = new MutableCapabilities();
        caps.setCapability("platformName", "Android");
        Map<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("userName", config.getBrowserStackUsername());
        bstackOptions.put("accessKey", config.getBrowserStackAccessKey());
        bstackOptions.put("deviceName", config.getAndroidDeviceName());
        bstackOptions.put("osVersion", config.getAndroidPlatformVersion());
        bstackOptions.put("projectName", "Android Automation POC");
        bstackOptions.put("debug", true);
        bstackOptions.put("networkLogs", true);
        bstackOptions.put("appiumLogs", true);
        bstackOptions.put("video", true);
        bstackOptions.put("consoleLogs", "verbose");
        bstackOptions.put("gpsLocation", config.getAndroidInitialLatitude() + "," + config.getAndroidInitialLongitude());
        bstackOptions.put("appiumVersion", "2.0.0");
        caps.setCapability("bstack:options", bstackOptions);
        caps.setCapability("appium:automationName", config.getAndroidAutomationName());
        caps.setCapability("appium:app", config.getAndroidAppId());
        caps.setCapability("appium:appPackage", config.getAndroidAppPackage());
        caps.setCapability("appium:appActivity", config.getAndroidAppActivity());
        caps.setCapability("appium:newCommandTimeout", 300);
        caps.setCapability("appium:noReset", true);
        return caps;
    }
}
