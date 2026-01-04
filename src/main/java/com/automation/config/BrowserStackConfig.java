package com.automation.config;

import java.net.MalformedURLException;
import java.net.URL;

/**
 * BrowserStack specific configuration
 */
public class BrowserStackConfig {
    private static final ConfigurationManager config = ConfigurationManager.getInstance();

    /**
     * Get BrowserStack Hub URL
     *
     * @return BrowserStack hub URL
     */
    public static URL getBrowserStackUrl() {
        try {
            return new URL(config.getBrowserStackUrl());
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid BrowserStack URL: " + config.getBrowserStackUrl(), e);
        }
    }

    /**
     * Check if BrowserStack credentials are configured
     *
     * @return true if credentials are set
     */
    public static boolean hasCredentials() {
        String username = config.getBrowserStackUsername();
        String accessKey = config.getBrowserStackAccessKey();
        return username != null && !username.isEmpty()
                && accessKey != null && !accessKey.isEmpty()
                && !username.equals("BROWSERSTACK_USERNAME");
    }

    /**
     * Validate BrowserStack configuration
     *
     * @throws IllegalStateException if configuration is invalid
     */
    public static void validateConfiguration() {
        if (!hasCredentials()) {
            throw new IllegalStateException(
                    "BrowserStack credentials are not configured. " +
                    "Please set BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY environment variables."
            );
        }
    }
}
