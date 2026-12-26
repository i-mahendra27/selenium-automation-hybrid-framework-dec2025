package com.mahendra.projects.fakestore.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseApiTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.projects.fakestore.clients.CartClient;
import com.mahendra.projects.fakestore.models.Cart;
import io.qameta.allure.Param;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;

public class CartApiTest extends BaseApiTest {

    private static final String SCHEMA = "schemas/fakestore/cart.json";
    private static final int TOTAL_CARTS = 7;
    /** The API always answers a create with this id. */
    private static final int NEW_ID = 11;

    private final CartClient cartClient = new CartClient();

    private Cart newCart() {
        return cartWith(1, 2);
    }

    private Cart cartWith(int userId, int quantity) {
        return new Cart(null, userId, LocalDate.now().toString(), List.of(new Cart.Item(1, quantity)));
    }

    @DataProvider(name = "missingIds")
    public Object[][] missingIds() {
        return new Object[][]{{TOTAL_CARTS + 1}, {0}};
    }

    @DataProvider(name = "invalidCarts")
    public Object[][] invalidCarts() {
        return new Object[][]{{cartWith(1, -2)}, {cartWith(999, 2)}, {new Cart(null, null, null, null)}};
    }

    @Test(description = "TC_CT_001 - Validate retrieving all the carts")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CT_001_getAllCarts() {
        cartClient.getAll().then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(SCHEMA))
                .body("", hasSize(TOTAL_CARTS));
    }

    @Test(description = "TC_CT_002 - Validate retrieving a single cart by a valid id")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CT_002_getCartById() {
        cartClient.getById(1).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(SCHEMA))
                .body("id", equalTo(1))
                .body("userId", equalTo(1));
    }

    @Test(description = "TC_CT_003 - Validate retrieving the carts of a user")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CT_003_getCartsByUser() {
        cartClient.getByUser(1).then().statusCode(200)
                .body("", not(empty()))
                .body("userId", everyItem(equalTo(1)));
    }

    @Test(description = "TC_CT_004 - Validate limiting and sorting the carts")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CT_004_limitAndSortCarts() {
        cartClient.getAll(Map.of("limit", 3)).then().statusCode(200).body("", hasSize(3));

        List<Integer> ids = cartClient.getAll(Map.of("sort", "desc")).then().statusCode(200)
                .extract().jsonPath().getList("id", Integer.class);
        assertEquals(ids.size(), TOTAL_CARTS, "number of carts");
        assertEquals(ids, ids.stream().sorted(Comparator.reverseOrder()).toList(), "ids are in descending order");
    }

    @Test(description = "TC_CT_005 - Validate filtering the carts by a date range")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CT_005_filterCartsByDate() {
        LocalDate start = LocalDate.of(2020, 1, 1);
        LocalDate end = LocalDate.of(2020, 2, 1);
        List<String> dates = cartClient.getAll(Map.of("startdate", start.toString(), "enddate", end.toString()))
                .then().statusCode(200).body("", not(empty())).extract().jsonPath().getList("date", String.class);
        List<String> outsideRange = dates.stream().filter(date -> {
            LocalDate cartDate = LocalDate.parse(date.substring(0, 10));
            return cartDate.isBefore(start) || cartDate.isAfter(end);
        }).toList();
        assertEquals(outsideRange, List.of(), "no cart date is outside the range");
    }

    @Test(description = "TC_CT_006 - Validate creating a cart with valid data")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CT_006_createCart() {
        Cart cart = newCart();
        Cart created = cartClient.create(cart).then().statusCode(201).extract().as(Cart.class);
        assertEquals(created, cart.withId(NEW_ID), "created cart holds the values that were sent");
    }

    @Test(description = "TC_CT_007 - Validate replacing a cart")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CT_007_replaceCart() {
        Cart cart = newCart();
        Cart replaced = cartClient.replace(1, cart).then().statusCode(200).extract().as(Cart.class);
        assertEquals(replaced, cart.withId(1), "replaced cart holds the values that were sent");
    }

    @Test(description = "TC_CT_008 - Validate updating only the products of a cart")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CT_008_updateCartProducts() {
        Cart products = new Cart(null, null, null, List.of(new Cart.Item(3, 5)));
        Cart updated = cartClient.update(1, products).then().statusCode(200).extract().as(Cart.class);
        assertEquals(updated, products.withId(1), "response holds the id and the products that were sent");
    }

    @Test(description = "TC_CT_009 - Validate deleting a cart")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CT_009_deleteCart() {
        cartClient.delete(1).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(SCHEMA))
                .body("id", equalTo(1));
    }

    @Test(description = "TC_CT_010 - Validate retrieving a cart that does not exist", dataProvider = "missingIds")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SANITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CT_010_getMissingCart(@Param(name = "id") int id) {
        // Deviation: a missing resource should return 404
        cartClient.getById(id).then().statusCode(200).body(equalTo("null"));
    }

    @Test(description = "TC_CT_011 - Validate retrieving a cart with a non-numeric id")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CT_011_getCartWithInvalidId() {
        cartClient.getById("abc").then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("cart id should be provided"));
    }

    @Test(description = "TC_CT_012 - Validate retrieving the carts of an unknown and an invalid user")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CT_012_getCartsOfUnknownAndInvalidUser() {
        cartClient.getByUser(999).then().statusCode(200).body("", hasSize(0));
        cartClient.getByUser("abc").then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("user id should be provided"));
    }

    @Test(description = "TC_CT_013 - Validate filtering the carts with an invalid date format")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CT_013_filterCartsWithInvalidDate() {
        cartClient.getAll(Map.of("startdate", "abc")).then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("date format is not correct. it should be in yyyy-mm-dd format"));
    }

    @Test(description = "TC_CT_014 - Validate filtering the carts with a reversed date range")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CT_014_filterCartsWithReversedDates() {
        cartClient.getAll(Map.of("startdate", "2020-12-31", "enddate", "2020-01-01")).then().statusCode(200)
                .body("", hasSize(0));
    }

    @Test(description = "TC_CT_015 - Validate creating a cart with invalid data", dataProvider = "invalidCarts")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CT_015_createCartWithInvalidData(@Param(name = "cart") Cart cart) {
        // Deviation: invalid data should return 400
        Cart created = cartClient.create(cart).then().statusCode(201).extract().as(Cart.class);
        assertEquals(created, cart.withId(NEW_ID), "created cart holds the values that were sent");
    }

    @Test(description = "TC_CT_016 - Validate creating a cart with malformed JSON")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CT_016_createCartWithMalformedJson() {
        cartClient.create("{bad").then().statusCode(400);
    }

    @Test(description = "TC_CT_017 - Validate updating and deleting a cart with a non-numeric id")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CT_017_updateAndDeleteCartWithInvalidId() {
        cartClient.replace("abc", newCart()).then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("something went wrong! check your sent data"));
        cartClient.delete("abc").then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("cart id should be provided"));
    }
}
