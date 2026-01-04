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
public class AndroidGeofenceExitTest extends BaseMobileTest {

    private static final double LAT = 37.7749;
    private static final double LON = -122.4194;

    @Test(description = "Android 'kid out of geofence' notification")
    @Severity(SeverityLevel.CRITICAL)
    public void testGeofenceExit() {
        AndroidGeofenceSetupPage setupPage = new AndroidGeofenceSetupPage(driver);
        AndroidNotificationPage notificationPage = new AndroidNotificationPage(driver);

        LocationUtil.setLocation(driver, LAT, LON);

        setupPage.setupGeofence(LAT, LON);
        setupPage.startMonitoring();
        LocationUtil.waitForLocationAction(3000);

        LocationUtil.moveLocationOutsideGeofence(driver, LAT, LON);
        LocationUtil.waitForLocationAction(5000);

        Assert.assertTrue(notificationPage.isKidOutOfGeofenceNotificationDisplayed(),
            "Kid out of geofence notification should be displayed");
    }
}
