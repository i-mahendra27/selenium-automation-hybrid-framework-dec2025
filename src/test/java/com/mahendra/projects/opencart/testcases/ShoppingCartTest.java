package com.mahendra.projects.opencart.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.helpers.DatabaseHelpers;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.CommonPageOpenCart;
import com.mahendra.projects.opencart.pages.cart.CartPage;
import com.mahendra.projects.opencart.pages.home.HomePage;
import com.mahendra.projects.opencart.pages.product.ProductPage;
import com.mahendra.projects.opencart.pages.search.SearchResultPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * TS_010 - Shopping Cart (TC_SC_001 ... TC_SC_026).
 *
 * The scenarios TC_SC_027 (the UI of the 'Shopping Cart' functionality) and TC_SC_028 (the
 * 'Shopping Cart' functionality in all the supported environments) are not automated, they are
 * marked as 'Manual' in the column 'Test Type' of the sheet 'Shopping Cart'.
 *
 * Deviations of the installed build:
 * (1) The scenarios of the gift certificate are removed from the sheet 'Shopping Cart', the build
 *     does not hold the feature of the gift certificate at all (no table of the gift vouchers, no
 *     setting of the gift voucher and no 'Use Gift Certificate' section on the 'Shopping Cart'
 *     page).
 * (2) The 'Shopping Cart' page of this build shows no breadcrumb, the way back to the Home page is
 *     validated with the 'Continue Shopping' option instead.
 * (3) The application does not validate the quantity of a product of the cart, an invalid value is
 *     applied silently and the product is removed from the cart, the scenario validates that the
 *     invalid value is not applied to the product.
 * (4) The application does not show a warning message for an empty coupon code, it shows the
 *     warning message of an invalid coupon code.
 * (5) The message of the region of the estimate of the shipping is written into the field
 *     'address-zone' that does not exist on the page, the scenario validates the message of the
 *     field of the countries.
 * (6) The modal of the shipping methods of this build holds no 'Cancel' option, the scenario
 *     validates that the shipping is not applied when the modal is closed.
 * (7) The text of the shipping method holds the price with the tax of the tax class of the flat
 *     rate ('Flat Shipping Rate - $8.00'), the scenario validates the name of the shipping method.
 * (8) The build does not hold a valid coupon code, the scenarios of the coupon code create the
 *     coupon codes of the test data in the database before the scenario and they remove them
 *     afterwards.
 */
public class ShoppingCartTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final CartPage cartPage = new CartPage();
    private final HomePage homePage = new HomePage();
    private final ProductPage productPage = new ProductPage();
    private final SearchResultPage searchResultPage = new SearchResultPage();

    /** Existing product of the test data of the sheet 'Shopping Cart'. */
    private static final String PRODUCT_NAME = "iMac";

    /** Route of the 'Shopping Cart' page. */
    private static final String CART_ROUTE = "checkout/cart";

    /** Message of an empty cart. */
    private static final String EMPTY_CART_MESSAGE = "Your shopping cart is empty!";

    /** Message of the successful change of the cart. */
    private static final String CART_MODIFIED_MESSAGE = "Success: You have modified your shopping cart!";

    /** Message of the successful application of a coupon code. */
    private static final String COUPON_APPLIED_MESSAGE = "Success: Your coupon discount has been applied!";

    /** Warning message of a coupon code that is invalid, expired or that reached its usage limit. */
    private static final String COUPON_WARNING_MESSAGE =
            "Warning: Coupon is either invalid, expired or reached its usage limit!";

    /** Message of the successful application of the estimate of the shipping. */
    private static final String SHIPPING_APPLIED_MESSAGE = "Success: Your shipping estimate has been applied!";

    /** Message of the modal of the shipping methods. */
    private static final String SHIPPING_METHOD_MESSAGE =
            "Please select the preferred shipping method to use on this order.";

    /** Name of the shipping method of the build, the 'Flat Rate' extension is enabled. */
    private static final String SHIPPING_METHOD_NAME = "Flat Shipping Rate";

    /** Message of the field of the countries of the estimate of the shipping. */
    private static final String COUNTRY_ERROR_MESSAGE = "Please select a country!";

    /** Country of the test data of the sheet 'Shopping Cart'. */
    private static final String COUNTRY_NAME = "United States";

    /** Region of the test data of the sheet 'Shopping Cart'. */
    private static final String ZONE_NAME = "California";

    /** Post code of the test data of the sheet 'Shopping Cart'. */
    private static final String POSTCODE = "90007";

    /** Coupon code that the build does not hold. */
    private static final String INVALID_COUPON_CODE = "XYZ";

    /** Coupon code of the scenario with a valid coupon code, it is created for the scenario. */
    private static final String VALID_COUPON_CODE = "AUTOCPNVALID";

    /** Coupon code of the scenario with an expired coupon code, it is created for the scenario. */
    private static final String EXPIRED_COUPON_CODE = "AUTOCPNEXPIRED";

    /** Coupon code of the scenario with a coupon code that reached its usage limit. */
    private static final String USED_COUPON_CODE = "AUTOCPNUSED";

    /** Discount of the coupon codes of the test data, the amount of the discount. */
    private static final double COUPON_DISCOUNT = 10.00;

    // helpers

    /** Opens the storefront of the application. */
    private void openApplication() {
        commonPage.openApplication();
    }

    /** Searches the given keyword and opens the first product of the search results. */
    private void openProductPage(String keyword) {
        commonPage.searchFor(keyword);
        List<String> resultNames = searchResultPage.getResultNames();
        WebUI.verifyTrue(resultNames.size() > 0,
                "The search for '" + keyword + "' did not return any product: " + resultNames);
        searchResultPage.clickResultProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display page is not displayed");
    }

    /** Adds the product of the test data to the cart over the page of the product. */
    private void addProductToCart() {
        openProductPage(PRODUCT_NAME);
        productPage.clickAddToCartButton();
        String message = commonPage.getSuccessAlertTextWhenStable(15);
        WebUI.verifyTrue(WebUI.verifyContains(message, "Success: You have added"),
                "Unexpected success message of the 'Add to Cart' action: " + message);
    }

    /** Adds the product of the test data to the cart over the search results. */
    private void addProductToCartFromSearchResults() {
        commonPage.searchFor(PRODUCT_NAME);
        List<String> resultNames = searchResultPage.getResultNames();
        WebUI.verifyTrue(resultNames.size() > 0,
                "The search for '" + PRODUCT_NAME + "' did not return any product: " + resultNames);
        searchResultPage.clickAddToCartButton(1);
        String message = commonPage.getSuccessAlertTextWhenStable(15);
        WebUI.verifyTrue(WebUI.verifyContains(message, "Success: You have added"),
                "Unexpected success message of the 'Add to Cart' action: " + message);
    }

    /** Validates that the customer is on the 'Shopping Cart' page. */
    private void verifyCartPageIsDisplayed() {
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=" + CART_ROUTE),
                "The customer was not taken to the 'Shopping Cart' page, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(cartPage.isDisplayed(), "The 'Shopping Cart' page is not displayed");
    }

    /**
     * Creates a coupon code for a scenario of the test data.
     *
     * @param code code of the coupon
     * @param dateStart first day of the period of the coupon
     * @param dateEnd last day of the period of the coupon
     * @param usesTotal number of times the coupon can be used
     */
    private void createCoupon(String code, String dateStart, String dateEnd, int usesTotal) {
        String couponTable = DatabaseHelpers.getTableName("coupon");
        DatabaseHelpers.executeUpdate("INSERT INTO " + couponTable
                + " (name, code, type, discount, logged, shipping, total, date_start, date_end,"
                + " uses_total, uses_customer, status, date_added)"
                + " VALUES (?, ?, 'F', ?, 0, 0, 0, ?, ?, ?, 1, 1, NOW())",
                "Coupon code of the test data", code, COUPON_DISCOUNT, dateStart, dateEnd, usesTotal);
    }

    /**
     * Marks the coupon code as used, the coupon code reached its usage limit.
     *
     * @param code code of the coupon
     */
    private void markCouponAsUsed(String code) {
        String couponTable = DatabaseHelpers.getTableName("coupon");
        String couponHistoryTable = DatabaseHelpers.getTableName("coupon_history");
        String couponId = DatabaseHelpers.getSingleValue(
                "SELECT coupon_id FROM " + couponTable + " WHERE code = ?", code);
        DatabaseHelpers.executeUpdate("INSERT INTO " + couponHistoryTable
                + " (coupon_id, order_id, customer_id, amount, date_added) VALUES (?, 0, 0, ?, NOW())",
                couponId, COUPON_DISCOUNT);
    }

    /**
     * Removes the coupon code of the test data and its history from the database.
     *
     * @param code code of the coupon
     */
    private void deleteCoupon(String code) {
        String couponTable = DatabaseHelpers.getTableName("coupon");
        String couponHistoryTable = DatabaseHelpers.getTableName("coupon_history");
        String couponId = DatabaseHelpers.getSingleValue(
                "SELECT coupon_id FROM " + couponTable + " WHERE code = ?", code);
        if (couponId != null && !couponId.isBlank()) {
            DatabaseHelpers.executeUpdate("DELETE FROM " + couponHistoryTable + " WHERE coupon_id = ?", couponId);
            DatabaseHelpers.executeUpdate("DELETE FROM " + couponTable + " WHERE coupon_id = ?", couponId);
        }
    }

    /** Name of the image of a product, the size of the cached image is not part of the name. */
    private String getImageName(String source) {
        String fileName = source.substring(source.lastIndexOf('/') + 1);
        int separator = fileName.indexOf('-');
        return separator > 0 ? fileName.substring(0, separator) : fileName;
    }

    /** Number of the weight in the heading of the 'Shopping Cart' page, e.g. '5.00'. */
    private String getWeightOfHeading(String heading) {
        Matcher matcher = Pattern.compile("\\(([0-9.,]+)\\s*([a-zA-Z]+)\\)").matcher(heading);
        return matcher.find() ? matcher.group(1) : "";
    }

    // test cases

    @Test(description = "TC_SC_001 - Validate navigating to 'Shopping Cart' page from the Success message")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_001_navigateToShoppingCartFromSuccessMessage() {
        openApplication();
        addProductToCart();

        // ER-1 - the user is taken to the 'Shopping Cart' page
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();
    }

    @Test(description = "TC_SC_002 - Validate navigating to 'Shopping Cart' page from the 'Shopping Cart' header option")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_002_navigateToShoppingCartFromHeaderOption() {
        openApplication();
        addProductToCartFromSearchResults();

        // ER-1 - the user is taken to the 'Shopping Cart' page
        commonPage.clickCartLink();
        verifyCartPageIsDisplayed();
    }

    @Test(description = "TC_SC_003 - Validate navigating to 'Shopping Cart' page from the 'Site Map' footer page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_003_navigateToShoppingCartFromSiteMapPage() {
        openApplication();
        addProductToCartFromSearchResults();

        commonPage.clickFooterCustomerServiceLink("Site Map");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=information/sitemap"),
                "The Site Map page is not displayed, current URL: " + WebUI.getCurrentUrl());

        // ER-1 - the user is taken to the 'Shopping Cart' page
        commonPage.clickSiteMapCartLink();
        verifyCartPageIsDisplayed();
    }

    @Test(description = "TC_SC_004 - Validate the Cart button when there are no products added to the Shopping Cart")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SC_004_cartButtonWithAnEmptyCart() {
        openApplication();

        // ER-1 - the drop down of the black 'Cart' button shows the message of an empty cart
        commonPage.clickCartButton();
        WebUI.verifyTrue(commonPage.isCartDropdownEmptyMessageDisplayed(),
                "The drop down of the 'Cart' button of the header does not show the message of an empty cart");
        WebUI.verifyTrue(WebUI.verifyContains(commonPage.getCartDropdownEmptyMessage(), EMPTY_CART_MESSAGE),
                "Unexpected message of an empty cart: " + commonPage.getCartDropdownEmptyMessage());

        // ER-2 - the user is taken to the 'Home' page
        commonPage.clickCartLink();
        WebUI.verifyTrue(cartPage.isEmptyMessageDisplayed(),
                "The 'Shopping Cart' page does not show the message of an empty cart");
        WebUI.verifyTrue(WebUI.verifyContains(cartPage.getEmptyMessage(), EMPTY_CART_MESSAGE),
                "Unexpected message of an empty cart: " + cartPage.getEmptyMessage());
        cartPage.clickEmptyContinueButton();
        WebUI.verifyTrue(homePage.isDisplayed(), "The customer was not taken to the 'Home' page");
    }

    @Test(description = "TC_SC_005 - Validate navigating to 'Shopping Cart' page using the 'View Cart' option in the Cart block")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_005_navigateToShoppingCartWithTheViewCartOption() {
        openApplication();
        addProductToCartFromSearchResults();

        commonPage.clickCartButton();
        WebUI.verifyTrue(commonPage.isViewCartLinkDisplayed(),
                "The drop down of the 'Cart' button of the header does not hold the 'View Cart' option");

        // ER-1 - the user is taken to the 'Shopping Cart' page
        commonPage.clickViewCartLink();
        verifyCartPageIsDisplayed();
    }

    @Test(description = "TC_SC_006 - Validate the weight of the Product in the 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_006_weightOfTheProductInTheShoppingCart() {
        openApplication();
        openProductPage(PRODUCT_NAME);
        String productCode = productPage.getProductCode();
        productPage.clickAddToCartButton();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        // ER-1 - the correct weight of the product is displayed in the 'Shopping Cart' page
        String heading = cartPage.getHeading();
        String weight = getWeightOfHeading(heading);
        WebUI.verifyTrue(!weight.isEmpty(),
                "The heading of the 'Shopping Cart' page does not hold the weight of the cart: " + heading);
        String productTable = DatabaseHelpers.getTableName("product");
        String expectedWeight = DatabaseHelpers.getSingleValue(
                "SELECT weight FROM " + productTable + " WHERE model = ?", productCode);
        WebUI.verifyTrue(expectedWeight != null && !expectedWeight.isBlank(),
                "The product '" + productCode + "' was not found in the database");
        WebUI.verifyTrue(Math.abs(Double.parseDouble(expectedWeight) - Double.parseDouble(weight)) < 0.01,
                "Unexpected weight of the product in the 'Shopping Cart' page: " + weight
                        + ", the weight of the product is " + expectedWeight);
    }

    @Test(description = "TC_SC_007 - Validate Image, Name, Model, Quantity, Unit Price and Total of the Product in the 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_007_detailsOfTheProductInTheShoppingCart() {
        openApplication();
        openProductPage(PRODUCT_NAME);
        String productName = productPage.getName();
        String productCode = productPage.getProductCode();
        String productPrice = productPage.getPrice();
        String productImage = productPage.getMainImageSource();
        productPage.clickAddToCartButton();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        // ER-1 - the correct image, name, model, quantity, unit price and total are displayed
        WebUI.verifyTrue(WebUI.verifyEquals(getImageName(cartPage.getProductImageSource(1)),
                        getImageName(productImage)),
                "Unexpected image of the product in the 'Shopping Cart' page: "
                        + cartPage.getProductImageSource(1));
        WebUI.verifyTrue(WebUI.verifyEquals(cartPage.getProductNames().get(0).trim(), productName),
                "Unexpected name of the product in the 'Shopping Cart' page: "
                        + cartPage.getProductNames().get(0));
        WebUI.verifyTrue(WebUI.verifyEquals(cartPage.getProductModel(1), productCode),
                "Unexpected model of the product in the 'Shopping Cart' page: " + cartPage.getProductModel(1));
        WebUI.verifyTrue(WebUI.verifyEquals(cartPage.getQuantity(1), "1"),
                "Unexpected quantity of the product in the 'Shopping Cart' page: " + cartPage.getQuantity(1));
        WebUI.verifyTrue(WebUI.verifyEquals(cartPage.getUnitPrice(1), productPrice),
                "Unexpected unit price of the product in the 'Shopping Cart' page: " + cartPage.getUnitPrice(1));
        WebUI.verifyTrue(WebUI.verifyEquals(cartPage.getProductTotal(1), productPrice),
                "Unexpected total of the product in the 'Shopping Cart' page: " + cartPage.getProductTotal(1));
    }

    @Test(description = "TC_SC_008 - Validate updating the quantity of the Product in the 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_008_updateTheQuantityOfTheProduct() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        cartPage.setQuantity(1, "3");
        cartPage.clickUpdateButton(1);

        // ER-1 - the success message of the change of the cart is displayed
        String message = commonPage.getSuccessAlertTextWhenStable(15);
        WebUI.verifyTrue(WebUI.verifyContains(message, CART_MODIFIED_MESSAGE),
                "Unexpected success message of the change of the cart: " + message);

        WebUI.verifyTrue(cartPage.waitForQuantity(1, "3", 15),
                "The quantity of the product was not updated: " + cartPage.getQuantity(1));
    }

    @Test(description = "TC_SC_009 - Validate updating the quantity of the Product in the 'Shopping Cart' page to a negative or zero or a non-numerical value", dataProvider = "invalidQuantities")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SC_009_updateTheQuantityOfTheProductWithAnInvalidValue(String quantity) {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        cartPage.setQuantity(1, quantity);
        cartPage.clickUpdateButton(1);

        // ER-1 - the application does not show a warning message for an invalid quantity, the
        // invalid value is not applied to the product of the cart (deviation of the installed
        // build, the application removes the product from the cart).
        cartPage.waitForProductCount(0, 5);
        boolean invalidQuantityApplied = cartPage.getProductCount() > 0
                && quantity.equals(cartPage.getQuantity(1));
        WebUI.verifyTrue(!invalidQuantityApplied,
                "The invalid quantity was applied to the product of the cart: " + quantity);
    }

    /** Values of the quantity that the application has to reject. */
    @DataProvider(name = "invalidQuantities")
    public Object[][] invalidQuantities() {
        return new Object[][]{{"0"}, {"-2"}, {"abc"}};
    }

    @Test(description = "TC_SC_010 - Validate removing the item from 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_010_removeTheItemFromTheShoppingCart() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        cartPage.clickRemoveButton(1);

        // ER-1 - the product is removed from the 'Shopping Cart' page
        WebUI.verifyTrue(cartPage.waitForProductCount(0, 15),
                "The product was not removed from the 'Shopping Cart' page");
        WebUI.verifyTrue(cartPage.isEmptyMessageDisplayed(),
                "The 'Shopping Cart' page does not show the message of an empty cart");
    }

    @Test(description = "TC_SC_011 - Validate Page Heading, Page Title and Page URL of 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SC_011_headingTitleAndUrlOfTheShoppingCartPage() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        // ER-1 - the correct page heading, page title and page URL are displayed
        WebUI.verifyTrue(WebUI.verifyContains(cartPage.getHeading(), "Shopping Cart"),
                "Unexpected heading of the 'Shopping Cart' page: " + cartPage.getHeading());
        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle(), "Shopping Cart"),
                "Unexpected title of the 'Shopping Cart' page: " + WebUI.getPageTitle());
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=" + CART_ROUTE),
                "Unexpected URL of the 'Shopping Cart' page: " + WebUI.getCurrentUrl());
    }

    @Test(description = "TC_SC_012 - Validate the way back to the 'Home' page of the 'Shopping Cart' page (deviation: the page shows no breadcrumb)")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SC_012_wayBackToTheHomePageOfTheShoppingCart() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        // ER-1 - the 'Shopping Cart' page shows no breadcrumb in this build, the way back to the
        // 'Home' page is offered by the 'Continue Shopping' option
        WebUI.verifyTrue(cartPage.isContinueShoppingLinkDisplayed(),
                "The 'Shopping Cart' page does not offer the way back to the 'Home' page");
        cartPage.clickContinueShoppingLink();
        WebUI.verifyTrue(homePage.isDisplayed(), "The customer was not taken to the 'Home' page");
    }

    @Test(description = "TC_SC_013 - Validate Coupon code functionality in the 'Shopping Cart' page by providing a valid coupon code")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_013_applyAValidCouponCode() {
        createCoupon(VALID_COUPON_CODE, LocalDate.now().minusDays(1).toString(),
                LocalDate.now().plusDays(1).toString(), 5);
        try {
            openApplication();
            addProductToCart();
            commonPage.clickAddToCartSuccessCartLink();
            verifyCartPageIsDisplayed();
            String totalBeforeCoupon = cartPage.getTotal();

            cartPage.clickCouponSectionButton();
            cartPage.setCouponCode(VALID_COUPON_CODE);
            cartPage.clickApplyCouponButton();

            // ER-1 - the coupon code is applied and the price details change
            String message = commonPage.getSuccessAlertTextWhenStable(15);
            WebUI.verifyTrue(WebUI.verifyContains(message, COUPON_APPLIED_MESSAGE),
                    "Unexpected success message of the coupon code: " + message);
            WebUI.verifyTrue(cartPage.getTotalRowTitles().stream()
                            .anyMatch(title -> title.contains("Coupon (" + VALID_COUPON_CODE + ")")),
                    "The coupon code is not displayed in the totals of the cart: "
                            + cartPage.getTotalRowTitles());
            WebUI.verifyTrue(!cartPage.getTotal().equals(totalBeforeCoupon),
                    "The total of the cart did not change after the coupon code was applied: "
                            + cartPage.getTotal());
        } finally {
            deleteCoupon(VALID_COUPON_CODE);
        }
    }

    @Test(description = "TC_SC_014 - Validate Coupon code application in the 'Shopping Cart' page by providing an invalid coupon code")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SC_014_applyAnInvalidCouponCode() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        cartPage.clickCouponSectionButton();
        cartPage.setCouponCode(INVALID_COUPON_CODE);
        cartPage.clickApplyCouponButton();

        // ER-1 - the warning message of an invalid coupon code is displayed
        WebUI.verifyTrue(commonPage.isPageAlertDangerDisplayed(),
                "The warning message of an invalid coupon code is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(commonPage.getPageAlertDangerText(), COUPON_WARNING_MESSAGE),
                "Unexpected warning message of an invalid coupon code: "
                        + commonPage.getPageAlertDangerText());
    }

    @Test(description = "TC_SC_015 - Validate Coupon code functionality in the 'Shopping Cart' page by providing a valid coupon code which got expired")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SC_015_applyAnExpiredCouponCode() {
        createCoupon(EXPIRED_COUPON_CODE, LocalDate.now().minusDays(10).toString(),
                LocalDate.now().minusDays(5).toString(), 5);
        try {
            openApplication();
            addProductToCart();
            commonPage.clickAddToCartSuccessCartLink();
            verifyCartPageIsDisplayed();

            cartPage.clickCouponSectionButton();
            cartPage.setCouponCode(EXPIRED_COUPON_CODE);
            cartPage.clickApplyCouponButton();

            // ER-1 - the warning message of an expired coupon code is displayed
            WebUI.verifyTrue(commonPage.isPageAlertDangerDisplayed(),
                    "The warning message of an expired coupon code is not displayed");
            WebUI.verifyTrue(WebUI.verifyContains(commonPage.getPageAlertDangerText(), COUPON_WARNING_MESSAGE),
                    "Unexpected warning message of an expired coupon code: "
                            + commonPage.getPageAlertDangerText());
        } finally {
            deleteCoupon(EXPIRED_COUPON_CODE);
        }
    }

    @Test(description = "TC_SC_016 - Validate Coupon code functionality in the 'Shopping Cart' page by providing a valid coupon code which has reached its usage limit")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SC_016_applyACouponCodeThatReachedItsUsageLimit() {
        createCoupon(USED_COUPON_CODE, LocalDate.now().minusDays(1).toString(),
                LocalDate.now().plusDays(1).toString(), 1);
        markCouponAsUsed(USED_COUPON_CODE);
        try {
            openApplication();
            addProductToCart();
            commonPage.clickAddToCartSuccessCartLink();
            verifyCartPageIsDisplayed();

            cartPage.clickCouponSectionButton();
            cartPage.setCouponCode(USED_COUPON_CODE);
            cartPage.clickApplyCouponButton();

            // ER-1 - the warning message of a coupon code that reached its usage limit is displayed
            WebUI.verifyTrue(commonPage.isPageAlertDangerDisplayed(),
                    "The warning message of a coupon code that reached its usage limit is not displayed");
            WebUI.verifyTrue(WebUI.verifyContains(commonPage.getPageAlertDangerText(), COUPON_WARNING_MESSAGE),
                    "Unexpected warning message of a coupon code that reached its usage limit: "
                            + commonPage.getPageAlertDangerText());
        } finally {
            deleteCoupon(USED_COUPON_CODE);
        }
    }

    @Test(description = "TC_SC_017 - Validate Coupon code functionality in the 'Shopping Cart' page by not providing any coupon code")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SC_017_applyNoCouponCode() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        cartPage.clickCouponSectionButton();
        cartPage.setCouponCode("");
        cartPage.clickApplyCouponButton();

        // ER-1 - the warning message of an empty coupon code is displayed, the application of this
        // build shows the warning message of an invalid coupon code (deviation of the installed
        // build, the build does not hold the message of an empty coupon code).
        WebUI.verifyTrue(commonPage.isPageAlertDangerDisplayed(),
                "The warning message of an empty coupon code is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(commonPage.getPageAlertDangerText(), COUPON_WARNING_MESSAGE),
                "Unexpected warning message of an empty coupon code: "
                        + commonPage.getPageAlertDangerText());
    }

    @Test(description = "TC_SC_018 - Validate Closing the Warning message in the 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SC_018_closeTheWarningMessage() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        cartPage.clickCouponSectionButton();
        cartPage.setCouponCode(INVALID_COUPON_CODE);
        cartPage.clickApplyCouponButton();
        WebUI.verifyTrue(commonPage.isPageAlertDangerDisplayed(),
                "The warning message of an invalid coupon code is not displayed");

        // ER-1 - the warning message disappears
        commonPage.clickPageAlertCloseButton();
        WebUI.verifyTrue(commonPage.isPageAlertDangerClosed(),
                "The warning message of the page is still displayed after it was closed");
    }

    @Test(description = "TC_SC_019 - Validate Coupon code functionality in the 'Shopping Cart' page is having Placeholder")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SC_019_placeholderOfTheCouponCodeField() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        // ER-1 - the proper placeholder text is displayed inside the text field
        cartPage.clickCouponSectionButton();
        WebUI.verifyTrue(WebUI.verifyEquals(cartPage.getCouponPlaceholder(), "Enter your coupon here"),
                "Unexpected placeholder of the field of the coupon code: " + cartPage.getCouponPlaceholder());
    }

    @Test(description = "TC_SC_020 - Validate Estimate Shipping and Taxes functionality in the 'Shopping Cart' page by providing all mandatory fields")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_020_estimateShippingWithTheMandatoryFields() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        cartPage.clickShippingSectionButton();
        cartPage.selectCountry(COUNTRY_NAME);
        cartPage.selectZone(ZONE_NAME);
        cartPage.clickGetQuotesButton();

        // ER-1 - the dialog with the shipping methods is displayed
        WebUI.verifyTrue(cartPage.isShippingModalDisplayed(),
                "The dialog with the shipping methods is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(cartPage.getShippingModalText(), SHIPPING_METHOD_MESSAGE),
                "Unexpected text of the dialog with the shipping methods: " + cartPage.getShippingModalText());

        // ER-2 - the shipping method is displayed and it is not selected by default
        WebUI.verifyTrue(cartPage.getShippingMethodLabels().stream()
                        .anyMatch(label -> label.contains(SHIPPING_METHOD_NAME)),
                "The dialog with the shipping methods does not hold the shipping method: "
                        + cartPage.getShippingMethodLabels());
        WebUI.verifyTrue(!cartPage.isShippingMethodSelected(1),
                "The shipping method is selected by default");

        // ER-3 - the success message of the estimate of the shipping is displayed
        cartPage.selectShippingMethod(1);
        cartPage.clickApplyShippingButton();
        String message = commonPage.getSuccessAlertTextWhenStable(15);
        WebUI.verifyTrue(WebUI.verifyContains(message, SHIPPING_APPLIED_MESSAGE),
                "Unexpected success message of the estimate of the shipping: " + message);

        // ER-4 - the shipping method is displayed and it is added to the total price
        WebUI.verifyTrue(cartPage.getTotalRowTitles().stream()
                        .anyMatch(title -> title.contains(SHIPPING_METHOD_NAME)),
                "The shipping method is not displayed in the totals of the cart: "
                        + cartPage.getTotalRowTitles());
    }

    @Test(description = "TC_SC_021 - Validate Estimate Shipping and Taxes functionality in the 'Shopping Cart' page by providing all the fields")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_021_estimateShippingWithAllTheFields() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        cartPage.clickShippingSectionButton();
        cartPage.selectCountry(COUNTRY_NAME);
        cartPage.selectZone(ZONE_NAME);
        cartPage.setPostcode(POSTCODE);
        cartPage.clickGetQuotesButton();

        // ER-1 - the dialog with the shipping methods is displayed
        WebUI.verifyTrue(cartPage.isShippingModalDisplayed(),
                "The dialog with the shipping methods is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(cartPage.getShippingModalText(), SHIPPING_METHOD_MESSAGE),
                "Unexpected text of the dialog with the shipping methods: " + cartPage.getShippingModalText());

        // ER-2 - the shipping method is displayed and it is not selected by default
        WebUI.verifyTrue(cartPage.getShippingMethodLabels().stream()
                        .anyMatch(label -> label.contains(SHIPPING_METHOD_NAME)),
                "The dialog with the shipping methods does not hold the shipping method: "
                        + cartPage.getShippingMethodLabels());
        WebUI.verifyTrue(!cartPage.isShippingMethodSelected(1),
                "The shipping method is selected by default");

        // ER-3 - the success message of the estimate of the shipping is displayed
        cartPage.selectShippingMethod(1);
        cartPage.clickApplyShippingButton();
        String message = commonPage.getSuccessAlertTextWhenStable(15);
        WebUI.verifyTrue(WebUI.verifyContains(message, SHIPPING_APPLIED_MESSAGE),
                "Unexpected success message of the estimate of the shipping: " + message);

        // ER-4 - the shipping method is displayed and it is added to the total price
        WebUI.verifyTrue(cartPage.getTotalRowTitles().stream()
                        .anyMatch(title -> title.contains(SHIPPING_METHOD_NAME)),
                "The shipping method is not displayed in the totals of the cart: "
                        + cartPage.getTotalRowTitles());
    }

    @Test(description = "TC_SC_022 - Validate Estimate Shipping and Taxes functionality in the 'Shopping Cart' page by not providing anything")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SC_022_estimateShippingWithoutAnyField() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        cartPage.clickShippingSectionButton();
        cartPage.selectEmptyCountry();
        cartPage.clickGetQuotesButton();

        // ER-1 - the field level message of the country is displayed, the message of the region of
        // the build is written into a field of the page that does not exist (deviation of the
        // installed build).
        WebUI.verifyTrue(WebUI.verifyEquals(cartPage.getCountryError(), COUNTRY_ERROR_MESSAGE),
                "Unexpected message of the field of the countries: " + cartPage.getCountryError());
        WebUI.verifyTrue(cartPage.isShippingModalNotDisplayed(),
                "The dialog with the shipping methods is displayed although no field was filled");
    }

    @Test(description = "TC_SC_023 - Validate Estimate Shipping and Taxes functionality in the 'Shopping Cart' page is not applied on cancelling")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SC_023_estimateShippingIsNotAppliedWhenTheDialogIsClosed() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();
        String totalBeforeEstimate = cartPage.getTotal();

        cartPage.clickShippingSectionButton();
        cartPage.selectCountry(COUNTRY_NAME);
        cartPage.selectZone(ZONE_NAME);
        cartPage.setPostcode(POSTCODE);
        cartPage.clickGetQuotesButton();

        // ER-1 - the dialog with the shipping methods is displayed
        WebUI.verifyTrue(cartPage.isShippingModalDisplayed(),
                "The dialog with the shipping methods is not displayed");
        WebUI.verifyTrue(cartPage.getShippingMethodLabels().stream()
                        .anyMatch(label -> label.contains(SHIPPING_METHOD_NAME)),
                "The dialog with the shipping methods does not hold the shipping method: "
                        + cartPage.getShippingMethodLabels());

        // ER-2 - the dialog of the build holds no 'Cancel' option, the dialog is closed with the
        // option that closes it
        cartPage.closeShippingModal();

        // ER-3 - the estimated shipping and taxes are not applied
        WebUI.verifyTrue(cartPage.getTotalRowTitles().stream()
                        .noneMatch(title -> title.contains(SHIPPING_METHOD_NAME)),
                "The shipping method was applied although the dialog was closed: "
                        + cartPage.getTotalRowTitles());
        WebUI.verifyTrue(WebUI.verifyEquals(cartPage.getTotal(), totalBeforeEstimate),
                "The total of the cart changed although the dialog was closed: " + cartPage.getTotal());
    }

    @Test(description = "TC_SC_024 - Validate Estimate Shipping and Taxes functionality in the 'Shopping Cart' page for Placeholder")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SC_024_placeholderOfThePostCodeField() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        // ER-1 - the proper placeholder text is displayed inside the text field
        cartPage.clickShippingSectionButton();
        WebUI.verifyTrue(WebUI.verifyEquals(cartPage.getPostcodePlaceholder(), "Post Code"),
                "Unexpected placeholder of the field of the post code: " + cartPage.getPostcodePlaceholder());
    }

    @Test(description = "TC_SC_025 - Validate Checkout from 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_025_checkoutFromTheShoppingCartPage() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        // ER-1 - the user is taken to the 'Checkout' page
        WebUI.verifyTrue(cartPage.isCheckoutButtonDisplayed(),
                "The 'Checkout' button of the 'Shopping Cart' page is not displayed");
        cartPage.clickCheckoutButton();
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=checkout/checkout"),
                "The customer was not taken to the 'Checkout' page, current URL: " + WebUI.getCurrentUrl());
    }

    @Test(description = "TC_SC_026 - Continue shopping from the 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SC_026_continueShoppingFromTheShoppingCartPage() {
        openApplication();
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();

        // ER-1 - the user is taken to the 'Home' page
        cartPage.clickContinueShoppingLink();
        WebUI.verifyTrue(homePage.isDisplayed(), "The customer was not taken to the 'Home' page");
    }
}
