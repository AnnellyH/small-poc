package com.automation.integration;

import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

// Confluence Integration for test documentation

public class ConfluenceIntegration {

    private static final Logger logger = LoggerFactory.getLogger(ConfluenceIntegration.class);

    private final String confluenceHost;
    private final String confluenceEmail;
    private final String confluenceApiToken;
    private final String spaceKey;

    public ConfluenceIntegration() {
        this.confluenceHost = System.getenv().getOrDefault("CONFLUENCE_HOST", "https://company.atlassian.net");
        this.confluenceEmail = System.getenv().getOrDefault("CONFLUENCE_EMAIL", "");
        this.confluenceApiToken = System.getenv().getOrDefault("CONFLUENCE_API_TOKEN", "");
        this.spaceKey = System.getenv().getOrDefault("CONFLUENCE_SPACE_KEY", "MAT");
    }

    /**
     * Create or update a Confluence page with test results
     *
     * @param title Page title
     * @param content Page content in Confluence storage format
     * @return Page URL or null if creation failed
     */
    public String createOrUpdatePage(String title, String content) {
        if (!isConfigured()) {
            logger.warn("Confluence integration not configured. Set CONFLUENCE_HOST, CONFLUENCE_EMAIL, and CONFLUENCE_API_TOKEN environment variables.");
            return null;
        }

        try {
            // Check if page exists
            String existingPageId = getPageId(title);

            String pageId;
            if (existingPageId != null) {
                pageId = updatePage(existingPageId, title, content);
            } else {
                pageId = createPage(title, content);
            }

            if (pageId != null) {
                String pageUrl = confluenceHost + "/wiki/pages/viewpage.action?pageId=" + pageId;
                logger.info("Confluence page created/updated: {}", pageUrl);
                Allure.addAttachment("Confluence Documentation", "text/plain", "Page: " + pageUrl);
                return pageUrl;
            }

        } catch (Exception e) {
            logger.error("Failed to create/update Confluence page", e);
        }

        return null;
    }

    /**
     * Create a new Confluence page
     */
    private String createPage(String title, String content) {
        try {
            URL url = new URL(confluenceHost + "/wiki/rest/api/content");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", getAuthHeader());
            conn.setDoOutput(true);

            String jsonPayload = String.format("""
                {
                    "type": "page",
                    "title": "%s",
                    "space": {
                        "key": "%s"
                    },
                    "body": {
                        "storage": {
                            "value": "%s",
                            "representation": "storage"
                        }
                    }
                }
                """, escapeJson(title), spaceKey, escapeJson(content));

            logger.debug("Creating Confluence page: {}", title);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 201) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                    String responseStr = response.toString();
                    int idIndex = responseStr.indexOf("\"id\":\"");
                    if (idIndex != -1) {
                        int idStart = idIndex + 6;
                        int idEnd = responseStr.indexOf("\"", idStart);
                        return responseStr.substring(idStart, idEnd);
                    }
                }
            } else {
                logger.error("Failed to create Confluence page. Response code: {}", responseCode);
            }

        } catch (Exception e) {
            logger.error("Exception while creating Confluence page", e);
        }
        return null;
    }

    /**
     * Update existing Confluence page
     */
    private String updatePage(String pageId, String title, String content) {
        try {
            int currentVersion = getPageVersion(pageId);

            URL url = new URL(confluenceHost + "/wiki/rest/api/content/" + pageId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", getAuthHeader());
            conn.setDoOutput(true);

            String jsonPayload = String.format("""
                {
                    "version": {
                        "number": %d
                    },
                    "title": "%s",
                    "type": "page",
                    "body": {
                        "storage": {
                            "value": "%s",
                            "representation": "storage"
                        }
                    }
                }
                """, currentVersion + 1, escapeJson(title), escapeJson(content));

            logger.debug("Updating Confluence page: {}", title);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();

            if (responseCode == 200) {
                return pageId;
            } else {
                logger.error("Failed to update Confluence page. Response code: {}", responseCode);
            }

        } catch (Exception e) {
            logger.error("Exception while updating Confluence page", e);
        }

        return null;
    }

    /**
     * Get page ID by title
     */
    private String getPageId(String title) {
        try {
            String encodedTitle = java.net.URLEncoder.encode(title, StandardCharsets.UTF_8);
            URL url = new URL(confluenceHost + "/wiki/rest/api/content?spaceKey=" + spaceKey + "&title=" + encodedTitle);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", getAuthHeader());

            int responseCode = conn.getResponseCode();

            if (responseCode == 200) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }

                    String responseStr = response.toString();
                    if (responseStr.contains("\"results\":[]")) {
                        return null; // Page doesn't exist
                    }

                    // Extract page ID
                    int idIndex = responseStr.indexOf("\"id\":\"");
                    if (idIndex != -1) {
                        int idStart = idIndex + 6;
                        int idEnd = responseStr.indexOf("\"", idStart);
                        return responseStr.substring(idStart, idEnd);
                    }
                }
            }

        } catch (Exception e) {
            logger.error("Exception while getting page ID", e);
        }

        return null;
    }

    /**
     * Get current version of a page
     */
    private int getPageVersion(String pageId) {
        try {
            URL url = new URL(confluenceHost + "/wiki/rest/api/content/" + pageId + "?expand=version");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", getAuthHeader());

            int responseCode = conn.getResponseCode();

            if (responseCode == 200) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }

                    String responseStr = response.toString();
                    int versionIndex = responseStr.indexOf("\"number\":");
                    if (versionIndex != -1) {
                        int versionStart = versionIndex + 9;
                        int versionEnd = responseStr.indexOf(",", versionStart);
                        if (versionEnd == -1) {
                            versionEnd = responseStr.indexOf("}", versionStart);
                        }
                        return Integer.parseInt(responseStr.substring(versionStart, versionEnd).trim());
                    }
                }
            }

        } catch (Exception e) {
            logger.error("Exception while getting page version", e);
        }

        return 1;
    }

    /**
     * Generate test results HTML for Confluence
     */
    public String generateTestResultsHtml(int totalTests, int passedTests, int failedTests, int skippedTests) {
        StringBuilder html = new StringBuilder();

        html.append("<h2>Test Execution Results</h2>");
        html.append("<p><strong>Execution Date:</strong> ").append(java.time.LocalDateTime.now()).append("</p>");

        html.append("<table>");
        html.append("<tr><th>Metric</th><th>Count</th></tr>");
        html.append("<tr><td>Total Tests</td><td>").append(totalTests).append("</td></tr>");
        html.append("<tr><td style=\"color: green;\">Passed</td><td>").append(passedTests).append("</td></tr>");
        html.append("<tr><td style=\"color: red;\">Failed</td><td>").append(failedTests).append("</td></tr>");
        html.append("<tr><td>Skipped</td><td>").append(skippedTests).append("</td></tr>");
        html.append("</table>");

        double passRate = totalTests > 0 ? (passedTests * 100.0 / totalTests) : 0;
        html.append("<p><strong>Pass Rate:</strong> ").append(String.format("%.1f%%", passRate)).append("</p>");

        html.append("<p><em>Generated automatically by Mobile Automation Framework</em></p>");

        return html.toString();
    }

    /**
     * Get Basic Auth header
     */
    private String getAuthHeader() {
        String auth = confluenceEmail + ":" + confluenceApiToken;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encodedAuth;
    }

    /**
     * Check if Confluence integration is configured
     */
    private boolean isConfigured() {
        return confluenceHost != null && !confluenceHost.contains("your-domain") &&
               confluenceEmail != null && !confluenceEmail.isEmpty() &&
               confluenceApiToken != null && !confluenceApiToken.isEmpty();
    }

    /**
     * Escape JSON special characters
     */
    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;");
    }
}
