package com.mahendra.common;

import com.mahendra.constants.FrameworkConstants;
import io.restassured.RestAssured;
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
}
