package com.mahendra.projects.fakestore.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseApiTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.helpers.PropertiesHelpers;
import com.mahendra.projects.fakestore.clients.AuthClient;
import io.restassured.path.json.JsonPath;
import io.qameta.allure.Param;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

public class LoginApiTest extends BaseApiTest {

    private static final String USERNAME = PropertiesHelpers.getValue("FAKESTORE_USERNAME");
    private static final String PASSWORD = PropertiesHelpers.getValue("FAKESTORE_PASSWORD");
    private static final String WRONG_CREDENTIALS = "username or password is incorrect";
    private static final String MISSING_CREDENTIALS = "username and password are not provided in JSON format";

    private final AuthClient authClient = new AuthClient();

    private Map<String, String> credentials(String username, String password) {
        return Map.of("username", username, "password", password);
    }

    /** The first value names the case, so that the password does not become an Allure parameter. */
    @DataProvider(name = "incompleteCredentials")
    public Object[][] incompleteCredentials() {
        return new Object[][]{{"username only"}, {"password only"}, {"no field"}, {"empty values"}};
    }

    @Test(description = "TC_AU_001 - Validate login with valid credentials")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_AU_001_loginWithValidCredentials() {
        String token = authClient.login(credentials(USERNAME, PASSWORD)).then().statusCode(201)
                .extract().path("token");
        String[] parts = token.split("\\.");
        assertEquals(parts.length, 3, "number of JWT parts");
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        assertEquals(JsonPath.from(payload).getString("user"), USERNAME, "username in the token");
    }

    @Test(description = "TC_AU_002 - Validate login with a wrong password")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_AU_002_loginWithWrongPassword() {
        authClient.login(credentials(USERNAME, PASSWORD + "x")).then().statusCode(401)
                .body(equalTo(WRONG_CREDENTIALS));
    }

    @Test(description = "TC_AU_003 - Validate login with an unknown username")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_AU_003_loginWithUnknownUsername() {
        authClient.login(credentials("auto" + System.currentTimeMillis(), PASSWORD)).then().statusCode(401)
                .body(equalTo(WRONG_CREDENTIALS));
    }

    @Test(description = "TC_AU_004 - Validate that the username is case-sensitive")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_AU_004_usernameIsCaseSensitive() {
        authClient.login(credentials(USERNAME.toUpperCase(Locale.ROOT), PASSWORD)).then().statusCode(401)
                .body(equalTo(WRONG_CREDENTIALS));
    }

    @Test(description = "TC_AU_005 - Validate login with missing or empty credentials", dataProvider = "incompleteCredentials")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_AU_005_loginWithIncompleteCredentials(@Param(name = "body") String missing) {
        Map<String, String> body = switch (missing) {
            case "username only" -> Map.of("username", USERNAME);
            case "password only" -> Map.of("password", PASSWORD);
            case "empty values" -> credentials("", "");
            default -> Map.of();
        };
        authClient.login(body).then().statusCode(400).body(equalTo(MISSING_CREDENTIALS));
    }

    @Test(description = "TC_AU_006 - Validate login with malformed JSON")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_AU_006_loginWithMalformedJson() {
        authClient.login("{bad").then().statusCode(400);
    }

    @Test(description = "TC_AU_007 - Validate login with the GET method")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_AU_007_loginWithGetMethod() {
        authClient.loginWithGet().then().statusCode(404);
    }
}
