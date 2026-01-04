package com.automation.mobile.ios;

import com.automation.base.BaseMobileTest;
import com.automation.pages.ios.IOSGeofenceSetupPage;
import com.automation.pages.ios.IOSNotificationPage;
import com.automation.utils.LocationUtil;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Mobile Geofence Testing")
@Feature("iOS Geofence")
public class IOSGeofenceEntryTest extends BaseMobileTest {

    private static final double LAT = 37.7749;
    private static final double LON = -122.4194;
    private static final double RADIUS = 100.0;

    @Test(description = "iOS geofence entry notification")
    @Severity(SeverityLevel.CRITICAL)
    public void testGeofenceEntry() {
        IOSGeofenceSetupPage setupPage = new IOSGeofenceSetupPage(driver);
        IOSNotificationPage notificationPage = new IOSNotificationPage(driver);

        LocationUtil.setLocation(driver, LAT - 0.002, LON - 0.002);

        setupPage.setupGeofence(LAT, LON, RADIUS);
        setupPage.startMonitoring();
        LocationUtil.waitForLocationAction(3000);

        LocationUtil.setLocation(driver, LAT, LON);
        LocationUtil.waitForLocationAction(5000);

        Assert.assertTrue(notificationPage.isGeofenceEntryNotificationDisplayed(),
            "Notification should be displayed");
    }
}
