package com.automation.pages.ios;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

public class IOSNotificationPage extends IOSBasePage {

    @iOSXCUITFindBy(xpath = "//XCUIElementTypeStaticText[contains(@name, 'entered') or contains(@value, 'entered')]")
    private WebElement entryNotification;

    @iOSXCUITFindBy(xpath = "//XCUIElementTypeStaticText[contains(@name, 'kid out of geofence') or contains(@value, 'kid out of geofence')]")
    private WebElement kidOutNotification;

    public IOSNotificationPage(AppiumDriver driver) {
        super(driver);
    }

    public boolean isGeofenceEntryNotificationDisplayed() {
        try {
            waitFor(3000);
            return entryNotification.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isKidOutOfGeofenceNotificationDisplayed() {
        try {
            waitFor(3000);
            return kidOutNotification.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getNotificationMessage() {
        try {
            return entryNotification.getText();
        } catch (Exception e) {
            return "";
        }
    }
}
