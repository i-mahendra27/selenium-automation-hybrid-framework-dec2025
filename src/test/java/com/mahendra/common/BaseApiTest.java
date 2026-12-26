package com.mahendra.common;

import com.mahendra.constants.FrameworkConstants;
import com.mahendra.reports.ApiReport;
import io.restassured.RestAssured;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;

import java.time.Duration;

import static io.restassured.config.HttpClientConfig.httpClientConfig;

/** Base class of the API tests. It does not open a browser. */
public class BaseApiTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    @BeforeClass(alwaysRun = true)
    public void configureApi() {
        RestAssured.baseURI = FrameworkConstants.URL_FAKESTORE_API;
        RestAssured.config = RestAssured.config().httpClient(
                httpClientConfig().connectTimeout(TIMEOUT).readTimeout(TIMEOUT));
    }

    /** Compares two values and shows them in the report as the step "Verify {name}". */
    protected static void assertEquals(Object actual, Object expected, String name) {
        ApiReport.verify(name, expected, actual, () -> Assert.assertEquals(actual, expected, name));
    }
}
