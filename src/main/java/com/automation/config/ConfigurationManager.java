package com.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigurationManager {
    private static ConfigurationManager instance;
    private final Properties appProperties;
    private final Properties iosProperties;
    private final Properties androidProperties;
    private final Properties apiProperties;

    private ConfigurationManager() {
        appProperties = loadPropertyFile("config/application.properties");
        iosProperties = loadPropertyFile("config/ios.properties");
        androidProperties = loadPropertyFile("config/android.properties");
        apiProperties = loadPropertyFile("config/api.properties");
    }

    /**
     * Get singleton instance of ConfigurationManager
     *
     * @return ConfigurationManager instance
     */
    public static synchronized ConfigurationManager getInstance() {
        if (instance == null) {
            instance = new ConfigurationManager();
        }
        return instance;
    }

    /**
     * Load properties file from resources
     *
     * @param filePath relative path to properties file
     * @return loaded Properties object
     */
    private Properties loadPropertyFile(String filePath) {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(filePath)) {
            if (input != null) {
                properties.load(input);
            } else {
                System.err.println("Warning: Property file not found: " + filePath);
            }
        } catch (IOException e) {
            System.err.println("Error loading properties file: " + filePath);
            e.printStackTrace();
        }
        return properties;
    }

    //BrowserStack Configuration

    public String getBrowserStackUsername() {
        return System.getenv("BROWSERSTACK_USERNAME") != null
                ? System.getenv("BROWSERSTACK_USERNAME")
                : appProperties.getProperty("browserstack.username", "");
    }

    public String getBrowserStackAccessKey() {
        return System.getenv("BROWSERSTACK_ACCESS_KEY") != null
                ? System.getenv("BROWSERSTACK_ACCESS_KEY")
                : appProperties.getProperty("browserstack.accesskey", "");
    }

    public String getBrowserStackUrl() {
        return appProperties.getProperty("browserstack.url", "https://hub-cloud.browserstack.com/wd/hub");
    }

    // Test Configuration

    public int getTestTimeout() {
        return Integer.parseInt(appProperties.getProperty("test.timeout", "30"));
    }

    public int getImplicitWait() {
        return Integer.parseInt(appProperties.getProperty("implicit.wait", "10"));
    }

    public int getExplicitWait() {
        return Integer.parseInt(appProperties.getProperty("explicit.wait", "30"));
    }

    public String getEnvironment() {
        return System.getenv("ENVIRONMENT") != null
                ? System.getenv("ENVIRONMENT")
                : appProperties.getProperty("environment", "staging");
    }

    // iOS Configuration

    public String getIOSPlatformName() {
        return iosProperties.getProperty("ios.platform.name", "iOS");
    }

    public String getIOSPlatformVersion() {
        return iosProperties.getProperty("ios.platform.version", "17.0");
    }

    public String getIOSDeviceName() {
        return iosProperties.getProperty("ios.device.name", "iPhone 15");
    }

    public String getIOSAutomationName() {
        return iosProperties.getProperty("ios.automation.name", "XCUITest");
    }

    public String getIOSAppId() {
        return iosProperties.getProperty("ios.app.id", "bs://YOUR_IOS_APP_ID_HERE");
    }

    public String getIOSBundleId() {
        return iosProperties.getProperty("ios.bundle.id", "com.mindinventory.geofence");
    }

    public double getIOSInitialLatitude() {
        return Double.parseDouble(iosProperties.getProperty("ios.initial.latitude", "37.7749"));
    }

    public double getIOSInitialLongitude() {
        return Double.parseDouble(iosProperties.getProperty("ios.initial.longitude", "-122.4194"));
    }

    public double getIOSGeofenceRadius() {
        return Double.parseDouble(iosProperties.getProperty("ios.geofence.radius", "100"));
    }

    public double getIOSGeofenceExitDistance() {
        return Double.parseDouble(iosProperties.getProperty("ios.geofence.exit.distance", "150"));
    }

    // Android Configuration

    public String getAndroidPlatformName() {
        return androidProperties.getProperty("android.platform.name", "Android");
    }

    public String getAndroidPlatformVersion() {
        return androidProperties.getProperty("android.platform.version", "14.0");
    }

    public String getAndroidDeviceName() {
        return androidProperties.getProperty("android.device.name", "Google Pixel 8");
    }

    public String getAndroidAutomationName() {
        return androidProperties.getProperty("android.automation.name", "UiAutomator2");
    }

    public String getAndroidAppId() {
        return androidProperties.getProperty("android.app.id", "bs://YOUR_ANDROID_APP_ID_HERE");
    }

    public String getAndroidAppPackage() {
        return androidProperties.getProperty("android.app.package", "com.example.geofencing");
    }

    public String getAndroidAppActivity() {
        return androidProperties.getProperty("android.app.activity", ".MainActivity");
    }

    public double getAndroidInitialLatitude() {
        return Double.parseDouble(androidProperties.getProperty("android.initial.latitude", "37.7749"));
    }

    public double getAndroidInitialLongitude() {
        return Double.parseDouble(androidProperties.getProperty("android.initial.longitude", "-122.4194"));
    }

    public double getAndroidGeofenceRadius() {
        return Double.parseDouble(androidProperties.getProperty("android.geofence.radius", "100"));
    }

    public double getAndroidGeofenceExitDistance() {
        return Double.parseDouble(androidProperties.getProperty("android.geofence.exit.distance", "150"));
    }

    // API Configuration

    public String getApiBaseUrl() {
        return System.getenv("API_BASE_URL") != null
                ? System.getenv("API_BASE_URL")
                : apiProperties.getProperty("api.base.url", "https://api-staging.example.com");
    }

    public int getApiTimeout() {
        return Integer.parseInt(apiProperties.getProperty("api.timeout", "30000"));
    }

    public int getApiRetryCount() {
        return Integer.parseInt(apiProperties.getProperty("api.retry.count", "3"));
    }

    public String getGeofencesEndpoint() {
        return apiProperties.getProperty("endpoint.geofences", "/api/v1/geofences");
    }

    public String getNotificationsEndpoint() {
        return apiProperties.getProperty("endpoint.notifications", "/api/v1/notifications");
    }

    public String getApiTestUserId() {
        return apiProperties.getProperty("api.test.user.id", "test-user-123");
    }

    public String getApiTestGeofenceName() {
        return apiProperties.getProperty("api.test.geofence.name", "Test Geofence");
    }

    // Jira Configuration

    public String getJiraHost() {
        return System.getenv("JIRA_HOST");
    }

    public String getJiraEmail() {
        return System.getenv("JIRA_EMAIL");
    }

    public String getJiraApiToken() {
        return System.getenv("JIRA_API_TOKEN");
    }

    public String getJiraProjectKey() {
        return "MAT"; // Mobile Automation Testing
    }

    // Confluence Configuration

    public String getConfluenceHost() {
        return System.getenv("CONFLUENCE_HOST");
    }

    public String getConfluenceEmail() {
        return System.getenv("CONFLUENCE_EMAIL");
    }

    public String getConfluenceApiToken() {
        return System.getenv("CONFLUENCE_API_TOKEN");
    }
}
