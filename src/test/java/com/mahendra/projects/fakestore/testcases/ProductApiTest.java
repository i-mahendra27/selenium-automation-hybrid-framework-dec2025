package com.mahendra.projects.fakestore.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseApiTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.projects.fakestore.clients.ProductClient;
import com.mahendra.projects.fakestore.models.Product;
import com.mahendra.utils.DataFakerUtils;
import io.qameta.allure.Param;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;

public class ProductApiTest extends BaseApiTest {

    private static final String SCHEMA = "schemas/fakestore/product.json";
    private static final int TOTAL_PRODUCTS = 20;
    /** The API always answers a create with this id. */
    private static final int NEW_ID = 21;
    private static final int UNKNOWN_ID = 999;

    private final ProductClient productClient = new ProductClient();

    private Product newProduct() {
        return new Product(null, DataFakerUtils.getFaker().commerce().productName(), 13.5,
                DataFakerUtils.getFaker().lorem().sentence(), "https://i.pravatar.cc", "electronics");
    }

    @DataProvider(name = "categories")
    public Object[][] categories() {
        return new Object[][]{{"electronics", 6}, {"jewelery", 4}, {"men's clothing", 4}, {"women's clothing", 6}};
    }

    @DataProvider(name = "missingIds")
    public Object[][] missingIds() {
        return new Object[][]{{NEW_ID}, {0}, {-1}, {"abc"}};
    }

    @DataProvider(name = "invalidLimits")
    public Object[][] invalidLimits() {
        return new Object[][]{{0, TOTAL_PRODUCTS}, {"abc", TOTAL_PRODUCTS}, {100, TOTAL_PRODUCTS}, {-1, TOTAL_PRODUCTS - 1}};
    }

    @DataProvider(name = "unknownCategories")
    public Object[][] unknownCategories() {
        return new Object[][]{{"unknown"}, {"ELECTRONICS"}};
    }

    @DataProvider(name = "invalidPrices")
    public Object[][] invalidPrices() {
        return new Object[][]{{"abc"}, {-5}};
    }

    @Test(description = "TC_PD_001 - Validate retrieving all the products")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_001_getAllProducts() {
        List<Integer> ids = productClient.getAll().then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(SCHEMA))
                .extract().jsonPath().getList("id", Integer.class);
        assertEquals(ids.size(), TOTAL_PRODUCTS, "number of products");
        assertEquals(new HashSet<>(ids).size(), TOTAL_PRODUCTS, "number of unique product ids");
    }

    @Test(description = "TC_PD_002 - Validate retrieving a single product by a valid id")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_002_getProductById() {
        productClient.getById(1).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(SCHEMA))
                .body("id", equalTo(1));
    }

    @Test(description = "TC_PD_003 - Validate limiting the number of products")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_003_limitProducts() {
        productClient.getAll(Map.of("limit", 5)).then().statusCode(200).body("", hasSize(5));
    }

    @Test(description = "TC_PD_004 - Validate sorting the products")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_004_sortProducts() {
        List<Integer> ascending = productClient.getAll(Map.of("sort", "asc")).then().statusCode(200)
                .extract().jsonPath().getList("id", Integer.class);
        List<Integer> descending = productClient.getAll(Map.of("sort", "desc")).then().statusCode(200)
                .extract().jsonPath().getList("id", Integer.class);
        assertEquals(ascending.size(), TOTAL_PRODUCTS, "number of products");
        assertEquals(ascending, ascending.stream().sorted().toList(), "ids are in ascending order");
        assertEquals(descending, ascending.stream().sorted(Comparator.reverseOrder()).toList(),
                "ids are in descending order");
    }

    @Test(description = "TC_PD_005 - Validate combining limit and sort")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_005_limitAndSortProducts() {
        // Deviation: the API limits first and sorts afterwards, the usual expectation is 20, 19, 18
        productClient.getAll(Map.of("limit", 3, "sort", "desc")).then().statusCode(200)
                .body("id", equalTo(List.of(3, 2, 1)));
    }

    @Test(description = "TC_PD_006 - Validate retrieving all the categories")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_006_getCategories() {
        productClient.getCategories().then().statusCode(200)
                .body("", containsInAnyOrder("electronics", "jewelery", "men's clothing", "women's clothing"));
    }

    @Test(description = "TC_PD_007 - Validate retrieving the products of each category", dataProvider = "categories")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_007_getProductsByCategory(@Param(name = "category") String category, @Param(name = "total") int total) {
        productClient.getByCategory(category).then().statusCode(200)
                .body("", hasSize(total))
                .body("category", everyItem(equalTo(category)));
    }

    @Test(description = "TC_PD_008 - Validate creating a product with valid data")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SMOKE},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_008_createProduct() {
        Product product = newProduct();
        Product created = productClient.create(product).then().statusCode(201).extract().as(Product.class);
        assertEquals(created, product.withId(NEW_ID), "created product holds the values that were sent");
    }

    @Test(description = "TC_PD_009 - Validate replacing a product")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_009_replaceProduct() {
        Product product = newProduct();
        Product replaced = productClient.replace(1, product).then().statusCode(200).extract().as(Product.class);
        assertEquals(replaced, product.withId(1), "replaced product holds the values that were sent");
    }

    @Test(description = "TC_PD_010 - Validate updating only the price of a product")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_010_updateProductPrice() {
        Product updated = productClient.update(1, Map.of("price", 9.99)).then().statusCode(200).extract().as(Product.class);
        assertEquals(updated, new Product(1, null, 9.99, null, null, null), "response holds only the id and the new price");
    }

    @Test(description = "TC_PD_011 - Validate deleting a product")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_PD_011_deleteProduct() {
        productClient.delete(1).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(SCHEMA))
                .body("id", equalTo(1));
    }

    @Test(description = "TC_PD_012 - Validate that the writes are not stored")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.REGRESSION})
    public void TC_PD_012_writesAreNotStored() {
        productClient.delete(1).then().statusCode(200);
        productClient.getById(1).then().statusCode(200).body("id", equalTo(1));

        productClient.create(newProduct()).then().statusCode(201);
        productClient.getById(NEW_ID).then().statusCode(200).body(emptyString());
    }

    @Test(description = "TC_PD_013 - Validate retrieving a product that does not exist", dataProvider = "missingIds")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SANITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_013_getMissingProduct(@Param(name = "id") Object id) {
        // Deviation: a missing resource should return 404
        productClient.getById(id).then().statusCode(200).body(emptyString());
    }

    @Test(description = "TC_PD_014 - Validate invalid values of the limit parameter", dataProvider = "invalidLimits")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_014_invalidLimit(@Param(name = "limit") Object limit, @Param(name = "total") int total) {
        // Deviation: an invalid limit should return 400
        productClient.getAll(Map.of("limit", limit)).then().statusCode(200).body("", hasSize(total));
    }

    @Test(description = "TC_PD_015 - Validate retrieving the products of an unknown category", dataProvider = "unknownCategories")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_015_getUnknownCategory(@Param(name = "category") String category) {
        productClient.getByCategory(category).then().statusCode(200).body("", hasSize(0));
    }

    @Test(description = "TC_PD_016 - Validate creating a product with an empty body")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_016_createProductWithEmptyBody() {
        // Deviation: invalid data should return 400
        productClient.create(Map.of()).then().statusCode(201).body("", equalTo(Map.of("id", NEW_ID)));
    }

    @Test(description = "TC_PD_017 - Validate creating a product with an invalid price", dataProvider = "invalidPrices")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_017_createProductWithInvalidPrice(@Param(name = "price") Object price) {
        // Deviation: invalid data should return 400
        productClient.create(Map.of("title", "Invalid price", "price", price)).then().statusCode(201)
                .body("price", equalTo(price));
    }

    @Test(description = "TC_PD_018 - Validate creating a product with malformed JSON")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.SANITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_018_createProductWithMalformedJson() {
        productClient.create("{bad").then().statusCode(400);
    }

    @Test(description = "TC_PD_019 - Validate updating a product with a non-numeric id")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_019_updateProductWithInvalidId() {
        productClient.replace("abc", newProduct()).then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("something went wrong! check your sent data"));
        productClient.update("abc", newProduct()).then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("something went wrong! check your sent data"));
    }

    @Test(description = "TC_PD_020 - Validate deleting a product with a non-numeric id")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_020_deleteProductWithInvalidId() {
        productClient.delete("abc").then().statusCode(400)
                .body("status", equalTo("error"))
                .body("message", equalTo("product id should be provided"));
    }

    @Test(description = "TC_PD_021 - Validate updating and deleting a product that does not exist")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_021_updateAndDeleteMissingProduct() {
        // Deviation: a missing resource should return 404
        Product product = newProduct();
        Product replaced = productClient.replace(UNKNOWN_ID, product).then().statusCode(200).extract().as(Product.class);
        assertEquals(replaced, product.withId(UNKNOWN_ID), "replaced product holds the values that were sent");
        productClient.delete(UNKNOWN_ID).then().statusCode(200).body(emptyString());
    }

    @Test(description = "TC_PD_022 - Validate a method that is not supported")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = {CategoryType.API, CategoryType.FUNCTIONALITY},
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_PD_022_deleteWithoutId() {
        productClient.deleteWithoutId().then().statusCode(404);
    }
}
