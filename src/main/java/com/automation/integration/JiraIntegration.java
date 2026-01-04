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

public class JiraIntegration {

    private static final Logger logger = LoggerFactory.getLogger(JiraIntegration.class);

    private final String jiraHost;
    private final String jiraEmail;
    private final String jiraApiToken;
    private final String projectKey;

    public JiraIntegration() {
        this.jiraHost = System.getenv().getOrDefault("JIRA_HOST", "https://company.atlassian.net");
        this.jiraEmail = System.getenv().getOrDefault("JIRA_EMAIL", "");
        this.jiraApiToken = System.getenv().getOrDefault("JIRA_API_TOKEN", "");
        this.projectKey = System.getenv().getOrDefault("JIRA_PROJECT_KEY", "POC");
    }

    /**
     * Create a Jira defect for a failed test
     *
     * @param testName Name of the failed test
     * @param errorMessage Error message from the test
     * @param stackTrace Stack trace from the test failure
     * @return Jira issue key (e.g., "POC-123") or null if creation failed
     */
    public String createDefect(String testName, String errorMessage, String stackTrace) {
        if (!isConfigured()) {
            logger.warn("Jira integration not configured. Set JIRA_HOST, JIRA_EMAIL, and JIRA_API_TOKEN environment variables.");
            return null;
        }

        try {
            String summary = String.format("Test Failure: %s", testName);
            String description = buildDescription(testName, errorMessage, stackTrace);

            String issueKey = createJiraIssue(summary, description);

            if (issueKey != null) {
                logger.info("Created Jira defect: {}", issueKey);
                Allure.addAttachment("Jira Defect", "text/plain", "Created defect: " + issueKey);
                return issueKey;
            }

        } catch (Exception e) {
            logger.error("Failed to create Jira defect", e);
        }

        return null;
    }

    /**
     * Create a Jira task
     */
    private String createJiraIssue(String summary, String description) {
        try {
            URL url = new URL(jiraHost + "/rest/api/3/issue");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", getAuthHeader());
            conn.setDoOutput(true);

            String jsonPayload = String.format("""
                {
                    "fields": {
                        "project": {
                            "key": "%s"
                        },
                        "summary": "%s",
                        "description": {
                            "type": "doc",
                            "version": 1,
                            "content": [
                                {
                                    "type": "paragraph",
                                    "content": [
                                        {
                                            "type": "text",
                                            "text": "%s"
                                        }
                                    ]
                                }
                            ]
                        },
                        "issuetype": {
                            "name": "Bug"
                        }
                    }
                }
                """, projectKey, escapeJson(summary), escapeJson(description));

            logger.debug("Creating Jira issue with payload: {}", jsonPayload);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();

            if (responseCode == 201) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                    String responseStr = response.toString();
                    int keyIndex = responseStr.indexOf("\"key\":\"");
                    if (keyIndex != -1) {
                        int keyStart = keyIndex + 7;
                        int keyEnd = responseStr.indexOf("\"", keyStart);
                        return responseStr.substring(keyStart, keyEnd);
                    }
                }
            } else {
                logger.error("Jira issue creation fail, response code: {}", responseCode);
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    logger.error("Error response: {}", errorResponse.toString());
                }
            }

        } catch (Exception e) {
            logger.error("Exception while creating Jira issue", e);
        }
        return null;
    }

    private String buildDescription(String testName, String errorMessage, String stackTrace) {
        StringBuilder desc = new StringBuilder();
        desc.append("Test Failure\\n\\n");
        desc.append("Test Name: ").append(testName).append("\\n\\n");
        desc.append("Error Message:\\n").append(errorMessage).append("\\n\\n");
        desc.append("Stack Trace:\\n").append(stackTrace);
        return desc.toString();
    }

    private String getAuthHeader() {
        String auth = jiraEmail + ":" + jiraApiToken;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encodedAuth;
    }

    private boolean isConfigured() {
        return jiraHost != null && !jiraHost.contains("domain") &&
               jiraEmail != null && !jiraEmail.isEmpty() &&
               jiraApiToken != null && !jiraApiToken.isEmpty();
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}
