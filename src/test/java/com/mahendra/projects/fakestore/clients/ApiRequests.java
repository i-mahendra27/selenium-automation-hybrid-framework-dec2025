package com.mahendra.projects.fakestore.clients;

import com.mahendra.reports.ApiReport;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

final class ApiRequests {
    private ApiRequests() {
    }

    /** Every request and every assertion on its response becomes a step in the Allure report. */
    static RequestSpecification request() {
        return given().contentType(ContentType.JSON).filter(ApiReport.filter());
    }
}
