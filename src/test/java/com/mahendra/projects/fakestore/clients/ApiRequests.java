package com.mahendra.projects.fakestore.clients;

import com.mahendra.reports.AllureManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

final class ApiRequests {
    private ApiRequests() {
    }

    /** Attaches the complete request and response to the Allure report. */
    static RequestSpecification request() {
        return given().contentType(ContentType.JSON).filter(new AllureRestAssured());
    }

    /** For bodies that hold passwords or tokens: the report only gets the method, URL and status code. */
    static RequestSpecification sensitiveRequest() {
        return given().contentType(ContentType.JSON).filter((request, responseSpec, context) -> {
            Response response = context.next(request, responseSpec);
            AllureManager.step(request.getMethod() + " " + request.getURI() + " -> " + response.statusCode());
            return response;
        });
    }
}
