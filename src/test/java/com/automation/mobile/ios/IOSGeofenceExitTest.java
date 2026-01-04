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
public class IOSGeofenceExitTest extends BaseMobileTest {

    private static final double LAT = 37.7749;
    private static final double LON = -122.4194;
    private static final double RADIUS = 100.0;

    @Test(description = "iOS 'kid out of geofence' notification at 150m")
    @Severity(SeverityLevel.CRITICAL)
    public void testGeofenceExit150m() {
        IOSGeofenceSetupPage setupPage = new IOSGeofenceSetupPage(driver);
        IOSNotificationPage notificationPage = new IOSNotificationPage(driver);

        LocationUtil.setLocation(driver, LAT, LON);

        setupPage.setupGeofence(LAT, LON, RADIUS);
        setupPage.startMonitoring();
        LocationUtil.waitForLocationAction(3000);

        LocationUtil.moveLocationOutsideGeofence(driver, LAT, LON);
        LocationUtil.waitForLocationAction(5000);

        Assert.assertTrue(notificationPage.isKidOutOfGeofenceNotificationDisplayed(),
            "Kid out of geofence notification should be displayed");
    }
}
