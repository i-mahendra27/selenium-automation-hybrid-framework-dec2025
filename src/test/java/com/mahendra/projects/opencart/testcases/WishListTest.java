package com.mahendra.projects.opencart.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.CommonPageOpenCart;
import com.mahendra.projects.opencart.pages.account.AccountPage;
import com.mahendra.projects.opencart.pages.category.CategoryPage;
import com.mahendra.projects.opencart.pages.home.HomePage;
import com.mahendra.projects.opencart.pages.product.ProductPage;
import com.mahendra.projects.opencart.pages.search.SearchResultPage;
import com.mahendra.projects.opencart.pages.wishlist.WishListPage;
import org.testng.annotations.Test;

import java.util.List;

/*
 * TS_009 - Wish List (TC_WL_002 ... TC_WL_018).
 *
 * The scenarios TC_WL_019 (the UI of the Wish List functionality against the UI checklist of the
 * reference document) and TC_WL_020 (the Wish List functionality in all the supported environments)
 * are not automated, they are marked as 'Manual' in the column 'Test Type' of the sheet 'Wish List'.
 *
 * Deviations of the installed build:
 * (1) The page is called 'My Wishlist' (title and heading), the scenario uses 'My Wish List'.
 * (2) The 'Remove' option of a product shows the message 'Success: You have removed an item from
 *     your wishlist' and not the message 'Success: You have modified your wish list!' of the
 *     scenario.
 * (3) The customer pages need the 'customer_token' of the session, they are opened with the
 *     'Wish List' option of the header and not with a URL without the token.
 */
public class WishListTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final WishListPage wishListPage = new WishListPage();
    private final ProductPage productPage = new ProductPage();
    private final SearchResultPage searchResultPage = new SearchResultPage();
    private final HomePage homePage = new HomePage();
    private final CategoryPage categoryPage = new CategoryPage();
    private final AccountPage accountPage = new AccountPage();

    /** Existing product of the test data of the sheet 'Wish List'. */
    private static final String PRODUCT_NAME = "iMac";

    /** Search criteria that matches more than one product of the store. */
    private static final String MULTIPLE_PRODUCTS_KEYWORD = "Mac";

    /** Number of the products that are added to the wish list by the scenario TC_WL_017. */
    private static final int NUMBER_OF_PRODUCTS = 3;

    /** Text of the sub category of the 'Desktops' menu of the header. */
    private static final String MAC_SUB_CATEGORY = "Mac (";

    /** Route of the 'My Wishlist' page. */
    private static final String WISHLIST_ROUTE = "account/wishlist";

    /** Title and heading of the 'My Wishlist' page. */
    private static final String WISHLIST_PAGE_TITLE = "My Wishlist";

    /** Message of the application when the wish list holds no product. */
    private static final String EMPTY_WISHLIST_MESSAGE = "Your wish list is empty.";

    /** First part of the success message of the 'Add to Wish List' action. */
    private static final String SUCCESS_MESSAGE_PREFIX = "Success: You have added";

    /** Last part of the success message of the 'Add to Wish List' action. */
    private static final String SUCCESS_MESSAGE_SUFFIX = "to your wish list!";

    /** Message of the application when a product is removed from the wish list. */
    private static final String REMOVE_MESSAGE = "Success: You have removed an item from your wishlist";

    /** Columns of the table of the 'My Wishlist' page. */
    private static final List<String> EXPECTED_COLUMNS =
            List.of("Image", "Product Name", "Model", "Stock", "Unit Price", "Action");

    // helpers

    /** Opens the storefront and logs in with the test account. */
    private void openApplicationAndLogin() {
        commonPage.openApplication();
        commonPage.loginAsTestAccount();
        // The pages of the customer hold the customer token of the session in their links, the
        // login is only finished when the 'My Account' page is displayed.
        WebUI.verifyTrue(accountPage.isDisplayed(), "The customer is not logged in");
    }

    /** Opens the 'My Wishlist' page with the 'Wish List' option of the header. */
    private void openWishListPage() {
        commonPage.clickWishListLink();
    }

    /** Removes every product of the wish list of the test account. */
    private void clearWishList() {
        openWishListPage();
        int productCount = wishListPage.getProductCount();
        while (productCount > 0) {
            wishListPage.clickRemoveButton(1);
            wishListPage.waitForProductCount(productCount - 1, 15);
            productCount = wishListPage.getProductCount();
        }
    }

    /**
     * Searches the given keyword and adds the product at the given position to the wish list.
     *
     * @param keyword search criteria
     * @param position position of the product in the search results (1 based)
     * @return name of the product that was added to the wish list
     */
    private String addProductFromSearchResults(String keyword, int position) {
        commonPage.searchFor(keyword);
        String productName = searchResultPage.getResultNames().get(position - 1).trim();
        searchResultPage.clickWishListButton(position);
        return productName;
    }

    /**
     * Searches the given keyword, opens the page of the first product of the results and adds that
     * product to the wish list.
     *
     * @param keyword search criteria
     * @return name of the product that was added to the wish list
     */
    private String addProductFromProductPage(String keyword) {
        commonPage.searchFor(keyword);
        searchResultPage.clickResultProductName(1);
        String productName = productPage.getName();
        productPage.clickWishListButton();
        return productName;
    }

    /** Waits for the success message of the page and returns its text. */
    private String getSuccessMessage() {
        // The application removes the success message of the page when the next Ajax call of the
        // page is done, the text of the message is read again when that happens.
        String message = commonPage.getSuccessAlertTextWhenStable(15);
        WebUI.verifyTrue(!message.isBlank(),
                "The success message of the application is not displayed");
        return message;
    }

    /** Validates the success message of the 'Add to Wish List' action. */
    private void verifyWishListSuccessMessage(String productName) {
        String successMessage = getSuccessMessage();
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, SUCCESS_MESSAGE_PREFIX),
                "Unexpected success message of the 'Add to Wish List' action: " + successMessage);
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, productName),
                "The success message does not hold the name of the product: " + successMessage);
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, SUCCESS_MESSAGE_SUFFIX),
                "Unexpected success message of the 'Add to Wish List' action: " + successMessage);
    }

    /** Validates that the 'My Wishlist' page holds the given product. */
    private void verifyProductIsInWishList(String productName) {
        List<String> productNames = wishListPage.getProductNames();
        WebUI.verifyTrue(productNames.stream().anyMatch(name -> name.contains(productName)),
                "The product '" + productName + "' is not displayed in the 'My Wishlist' page: " + productNames);
    }

    /** Validates that the customer is on the 'My Wishlist' page. */
    private void verifyWishListPageIsDisplayed() {
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=" + WISHLIST_ROUTE),
                "The customer was not taken to the 'My Wishlist' page, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(wishListPage.isDisplayed(), "The 'My Wishlist' page is not displayed");
    }

    // test cases
    @Test(description = "TC_WL_002 - Validate adding a product to 'Wish List' page from the Product that is displayed in the 'Related Products' section of 'Product Display' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_002_addProductFromRelatedProductsSection() {
        openApplicationAndLogin();
        commonPage.searchFor(PRODUCT_NAME);
        searchResultPage.clickResultProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display page is not displayed");
        WebUI.verifyTrue(productPage.isRelatedProductsDisplayed(),
                "The 'Related Products' section of the Product Display page is not displayed");

        String relatedProductName = productPage.getRelatedProductName(1);
        productPage.clickRelatedWishListButton(1);

        // ER-1 - the success message of the 'Add to Wish List' action
        verifyWishListSuccessMessage(relatedProductName);

        // ER-2 - the 'wish list!' link of the success message leads to the 'My Wishlist' page
        commonPage.clickSuccessAlertWishListLink();
        verifyWishListPageIsDisplayed();
        verifyProductIsInWishList(relatedProductName);
    }

    @Test(description = "TC_WL_003 - Validate adding a product to 'Wish List' page from the Product that is displayed in the 'Featured' section of 'Home' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_003_addProductFromFeaturedSectionOfHomePage() {
        openApplicationAndLogin();

        // ER-1 - the 'Store logo' of the header leads to the Home page
        commonPage.clickLogo();
        WebUI.verifyTrue(homePage.isDisplayed(), "The Home page is not displayed");

        // ER-2 - the success message of the 'Add to Wish List' action
        String productName = homePage.getFeaturedProductName(1);
        homePage.clickFeaturedWishListButton(1);
        verifyWishListSuccessMessage(productName);

        // ER-3 - the 'wish list!' link of the success message leads to the 'My Wishlist' page
        commonPage.clickSuccessAlertWishListLink();
        verifyWishListPageIsDisplayed();
        verifyProductIsInWishList(productName);
    }

    @Test(description = "TC_WL_004 - Validate adding the product to Wish List from the Products displayed in the category or sub-category page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_004_addProductFromCategoryPage() {
        openApplicationAndLogin();

        // The 'Show All Desktops' option of the main menu leads to the 'Desktops' category, the
        // 'Mac' sub category of the left column is opened afterwards.
        categoryPage.clickShowAllDesktops();
        WebUI.verifyTrue(categoryPage.isDisplayed(), "The 'Desktops' category page is not displayed");
        categoryPage.clickLeftColumnCategory(MAC_SUB_CATEGORY);
        WebUI.verifyTrue(categoryPage.isDisplayed(), "The 'Mac' category page is not displayed");
        WebUI.verifyTrue(categoryPage.getProductCount() > 0, "The 'Mac' category page holds no product");

        // ER-1 - the success message of the 'Add to Wish List' action
        String productName = categoryPage.getProductName(1);
        categoryPage.clickWishListButton(1);
        verifyWishListSuccessMessage(productName);

        // ER-2 - the 'wish list!' link of the success message leads to the 'My Wishlist' page
        commonPage.clickSuccessAlertWishListLink();
        verifyWishListPageIsDisplayed();
        verifyProductIsInWishList(productName);
    }

    @Test(description = "TC_WL_005 - Validate adding a product to 'Wish List' page from the Search Results page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_005_addProductFromSearchResultsPage() {
        openApplicationAndLogin();

        // ER-1 - the success message of the 'Add to Wish List' action
        String productName = addProductFromSearchResults(PRODUCT_NAME, 1);
        verifyWishListSuccessMessage(productName);

        // ER-2 - the 'wish list!' link of the success message leads to the 'My Wishlist' page
        commonPage.clickSuccessAlertWishListLink();
        verifyWishListPageIsDisplayed();
        verifyProductIsInWishList(productName);
    }

    @Test(description = "TC_WL_006 - Validate navigating to 'My Wish List' page using the 'wish list!' link in the success message")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_006_navigationToWishListWithSuccessMessageLink() {
        openApplicationAndLogin();
        addProductFromProductPage(PRODUCT_NAME);
        getSuccessMessage();

        // ER-1 - the customer is taken to the 'My Wishlist' page
        commonPage.clickSuccessAlertWishListLink();
        verifyWishListPageIsDisplayed();
        WebUI.verifyTrue(WebUI.verifyEquals(wishListPage.getHeading().trim(), WISHLIST_PAGE_TITLE),
                "Unexpected heading of the 'My Wishlist' page: " + wishListPage.getHeading());
    }

    @Test(description = "TC_WL_007 - Validate navigating to 'My Wish List' page using the 'Wish List' header option")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_007_navigationToWishListWithHeaderOption() {
        openApplicationAndLogin();
        addProductFromProductPage(PRODUCT_NAME);

        // ER-1 - the customer is taken to the 'My Wishlist' page
        commonPage.clickWishListLink();
        verifyWishListPageIsDisplayed();
    }

    @Test(description = "TC_WL_008 - Validate navigating to 'My Wish List' page using the 'Right Column' header options")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_008_navigationToWishListWithRightColumnOption() {
        openApplicationAndLogin();

        // ER-1 - the customer is taken to the 'My Wishlist' page
        WebUI.verifyTrue(commonPage.isRightColumnWishListLinkPresent(),
                "The 'Wish List' option of the Right Column is not displayed");
        commonPage.clickRightColumnWishListLink();
        verifyWishListPageIsDisplayed();
    }

    @Test(description = "TC_WL_009 - Validate navigating to 'My Wish List' page from the 'My Account' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_009_navigationToWishListFromMyAccountPage() {
        openApplicationAndLogin();

        // ER-1 - the customer is taken to the 'My Wishlist' page
        WebUI.verifyTrue(accountPage.isDashboardLinkPresent("Modify your wish list"),
                "The 'Modify your wish list' option of the 'My Account' page is not displayed");
        accountPage.clickWishList();
        verifyWishListPageIsDisplayed();
    }

    @Test(description = "TC_WL_010 - Validate navigating to 'My Wish List' page from the 'Footer' options")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_010_navigationToWishListFromFooter() {
        openApplicationAndLogin();

        // ER-1 - the customer is taken to the 'My Wishlist' page
        WebUI.verifyTrue(commonPage.isFooterWishListLinkPresent(),
                "The 'Wish List' link of the footer is not displayed");
        commonPage.clickFooterWishListLink();
        verifyWishListPageIsDisplayed();
    }

    @Test(description = "TC_WL_011 - Validate the Breadcrumb in the 'Wish List' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_WL_011_breadcrumbOfWishListPage() {
        openApplicationAndLogin();
        accountPage.clickWishList();

        // ER-1 - the breadcrumb of the 'My Wishlist' page is displayed and works correctly
        WebUI.verifyTrue(wishListPage.isBreadcrumbDisplayed(),
                "The breadcrumb of the 'My Wishlist' page is not displayed");
        List<String> breadcrumbItems = wishListPage.getBreadcrumbItems();
        WebUI.verifyTrue(breadcrumbItems.stream().anyMatch(item -> item.contains("Account")),
                "The breadcrumb of the 'My Wishlist' page does not hold the 'Account' entry: " + breadcrumbItems);
        WebUI.verifyTrue(breadcrumbItems.stream().anyMatch(item -> item.contains(WISHLIST_PAGE_TITLE)),
                "The breadcrumb of the 'My Wishlist' page does not hold the 'My Wishlist' entry: " + breadcrumbItems);

        wishListPage.clickBreadcrumbItem("Account");
        WebUI.verifyTrue(accountPage.isDisplayed(), "The 'Account' entry of the breadcrumb does not lead to the 'My Account' page");
    }

    @Test(description = "TC_WL_012 - Validate the Page Title, Page URL and Page Heading of 'Wish List' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_WL_012_headingUrlAndTitleOfWishListPage() {
        openApplicationAndLogin();
        accountPage.clickWishList();

        // ER-1 - the 'My Wishlist' page shows its heading, its URL and its title
        WebUI.verifyTrue(wishListPage.isDisplayed(), "The 'My Wishlist' page is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(wishListPage.getHeading().trim(), WISHLIST_PAGE_TITLE),
                "Unexpected heading of the 'My Wishlist' page: " + wishListPage.getHeading());
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=" + WISHLIST_ROUTE),
                "Unexpected URL of the 'My Wishlist' page: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle().trim(), WISHLIST_PAGE_TITLE),
                "Unexpected title of the 'My Wishlist' page: " + WebUI.getPageTitle());
    }

    @Test(description = "TC_WL_013 - Validate the 'My Wish List' page when there are no products added")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_WL_013_wishListPageWithoutProducts() {
        openApplicationAndLogin();
        clearWishList();
        openWishListPage();

        // ER-1 - the page shows the message of an empty wish list
        WebUI.verifyTrue(wishListPage.isEmptyMessageDisplayed(),
                "The message of an empty wish list is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(wishListPage.getEmptyMessage().trim(), EMPTY_WISHLIST_MESSAGE),
                "Unexpected message of an empty wish list: " + wishListPage.getEmptyMessage());

        // ER-2 - the 'Continue' button leads to the 'My Account' page
        wishListPage.clickContinueButton();
        WebUI.verifyTrue(accountPage.isDisplayed(), "The customer was not taken to the 'My Account' page");
    }

    @Test(description = "TC_WL_014 - Validate the 'My Wish List' page when only one product is added to it")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_WL_014_wishListPageWithSingleProduct() {
        openApplicationAndLogin();
        clearWishList();
        String productName = addProductFromSearchResults(PRODUCT_NAME, 1);
        openWishListPage();

        // ER-1 - the details of the product are displayed under every column of the table
        WebUI.verifyTrue(wishListPage.isTableDisplayed(), "The table of the 'My Wishlist' page is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(wishListPage.getColumnHeaders().stream().map(String::trim).toList(),
                        EXPECTED_COLUMNS),
                "Unexpected columns of the table of the 'My Wishlist' page: " + wishListPage.getColumnHeaders());
        WebUI.verifyTrue(wishListPage.getProductCount() == 1,
                "The 'My Wishlist' page holds " + wishListPage.getProductCount() + " product(s), one product is expected");
        WebUI.verifyTrue(wishListPage.getProductNames().get(0).contains(productName),
                "Unexpected product of the 'My Wishlist' page: " + wishListPage.getProductNames());
        WebUI.verifyTrue(!wishListPage.getProductModels().get(0).trim().isEmpty(),
                "The model of the product is not displayed: " + wishListPage.getProductModels());
        WebUI.verifyTrue(!wishListPage.getProductStocks().get(0).trim().isEmpty(),
                "The stock of the product is not displayed: " + wishListPage.getProductStocks());
        WebUI.verifyTrue(!wishListPage.getProductPrices().get(0).trim().isEmpty(),
                "The unit price of the product is not displayed: " + wishListPage.getProductPrices());

        // ER-2 - the image and the name of the product lead to the Product Display page
        wishListPage.clickProductImage(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The image of the product does not lead to the Product Display page");
        WebUI.navigateBack();
        wishListPage.clickProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The name of the product does not lead to the Product Display page");
        WebUI.navigateBack();

        // ER-3 - the 'Continue' button leads to the 'My Account' page
        wishListPage.clickContinueButton();
        WebUI.verifyTrue(accountPage.isDisplayed(), "The customer was not taken to the 'My Account' page");
    }

    @Test(description = "TC_WL_015 - Validate the removing the Product from 'My Wish List' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_015_removeProductFromWishList() {
        openApplicationAndLogin();
        clearWishList();
        addProductFromSearchResults(PRODUCT_NAME, 1);
        openWishListPage();

        // ER-1 - the success message of the 'Remove' action, the wish list becomes empty
        wishListPage.clickRemoveButton(1);
        String successMessage = getSuccessMessage();
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, REMOVE_MESSAGE),
                "Unexpected success message of the 'Remove' action: " + successMessage);
        WebUI.verifyTrue(wishListPage.waitForProductCount(0, 15),
                "The 'My Wishlist' page still holds a product after the removal");
        WebUI.verifyTrue(wishListPage.isEmptyMessageDisplayed(),
                "The message of an empty wish list is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(wishListPage.getEmptyMessage().trim(), EMPTY_WISHLIST_MESSAGE),
                "Unexpected message of an empty wish list: " + wishListPage.getEmptyMessage());
    }

    @Test(description = "TC_WL_016 - Validate adding the product to Cart from the 'My Wish List' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_016_addProductToCartFromWishList() {
        openApplicationAndLogin();
        clearWishList();
        String productName = addProductFromSearchResults(PRODUCT_NAME, 1);
        openWishListPage();

        // ER-1 - the success message of the 'Add to Cart' action
        wishListPage.clickAddToCartButton(1);
        String successMessage = getSuccessMessage();
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, "Success: You have added"),
                "Unexpected success message of the 'Add to Cart' action: " + successMessage);
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, productName),
                "The success message does not hold the name of the product: " + successMessage);
        WebUI.verifyTrue(WebUI.verifyContains(successMessage, "to your shopping cart!"),
                "Unexpected success message of the 'Add to Cart' action: " + successMessage);
    }

    @Test(description = "TC_WL_017 - Validate adding the multiple products to the 'My Wish List' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_WL_017_addMultipleProductsToWishList() {
        openApplicationAndLogin();
        clearWishList();

        // The products are added with the 'Add to Wish List' option of the search results.
        commonPage.searchFor(MULTIPLE_PRODUCTS_KEYWORD);
        List<String> productNames = searchResultPage.getResultNames().subList(0, NUMBER_OF_PRODUCTS)
                .stream().map(String::trim).toList();
        for (int position = 1; position <= NUMBER_OF_PRODUCTS; position++) {
            searchResultPage.clickWishListButton(position);
        }

        // ER-1 - the customer is taken to the 'My Wishlist' page and every product is displayed
        openWishListPage();
        WebUI.verifyTrue(wishListPage.getProductCount() == NUMBER_OF_PRODUCTS,
                "The 'My Wishlist' page holds " + wishListPage.getProductCount() + " product(s), "
                        + NUMBER_OF_PRODUCTS + " products are expected");
        for (String productName : productNames) {
            verifyProductIsInWishList(productName);
        }

        // ER-2 - the details of every product are correct and the options of the page work
        WebUI.verifyTrue(wishListPage.getProductModels().size() == NUMBER_OF_PRODUCTS
                        && wishListPage.getProductStocks().size() == NUMBER_OF_PRODUCTS
                        && wishListPage.getProductPrices().size() == NUMBER_OF_PRODUCTS,
                "The details of the products of the 'My Wishlist' page are not displayed");
        wishListPage.clickAddToCartButton(1);
        WebUI.verifyTrue(WebUI.verifyContains(getSuccessMessage(), "to your shopping cart!"),
                "The 'Add to Cart' option of the 'My Wishlist' page does not work");
        wishListPage.clickRemoveButton(NUMBER_OF_PRODUCTS);
        WebUI.verifyTrue(wishListPage.waitForProductCount(NUMBER_OF_PRODUCTS - 1, 15),
                "The 'Remove' option of the 'My Wishlist' page does not work");
    }

    @Test(description = "TC_WL_018 - Validate adding duplicate products to 'My Wish List' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_WL_018_addDuplicateProductsToWishList() {
        openApplicationAndLogin();
        clearWishList();
        commonPage.searchFor(PRODUCT_NAME);
        searchResultPage.clickResultProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display page is not displayed");

        // The same product is added several times to the wish list.
        productPage.clickWishListButton();
        productPage.clickWishListButton();
        productPage.clickWishListButton();
        getSuccessMessage();

        // ER-1 - the customer is taken to the 'My Wishlist' page and the product is displayed once
        commonPage.clickSuccessAlertWishListLink();
        verifyWishListPageIsDisplayed();
        WebUI.verifyTrue(wishListPage.getProductCount() == 1,
                "The 'My Wishlist' page holds " + wishListPage.getProductCount()
                        + " product(s), the product is expected once");
        verifyProductIsInWishList(PRODUCT_NAME);
    }
}
