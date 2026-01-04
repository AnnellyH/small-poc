package com.automation.utils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.qameta.allure.Step;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocationUtil {

    @Step("Set GPS location to latitude: {latitude}, longitude: {longitude}")
    public static void setLocation(AppiumDriver driver, double latitude, double longitude) {
        String platformName = driver.getCapabilities().getCapability("platformName").toString();

        System.out.println(String.format("Setting location to: %.4f, %.4f on platform: %s",
            latitude, longitude, platformName));

        if (driver instanceof AndroidDriver) {
            setLocationAndroid((AndroidDriver) driver, latitude, longitude);
        } else if (driver instanceof IOSDriver) {
            setLocationIOS((IOSDriver) driver, latitude, longitude);
        } else {
            System.err.println("Unknown driver type, attempting iOS method...");
            setLocationIOS(driver, latitude, longitude);
        }
        waitFor(2000);
    }

    private static void setLocationAndroid(AndroidDriver driver, double latitude, double longitude) {
        boolean success = false;

        try {
            System.out.println("ANDROID - Enabling mock location permission...");

            Map<String, Object> params = new HashMap<>();
            params.put("command", "appops");
            params.put("args", Arrays.asList("set", "com.eebax.geofencing", "android:mock_location", "allow"));

            driver.executeScript("mobile: shell", params);
            System.out.println("Mock location permission granted");

            waitFor(1000);
            success = true;
        } catch (Exception e) {
            System.err.println("Failed to set mock location permission: " + e.getMessage());
        }

        try {
            System.out.println("ANDROID - Setting location using geo fix...");

            Map<String, Object> params = new HashMap<>();
            params.put("command", "emu");
            params.put("args", Arrays.asList("geo", "fix", String.valueOf(longitude), String.valueOf(latitude)));

            driver.executeScript("mobile: shell", params);
            System.out.println("Location set using geo fix command");

            waitFor(1000);
            success = true;
        } catch (Exception e) {
            System.err.println("Geo fix command not supported (expected on real devices): " + e.getMessage());
        }
    }

    private static void setLocationIOS(AppiumDriver driver, double latitude, double longitude) {
        System.out.println("[iOS] Using mobile: setLocation command...");

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("latitude", latitude);
            params.put("longitude", longitude);
            params.put("altitude", 0);

            driver.executeScript("mobile: setLocation", params);

        } catch (Exception e) {
            throw new RuntimeException("iOS location setting failed", e);
        }
    }

    private static void waitFor(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    @Step("Move location 150 meters outside geofence")
    public static void moveLocationOutsideGeofence(AppiumDriver driver, double currentLat, double currentLon) {
        double offset = 0.00135;
        double newLat = currentLat + offset;
        double newLon = currentLon + offset;

        setLocation(driver, newLat, newLon);

        double distance = calculateDistance(currentLat, currentLon, newLat, newLon);
        System.out.println(String.format("Moved %.2f meters away from original location", distance));
    }

    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS = 6371000;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distance = EARTH_RADIUS * c;

        return distance;
    }

    @Step("Wait {milliseconds}ms for location-based action")
    public static void waitForLocationAction(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
