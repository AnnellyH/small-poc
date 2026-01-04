package com.automation.mobile.android;

import com.automation.base.BaseMobileTest;
import com.automation.pages.android.AndroidGeofenceSetupPage;
import com.automation.pages.android.AndroidNotificationPage;
import com.automation.utils.LocationUtil;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Mobile Geofence Testing")
@Feature("Android Geofence")
public class AndroidGeofenceEntryTest extends BaseMobileTest {

    private static final double LAT = 37.7749;
    private static final double LON = -122.4194;

    @Test(description = "Android geofence entry notification")
    @Severity(SeverityLevel.CRITICAL)
    public void testGeofenceEntry() {
        AndroidGeofenceSetupPage setupPage = new AndroidGeofenceSetupPage(driver);
        AndroidNotificationPage notificationPage = new AndroidNotificationPage(driver);

        LocationUtil.setLocation(driver, LAT - 0.002, LON - 0.002);

        setupPage.setupGeofence(LAT, LON);
        setupPage.startMonitoring();
        LocationUtil.waitForLocationAction(3000);

        LocationUtil.setLocation(driver, LAT, LON);
        LocationUtil.waitForLocationAction(5000);

        Assert.assertTrue(notificationPage.isGeofenceEntryNotificationDisplayed(),
            "Notification should be displayed");
    }
}
