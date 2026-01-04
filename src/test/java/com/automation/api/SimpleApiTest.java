package com.automation.api;

import com.automation.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@Epic("API Testing")
@Feature("REST API Validation")
public class SimpleApiTest extends BaseApiTest {

    /**
     * Test Case 1: Verify GET request
     */
    @Test(description = "GET request - Retrieve user by ID", priority = 1)
    @Severity(SeverityLevel.CRITICAL)
    @Story("User API")
    @Description("Test GET request to retrieve a specific user and validate response fields")
    public void testGetUser() {
        int userId = 1;

        Response response = given()
            .header("Accept", "application/json")
        .when()
            .get("/users/" + userId)
        .then()
            .statusCode(200)
            .contentType(containsString("application/json"))
            .body("id", equalTo(userId))
            .body("name", notNullValue())
            .body("email", notNullValue())
            .body("email", containsString("@"))
            .extract().response();

        Allure.addAttachment("GET Response", "application/json", response.asPrettyString());
        System.out.println("Response Status: " + response.getStatusCode());
        System.out.println("Response Body: " + response.asPrettyString());
        System.out.println("User Name: " + response.path("name"));
        System.out.println("User Email: " + response.path("email"));
    }

    /**
     * Test Case 2: Verify POST request
     */
    @Test(description = "POST request - Create a new post", priority = 2)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Post API")
    @Description("Test POST request to create a new post and validate response")
    public void testCreatePost() {
        String title = "Geofence Alert: Kid out of geofence";
        String body = "Child has exited the safe zone at distance 150m from home geofence";
        int userId = 1;

        String requestBody = String.format("""
            {
                "title": "%s",
                "body": "%s",
                "userId": %d
            }
            """, title, body, userId);

        Allure.addAttachment("POST Request Body", "application/json", requestBody);
        System.out.println("Request Body: " + requestBody);

        Response response = given()
            .header("Content-Type", "application/json")
            .body(requestBody)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)  // 201 Created
            .contentType(containsString("application/json"))
            .body("title", equalTo(title))
            .body("body", equalTo(body))
            .body("userId", equalTo(userId))
            .body("id", notNullValue())
            .extract().response();

        Allure.addAttachment("POST Response", "application/json", response.asPrettyString());
        System.out.println("Response Status: " + response.getStatusCode());
        System.out.println("Response Body: " + response.asPrettyString());
        System.out.println("Created Post ID: " + response.path("id"));
        System.out.println("Post Title: " + response.path("title"));
    }
}
