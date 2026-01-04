package com.automation.base;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.testng.annotations.BeforeClass;


public abstract class BaseApiTest extends BaseTest {

    @BeforeClass
    public void setupRestAssured() {
        RestAssured.baseURI = config.getApiBaseUrl();

        RestAssured.filters(
                new AllureRestAssured(),
                new RequestLoggingFilter(),
                new ResponseLoggingFilter()
        );

    }
}
