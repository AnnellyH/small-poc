package com.automation.pages.android;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Collections;

public class AndroidGeofenceSetupPage extends AndroidBasePage {

    @AndroidFindBy(id = "com.eebax.geofencing:id/map")
    private WebElement mapFragment;

    public AndroidGeofenceSetupPage(AppiumDriver driver) {
        super(driver);
    }

    public void setupGeofence(double latitude, double longitude) {
        waitHelper.waitForElementToBeVisible(mapFragment);
        waitFor(3000);
        performLongClickAtCenter();
        waitFor(2000);
    }

    public void startMonitoring() {
        waitFor(1000);
    }

    private void performLongClickAtCenter() {
        Dimension screenSize = driver.manage().window().getSize();
        int centerX = screenSize.getWidth() / 2;
        int centerY = screenSize.getHeight() / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence longPress = new Sequence(finger, 1)
            .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, centerY))
            .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
            .addAction(finger.createPointerMove(Duration.ofMillis(1500), PointerInput.Origin.viewport(), centerX, centerY))
            .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(longPress));
    }
}
