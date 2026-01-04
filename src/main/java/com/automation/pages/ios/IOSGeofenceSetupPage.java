package com.automation.pages.ios;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

public class IOSGeofenceSetupPage extends IOSBasePage {

    @iOSXCUITFindBy(accessibility = "txtLat")
    private WebElement latitudeField;

    @iOSXCUITFindBy(accessibility = "txtLong")
    private WebElement longitudeField;

    @iOSXCUITFindBy(accessibility = "txtRange")
    private WebElement radiusField;

    @iOSXCUITFindBy(xpath = "//XCUIElementTypeButton[contains(@name, 'Add')]")
    private WebElement setupButton;

    @iOSXCUITFindBy(xpath = "//XCUIElementTypeButton[contains(@name, 'Start')]")
    private WebElement startButton;

    public IOSGeofenceSetupPage(AppiumDriver driver) {
        super(driver);
    }

    public void setupGeofence(double latitude, double longitude, double radius) {
        latitudeField.clear();
        latitudeField.sendKeys(String.valueOf(latitude));

        longitudeField.clear();
        longitudeField.sendKeys(String.valueOf(longitude));

        radiusField.clear();
        radiusField.sendKeys(String.valueOf(radius));

        setupButton.click();
    }

    public void startMonitoring() {
        if (startButton.isDisplayed()) {
            startButton.click();
        }
    }
}
