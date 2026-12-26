package com.mahendra.projects.fakestore.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseApiTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.projects.fakestore.clients.UserClient;
import com.mahendra.projects.fakestore.models.User;
import com.mahendra.utils.DataFakerUtils;
import io.qameta.allure.Param;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;

public class UserApiTest extends BaseApiTest {

    private static final String SCHEMA = "schemas/fakestore/user.json";
    private static final int TOTAL_USERS = 10;

    private final UserClient userClient = new UserClient();

    private User newUser() {
        return new User(DataFakerUtils.getFaker().internet().emailAddress(), "auto" + System.currentTimeMillis(),
                DataFakerUtils.getFaker().regexify("[a-zA-Z0-9]{12}"));
    }

    /** The API answers the same request sometimes with id 1 and sometimes with id 11. */
    private void createAndVerifyIdOnly(Object body) {
        userClient.create(body).then().statusCode(201)
                .body("size()", equalTo(1))
                .body("id", instanceOf(Integer.class));
    }

    @DataProvider(name = "missingIds")
    public Object[][] missingIds() {
        return new Object[][]{{TOTAL_USERS + 1}, {0}};
    }

    @DataProvider(name = "invalidUsers")
    public Object[][] invalidUsers() {
        User user = newUser();
        return new Object[][]{
                {"invalid email", Map.of("email", "not-an-email", "username", user.username(), "password", user.password())},
                {"existing username", Map.of("email", user.email(), "username", "johnd", "password", user.password())},
                {"empty body", Map.of()}};
    }

    @Test(description = "TC_US_001 - Validate retrieving all the users")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_US_001_getAllUsers() {
        userClient.getAll().then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(SCHEMA))
                .body("", hasSize(TOTAL_USERS));
    }

    @Test(description = "TC_US_002 - Validate retrieving a single user by a valid id")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_US_002_getUserById() {
        userClient.getById(1).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(SCHEMA))
                .body("id", equalTo(1))
                .body("username", equalTo("johnd"));
    }

    @Test(description = "TC_US_003 - Validate limiting and sorting the users")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_US_003_limitAndSortUsers() {
        userClient.getAll(Map.of("limit", 3)).then().statusCode(200).body("", hasSize(3));

        List<Integer> ids = userClient.getAll(Map.of("sort", "desc")).then().statusCode(200)
                .extract().jsonPath().getList("id", Integer.class);
        assertEquals(ids.size(), TOTAL_USERS, "number of users");
        assertEquals(ids, ids.stream().sorted(Comparator.reverseOrder()).toList(), "ids are in descending order");
    }

    @Test(description = "TC_US_004 - Validate creating a user with valid data")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_US_004_createUser() {
        createAndVerifyIdOnly(newUser());
    }

    @Test(description = "TC_US_005 - Validate replacing a user")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_US_005_replaceUser() {
        User user = newUser();
        User replaced = userClient.replace(1, user).then().statusCode(200).extract().as(User.class);
        assertEquals(replaced, user, "replaced user holds the values that were sent");
    }

    @Test(description = "TC_US_006 - Validate updating only the email of a user")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_US_006_updateUserEmail() {
        Map<String, String> email = Map.of("email", newUser().email());
        userClient.update(1, email).then().statusCode(200).body("", equalTo(email));
    }

    @Test(description = "TC_US_007 - Validate deleting a user")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_US_007_deleteUser() {
        userClient.delete(1).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(SCHEMA))
                .body("id", equalTo(1));
    }

    @Test(description = "TC_US_008 - Validate retrieving a user that does not exist", dataProvider = "missingIds")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SANITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_US_008_getMissingUser(@Param(name = "id") int id) {
        // Deviation: a missing resource should return 404
        userClient.getById(id).then().statusCode(200).body(equalTo("null"));
    }

    @Test(description = "TC_US_009 - Validate retrieving a user with a non-numeric id")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_US_009_getUserWithInvalidId() {
        userClient.getById("abc").then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("user id should be provided"));
    }

    @Test(description = "TC_US_010 - Validate creating a user with invalid data", dataProvider = "invalidUsers")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_US_010_createUserWithInvalidData(@Param(name = "reason") String reason, @Param(name = "user") Map<String, String> user) {
        // Deviation: invalid data should return 400
        createAndVerifyIdOnly(user);
    }

    @Test(description = "TC_US_011 - Validate creating a user with malformed JSON")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_US_011_createUserWithMalformedJson() {
        userClient.create("{bad").then().statusCode(400);
    }

    @Test(description = "TC_US_012 - Validate updating and deleting a user with a non-numeric id")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_US_012_updateAndDeleteUserWithInvalidId() {
        userClient.replace("abc", newUser()).then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("something went wrong! check your sent data"));
        userClient.delete("abc").then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("user id should be provided"));
    }
}
