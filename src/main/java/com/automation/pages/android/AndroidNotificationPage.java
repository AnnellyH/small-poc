package com.automation.pages.android;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

public class AndroidNotificationPage extends AndroidBasePage {

    @AndroidFindBy(xpath = "//*[contains(@text, 'GEOFENCE_TRANSITION_ENTER') or contains(@text, 'entered')]")
    private WebElement entryNotification;

    @AndroidFindBy(xpath = "//*[contains(@text, 'GEOFENCE_TRANSITION_EXIT') or contains(@text, 'exit')]")
    private WebElement exitNotification;

    public AndroidNotificationPage(AppiumDriver driver) {
        super(driver);
    }

    public boolean isGeofenceEntryNotificationDisplayed() {
        openNotificationTray();
        waitFor(3000);
        try {
            return entryNotification.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isKidOutOfGeofenceNotificationDisplayed() {
        return isGeofenceExitNotificationDisplayed();
    }

    private boolean isGeofenceExitNotificationDisplayed() {
        openNotificationTray();
        waitFor(3000);
        try {
            return exitNotification.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    private void openNotificationTray() {
        try {
            driver.executeScript("mobile: openNotifications");
            waitFor(2000);
        } catch (Exception e) {
        }
    }
}
