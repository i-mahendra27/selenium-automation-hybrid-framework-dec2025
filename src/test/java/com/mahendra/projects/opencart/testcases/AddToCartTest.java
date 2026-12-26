package com.mahendra.projects.opencart.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.CommonPageOpenCart;
import com.mahendra.projects.opencart.pages.account.AccountPage;
import com.mahendra.projects.opencart.pages.cart.CartPage;
import com.mahendra.projects.opencart.pages.category.CategoryPage;
import com.mahendra.projects.opencart.pages.compare.ComparePage;
import com.mahendra.projects.opencart.pages.home.HomePage;
import com.mahendra.projects.opencart.pages.product.ProductPage;
import com.mahendra.projects.opencart.pages.search.SearchResultPage;
import com.mahendra.projects.opencart.pages.wishlist.WishListPage;
import org.testng.annotations.Test;

import java.util.List;

/*
 * TS_008 - Add to Cart (TC_ATC_001 ... TC_ATC_008).
 *
 * The scenario TC_ATC_009 (the 'Add to Cart' functionality in all the supported environments) is
 * not automated, it is marked as 'Manual' in the column 'Test Type' of the sheet 'Add to Cart'.
 *
 * Deviations of the installed build:
 * (1) The 'Add to Cart' option of the products of a listing (search results, category pages,
 *     'Featured' section of the Home page and 'Related Products' section of the Product page)
 *     is located with its 'formaction', the 'title' attribute of the option is moved to the
 *     'aria-label' attribute by the tool tip of the theme as soon as the option is hovered.
 * (2) The 'View Cart' option of the drop down of the black 'Cart' button of the header is the
 *     link to the 'Shopping Cart' page, the drop down is filled with an Ajax call of the route
 *     'common/cart.info' after every change of the cart.
 */
public class AddToCartTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final CartPage cartPage = new CartPage();
    private final CategoryPage categoryPage = new CategoryPage();
    private final ComparePage comparePage = new ComparePage();
    private final HomePage homePage = new HomePage();
    private final ProductPage productPage = new ProductPage();
    private final SearchResultPage searchResultPage = new SearchResultPage();
    private final WishListPage wishListPage = new WishListPage();
    private final AccountPage accountPage = new AccountPage();

    /** Existing product of the test data of the sheet 'Add to Cart'. */
    private static final String PRODUCT_NAME = "iMac";

    /** Existing product of the test data of the sheet 'Add to Cart' (the product of the related products). */
    private static final String RELATED_PRODUCT_NAME = "Apple Cinema 30";

    /** Text of the sub category of the 'Desktops' menu of the header. */
    private static final String MAC_SUB_CATEGORY = "Mac (";

    /** First part of the success message of the 'Add to Cart' action. */
    private static final String SUCCESS_MESSAGE_PREFIX = "Success: You have added";

    /** Last part of the success message of the 'Add to Cart' action. */
    private static final String SUCCESS_MESSAGE_SUFFIX = "to your shopping cart!";

    /** Route of the 'Shopping Cart' page. */
    private static final String CART_ROUTE = "checkout/cart";

    /** Text of the 'Add to Cart' option of the product. */
    private static final String ADD_TO_CART_BUTTON_TEXT = "Add to Cart";

    /** Default quantity of the product of the 'Product Display' page. */
    private static final String DEFAULT_QUANTITY = "1";

    // helpers

    /** Opens the storefront and logs in with the test account. */
    private void openApplicationAndLogin() {
        commonPage.openApplication();
        commonPage.loginAsTestAccount();
        // The pages of the customer hold the customer token of the session in their links, the
        // login is only finished when the 'My Account' page is displayed.
        WebUI.verifyTrue(accountPage.isDisplayed(), "The customer is not logged in");
    }

    /** Removes every product of the wish list of the test account. */
    private void clearWishList() {
        commonPage.clickWishListLink();
        int productCount = wishListPage.getProductCount();
        while (productCount > 0) {
            wishListPage.clickRemoveButton(1);
            wishListPage.waitForProductCount(productCount - 1, 15);
            productCount = wishListPage.getProductCount();
        }
    }

    /**
     * Searches the given keyword and returns the name of the product at the given position.
     *
     * @param keyword search criteria
     * @param position position of the product in the search results (1 based)
     * @return name of the product
     */
    private String searchProduct(String keyword, int position) {
        commonPage.searchFor(keyword);
        List<String> resultNames = searchResultPage.getResultNames();
        WebUI.verifyTrue(resultNames.size() >= position,
                "The search for '" + keyword + "' did not return " + position + " product(s): " + resultNames);
        return resultNames.get(position - 1).trim();
    }

    /** Validates the success message of the 'Add to Cart' action. */
    private void verifyAddToCartSuccessMessage(String productName) {
        // The application removes the success message of the page when the next Ajax call of the
        // page is done, the text of the message is read again when that happens.
        String successMessage = commonPage.getSuccessAlertTextWhenStable(15);
        WebUI.verifyTrue(!successMessage.isBlank(),
                "The success message of the 'Add to Cart' action is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, SUCCESS_MESSAGE_PREFIX),
                "Unexpected success message of the 'Add to Cart' action: " + successMessage);
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, productName),
                "The success message does not hold the name of the product: " + successMessage);
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, SUCCESS_MESSAGE_SUFFIX),
                "Unexpected success message of the 'Add to Cart' action: " + successMessage);
    }

    /** Validates that the customer is on the 'Shopping Cart' page. */
    private void verifyCartPageIsDisplayed() {
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=" + CART_ROUTE),
                "The customer was not taken to the 'Shopping Cart' page, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(cartPage.isDisplayed(), "The 'Shopping Cart' page is not displayed");
    }

    /** Validates that the 'Shopping Cart' page holds the given product. */
    private void verifyProductIsInCart(String productName) {
        List<String> cartProductNames = cartPage.getProductNames();
        WebUI.verifyTrue(cartProductNames.stream().anyMatch(name -> name.contains(productName)),
                "The product '" + productName + "' is not displayed in the 'Shopping Cart' page: " + cartProductNames);
    }

    // test cases
    @Test(description = "TC_ATC_001 - Validate adding the product to Cart from 'Product Display' Page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_ATC_001_addProductFromProductDisplayPage() {
        commonPage.openApplication();
        searchProduct(PRODUCT_NAME, 1);
        searchResultPage.clickResultProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display page is not displayed");

        String productName = productPage.getName();
        productPage.clickAddToCartButton();

        // ER-1 - the success message of the 'Add to Cart' action
        verifyAddToCartSuccessMessage(productName);

        // ER-2 - the 'shopping cart!' link of the success message leads to the 'Shopping Cart' page
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();
        verifyProductIsInCart(productName);
    }

    @Test(description = "TC_ATC_002 - Validate adding the product to Cart from 'Wish List' Page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_ATC_002_addProductFromWishListPage() {
        openApplicationAndLogin();
        clearWishList();

        // Pre-requisite of the scenario - the product is added to the wish list of the customer
        String productName = searchProduct(PRODUCT_NAME, 1);
        searchResultPage.clickWishListButton(1);

        commonPage.clickWishListLink();
        WebUI.verifyTrue(wishListPage.isDisplayed(), "The 'My Wishlist' page is not displayed");
        WebUI.verifyTrue(wishListPage.getProductNames().stream().anyMatch(name -> name.contains(productName)),
                "The product '" + productName + "' is not displayed in the 'My Wishlist' page: "
                        + wishListPage.getProductNames());

        wishListPage.clickAddToCartButton(1);

        // ER-1 - the success message of the 'Add to Cart' action
        verifyAddToCartSuccessMessage(productName);

        // ER-2 - the 'Shopping Cart' option of the header leads to the 'Shopping Cart' page
        commonPage.clickCartLink();
        verifyCartPageIsDisplayed();
        verifyProductIsInCart(productName);

        // The wish list of the test account is emptied again for the other scenarios
        clearWishList();
    }

    @Test(description = "TC_ATC_003 - Validate adding the product to Cart from Search Results Page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_ATC_003_addProductFromSearchResultsPage() {
        commonPage.openApplication();
        String productName = searchProduct(PRODUCT_NAME, 1);

        searchResultPage.clickAddToCartButton(1);

        // ER-1 - the success message of the 'Add to Cart' action
        verifyAddToCartSuccessMessage(productName);

        // the black 'Cart' button of the header opens the drop down with the 'View Cart' option
        commonPage.clickCartButton();
        WebUI.verifyTrue(commonPage.isViewCartLinkDisplayed(),
                "The drop down of the 'Cart' button of the header does not hold the 'View Cart' option");
        commonPage.clickViewCartLink();

        // ER-2 - the product is displayed in the 'Shopping Cart' page
        verifyCartPageIsDisplayed();
        verifyProductIsInCart(productName);
    }

    @Test(description = "TC_ATC_004 - Validate adding the product to Cart from the Related Products section of the Product Display Page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_ATC_004_addProductFromRelatedProductsSection() {
        commonPage.openApplication();
        searchProduct(RELATED_PRODUCT_NAME, 1);
        searchResultPage.clickResultProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display page is not displayed");
        WebUI.verifyTrue(productPage.isRelatedProductsDisplayed(),
                "The 'Related Products' section of the Product Display page is not displayed");

        String relatedProductName = productPage.getRelatedProductName(1);
        productPage.clickRelatedAddToCartButton(1);

        // ER-1 - the success message of the 'Add to Cart' action
        verifyAddToCartSuccessMessage(relatedProductName);

        // ER-2 - the 'shopping cart!' link of the success message leads to the 'Shopping Cart' page
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();
        verifyProductIsInCart(relatedProductName);
    }

    @Test(description = "TC_ATC_005 - Validate adding the product to Cart from the Products displayed in the category or sub-category page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_ATC_005_addProductFromCategoryPage() {
        commonPage.openApplication();
        categoryPage.clickShowAllDesktops();
        categoryPage.clickLeftColumnCategory(MAC_SUB_CATEGORY);
        WebUI.verifyTrue(categoryPage.isDisplayed(), "The category page is not displayed");
        WebUI.verifyTrue(categoryPage.getProductCount() > 0,
                "The sub category page does not hold any product");

        String productName = categoryPage.getProductName(1);
        categoryPage.clickAddToCartButton(1);

        // ER-1 - the success message of the 'Add to Cart' action
        verifyAddToCartSuccessMessage(productName);

        // ER-2 - the 'shopping cart!' link of the success message leads to the 'Shopping Cart' page
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();
        verifyProductIsInCart(productName);
    }

    @Test(description = "TC_ATC_006 - Validate adding the product to Cart from the Products displayed in the 'Featured' section of Home page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_ATC_006_addProductFromFeaturedSectionOfHomePage() {
        commonPage.openApplication();
        WebUI.verifyTrue(homePage.isDisplayed(), "The Home page is not displayed");

        String productName = homePage.getFeaturedProductName(1);
        homePage.clickFeaturedAddToCartButton(1);

        // ER-1 - the success message of the 'Add to Cart' action
        verifyAddToCartSuccessMessage(productName);

        // ER-2 - the 'shopping cart!' link of the success message leads to the 'Shopping Cart' page
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();
        verifyProductIsInCart(productName);
    }

    @Test(description = "TC_ATC_007 - Validate adding the product to Cart from 'Product Comparison' Page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_ATC_007_addProductFromProductComparisonPage() {
        commonPage.openApplication();
        String productName = searchProduct(PRODUCT_NAME, 1);

        // Pre-requisite of the scenario - the product is added to the comparison list
        searchResultPage.clickCompareButton(1);
        // The application adds the product with an Ajax call, the comparison list is only filled
        // when that call is done. The success message of the action waits for it.
        String compareMessage = commonPage.getSuccessAlertTextWhenStable(15);
        WebUI.verifyTrue(WebUI.verifyContains(compareMessage, "product comparison"),
                "Unexpected success message of the comparison list: " + compareMessage);

        searchResultPage.clickCompareLink();
        WebUI.verifyTrue(comparePage.isDisplayed(), "The Product Compare page is not displayed");

        comparePage.clickAddToCartButton(1);

        // ER-1 - the success message of the 'Add to Cart' action
        verifyAddToCartSuccessMessage(productName);

        // ER-2 - the 'shopping cart!' link of the success message leads to the 'Shopping Cart' page
        commonPage.clickAddToCartSuccessCartLink();
        verifyCartPageIsDisplayed();
        verifyProductIsInCart(productName);
    }

    @Test(description = "TC_ATC_008 - Validate the UI of 'Add to Cart' functionality")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_ATC_008_uiOfAddToCartFunctionality() {
        commonPage.openApplication();
        searchProduct(PRODUCT_NAME, 1);
        searchResultPage.clickResultProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display page is not displayed");

        // ER-1 - the UI of the 'Add to Cart' functionality
        WebUI.verifyTrue(productPage.isAddToCartFormDisplayed(),
                "The form of the 'Add to Cart' option of the product is not displayed");
        WebUI.verifyTrue(productPage.isAddToCartButtonDisplayed(),
                "The 'Add to Cart' option of the product is not displayed");
        WebUI.verifyTrue(productPage.isAddToCartButtonEnabled(),
                "The 'Add to Cart' option of the product is not enabled");
        WebUI.verifyTrue(WebUI.verifyEquals(productPage.getAddToCartButtonText(), ADD_TO_CART_BUTTON_TEXT),
                "Unexpected text of the 'Add to Cart' option of the product: "
                        + productPage.getAddToCartButtonText());
        WebUI.verifyTrue(productPage.isQuantityInputDisplayed(),
                "The quantity field of the product is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(productPage.getQuantity(), DEFAULT_QUANTITY),
                "Unexpected default quantity of the product: " + productPage.getQuantity());
    }
}
