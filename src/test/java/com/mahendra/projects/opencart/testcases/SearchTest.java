package com.mahendra.projects.opencart.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.CommonPageOpenCart;
import com.mahendra.projects.opencart.pages.product.ProductPage;
import com.mahendra.projects.opencart.pages.search.SearchPage;
import com.mahendra.projects.opencart.pages.search.SearchResultPage;
import org.testng.annotations.Test;

import java.util.Comparator;
import java.util.List;

/*
 * TS_005 - Search Functionality (TC_SF_001 ... TC_SF_020).
 *
 * The scenarios TC_SF_021 (the UI of the Search functionality against the UI checklist of the
 * reference document) and TC_SF_022 (the Search functionality in all the supported environments)
 * are not automated, they are marked as 'Manual' in the column 'Test Type' of the sheet 'Search'.
 *
 * Deviation of the installed build: the 'List' and the 'Grid' option of the search results are not
 * links, they switch the layout of the product list with JavaScript and mark the active option
 * with the 'active' class.
 */
public class SearchTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final SearchPage searchPage = new SearchPage();
    private final SearchResultPage searchResultPage = new SearchResultPage();
    private final ProductPage productPage = new ProductPage();

    /** Existing product of the test data of the sheet 'Search'. */
    private static final String PRODUCT_NAME = "iMac";

    /** Product that does not exist in the store. */
    private static final String NON_EXISTING_PRODUCT = "Fitbit";

    /** Search criteria that matches more than one product. */
    private static final String MULTIPLE_PRODUCTS_KEYWORD = "Mac";

    /** Text of the product description of the product 'iMac'. */
    private static final String DESCRIPTION_TEXT = "iLife";

    /** Category of the product 'iMac'. */
    private static final String CORRECT_CATEGORY = "Mac";

    /** Category that does not hold the product 'iMac'. */
    private static final String WRONG_CATEGORY = "PC";

    /** Parent category of the product 'iMac'. */
    private static final String PARENT_CATEGORY = "Desktops";

    /** Message of the application when no product matches the search criteria. */
    private static final String NO_RESULT_MESSAGE = "There is no product that matches the search criteria";

    /** Placeholder of the search text box field of the header. */
    private static final String EXPECTED_SEARCH_PLACEHOLDER = "Search";

    /** Placeholder of the 'Search Criteria' text box field of the Search page. */
    private static final String EXPECTED_CRITERIA_PLACEHOLDER = "Keywords";

    /** Route of the Search page. */
    private static final String SEARCH_ROUTE = "product/search";

    /** Routes of the pages that are visited by the scenario TC_SF_016. */
    private static final String[] ROUTES_OF_THE_APPLICATION = {
            "common/home",
            "product/category&path=20",
            "product/product&product_id=41",
            "account/login",
            "account/register",
            "account/newsletter",
            "information/contact",
            "information/sitemap",
            "checkout/cart"
    };

    // helpers

    /** Opens the storefront on the Search page. */
    private void openSearchPage() {
        commonPage.openApplication();
        commonPage.navigateTo(SEARCH_ROUTE);
    }

    /** Searches the given keyword with the search text box field of the header. */
    private void searchWithHeaderSearchBox(String keyword) {
        commonPage.openApplication();
        commonPage.searchFor(keyword);
    }

    /** Validates that the given product is part of the search results. */
    private void verifyProductIsInResults(String productName) {
        WebUI.verifyTrue(searchResultPage.getResultCount() > 0,
                "The search did not return any product");
        WebUI.verifyTrue(searchResultPage.getResultNames().stream().anyMatch(name -> name.contains(productName)),
                "The product '" + productName + "' is not part of the search results: "
                        + searchResultPage.getResultNames());
    }

    /** Validates that the application shows the message of an empty search result. */
    private void verifyNoResultMessage() {
        WebUI.verifyTrue(searchResultPage.isNoResultMessageDisplayed(),
                "The message of an empty search result is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(searchResultPage.getNoResultMessage(), "no product that matches"),
                "Unexpected message of an empty search result: " + searchResultPage.getNoResultMessage());
    }

    /** Validates that the options of the products of the search results are displayed. */
    private void verifyProductOptionsAreDisplayed() {
        WebUI.verifyTrue(searchResultPage.isAddToCartButtonDisplayed(),
                "The 'Add to Cart' option of a product of the search results is not displayed");
        WebUI.verifyTrue(searchResultPage.isWishListButtonDisplayed(),
                "The 'Add to Wish List' option of a product of the search results is not displayed");
        WebUI.verifyTrue(searchResultPage.isCompareProductButtonDisplayed(),
                "The 'Compare this Product' option of a product of the search results is not displayed");
    }

    // test cases
    @Test(description = "TC_SF_001 - Validate searching with an existing Product Name")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_001_searchWithExistingProductName() {
        searchWithHeaderSearchBox(PRODUCT_NAME);

        // ER-1 - the searched product is displayed in the search results
        verifyProductIsInResults(PRODUCT_NAME);
    }

    @Test(description = "TC_SF_002 - Validate searching with a non existing Product Name")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SF_002_searchWithNonExistingProductName() {
        searchWithHeaderSearchBox(NON_EXISTING_PRODUCT);

        // ER-1 - the application shows the message of an empty search result
        verifyNoResultMessage();
    }

    @Test(description = "TC_SF_003 - Validate searching without providing any Product Name")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_SF_003_searchWithoutProductName() {
        openSearchPage();

        // The 'Search Criteria' field stays empty, the search is started with the 'Search' button.
        WebUI.verifyTrue(searchPage.getSearchCriteria().isEmpty(),
                "The 'Search Criteria' text box field is not empty: " + searchPage.getSearchCriteria());
        searchPage.clickSearchButton();

        // ER-1 - the application shows the message of an empty search result
        verifyNoResultMessage();
    }

    @Test(description = "TC_SF_004 - Validate searching for a product after login to the Application")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_004_searchAfterLogin() {
        commonPage.openApplication();
        commonPage.loginAsTestAccount();

        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in");

        commonPage.searchFor(PRODUCT_NAME);

        // ER-1 - the searched product is displayed in the search results
        verifyProductIsInResults(PRODUCT_NAME);
    }

    @Test(description = "TC_SF_005 - Validate searching by providing a search criteria which results in multiple products")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_005_searchWithMultipleProducts() {
        searchWithHeaderSearchBox(MULTIPLE_PRODUCTS_KEYWORD);

        // ER-1 - more than one product is displayed in the search results
        WebUI.verifyTrue(searchResultPage.getResultCount() > 1,
                "The search on '" + MULTIPLE_PRODUCTS_KEYWORD + "' returned "
                        + searchResultPage.getResultCount() + " product(s), more than one product is expected");
    }

    @Test(description = "TC_SF_006 - Validate all the fields in the Search functionality and Search page have placeholders")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SF_006_searchFieldsHavePlaceholders() {
        commonPage.openApplication();

        // ER-1 - the search text box field of the header shows its placeholder
        WebUI.verifyTrue(commonPage.isSearchBoxDisplayed(),
                "The search text box field of the header is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(commonPage.getSearchPlaceholder(), EXPECTED_SEARCH_PLACEHOLDER),
                "Unexpected placeholder of the search text box field of the header: "
                        + commonPage.getSearchPlaceholder());

        // ER-1 - the 'Search Criteria' text box field of the Search page shows its placeholder
        commonPage.navigateTo(SEARCH_ROUTE);
        WebUI.verifyTrue(searchPage.isDisplayed(), "The Search page is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(searchPage.getCriteriaPlaceholder(), EXPECTED_CRITERIA_PLACEHOLDER),
                "Unexpected placeholder of the 'Search Criteria' text box field: "
                        + searchPage.getCriteriaPlaceholder());
    }

    @Test(description = "TC_SF_007 - Validate searching using 'Search Criteria' field")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_007_searchWithSearchCriteriaField() {
        openSearchPage();

        // The 'Search Criteria' text box field of the Search page is filled and the search is
        // started with the 'Search' button of the page.
        searchPage.setSearchCriteria(PRODUCT_NAME);
        searchPage.clickSearchButton();

        // ER-1 - the searched product is displayed in the search results
        verifyProductIsInResults(PRODUCT_NAME);
    }

    @Test(description = "TC_SF_008 - Validate Search using the text from the product description")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_008_searchWithTextOfProductDescription() {
        openSearchPage();

        // The text of the product description is entered and the option 'Search in product
        // descriptions' is checked.
        searchPage.setSearchCriteria(DESCRIPTION_TEXT);
        searchPage.checkDescriptionSearch();
        WebUI.verifyTrue(searchPage.isDescriptionSearchChecked(),
                "The option 'Search in product descriptions' is not checked");
        searchPage.clickSearchButton();

        // ER-1 - the product that holds the text in its description is displayed
        verifyProductIsInResults(PRODUCT_NAME);
    }

    @Test(description = "TC_SF_009 - Validate Search by selecting the category of product")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE, ScenarioType.NEGATIVE})
    public void TC_SF_009_searchByCategory() {
        openSearchPage();

        // ER-1 - the product is displayed when the correct category is selected
        searchPage.setSearchCriteria(PRODUCT_NAME);
        searchPage.selectCategory(CORRECT_CATEGORY);
        searchPage.clickSearchButton();
        verifyProductIsInResults(PRODUCT_NAME);

        // ER-2 - the application shows the message of an empty search result when a wrong category
        // is selected
        searchPage.selectCategory(WRONG_CATEGORY);
        searchPage.clickSearchButton();
        verifyNoResultMessage();
    }

    @Test(description = "TC_SF_010 - Validate Search by selecting to search in subcategories")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE, ScenarioType.NEGATIVE})
    public void TC_SF_010_searchInSubCategories() {
        openSearchPage();

        // ER-1 - the parent category of the product does not return the product
        searchPage.setSearchCriteria(PRODUCT_NAME);
        searchPage.selectCategory(PARENT_CATEGORY);
        searchPage.clickSearchButton();
        verifyNoResultMessage();

        // ER-2 - the product is displayed when the subcategories are searched as well
        searchPage.checkSubCategorySearch();
        WebUI.verifyTrue(searchPage.isSubCategorySearchChecked(),
                "The option 'Search in subcategories' is not checked");
        searchPage.clickSearchButton();
        verifyProductIsInResults(PRODUCT_NAME);
    }

    @Test(description = "TC_SF_011 - Validate List and Grid views when only one Product is displayed in the search results")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SF_011_listAndGridViewWithSingleProduct() {
        searchWithHeaderSearchBox(PRODUCT_NAME);
        verifyProductIsInResults(PRODUCT_NAME);

        // ER-1 - the single product is displayed in the List view and its options are working
        searchResultPage.clickListButton();
        WebUI.verifyTrue(searchResultPage.isListViewActive(), "The 'List' option is not the active one");
        WebUI.verifyTrue(searchResultPage.getProductListClass().contains("product-list"),
                "The product list is not shown in the List view: " + searchResultPage.getProductListClass());
        verifyProductOptionsAreDisplayed();

        // ER-2 - the image of the product leads to the Product Display Page
        searchResultPage.clickResultProductImage(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display Page is not displayed");
        WebUI.navigateBack();

        // ER-2 - the name of the product leads to the Product Display Page
        searchResultPage.clickResultProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display Page is not displayed");
        WebUI.navigateBack();

        // ER-3 - the single product is displayed in the Grid view
        searchResultPage.clickGridButton();
        WebUI.verifyTrue(searchResultPage.isGridViewActive(), "The 'Grid' option is not the active one");
        WebUI.verifyTrue(searchResultPage.getProductListClass().contains("row-cols-lg-3"),
                "The product list is not shown in the Grid view: " + searchResultPage.getProductListClass());
        verifyProductOptionsAreDisplayed();

        // ER-4 - the image of the product leads to the Product Display Page
        searchResultPage.clickResultProductImage(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display Page is not displayed");
        WebUI.navigateBack();

        // ER-4 - the name of the product leads to the Product Display Page
        searchResultPage.clickResultProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display Page is not displayed");
    }

    @Test(description = "TC_SF_012 - Validate List and Grid views when multiple Products are displayed in the search results")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SF_012_listAndGridViewWithMultipleProducts() {
        searchWithHeaderSearchBox(MULTIPLE_PRODUCTS_KEYWORD);

        // ER-1 - more than one product is displayed in the search results
        int productCount = searchResultPage.getResultCount();
        WebUI.verifyTrue(productCount > 1,
                "The search on '" + MULTIPLE_PRODUCTS_KEYWORD + "' returned " + productCount
                        + " product(s), more than one product is expected");

        // ER-2 - the products are displayed in the List view and their options are working
        searchResultPage.clickListButton();
        WebUI.verifyTrue(searchResultPage.isListViewActive(), "The 'List' option is not the active one");
        WebUI.verifyTrue(searchResultPage.getProductListClass().contains("product-list"),
                "The product list is not shown in the List view: " + searchResultPage.getProductListClass());
        WebUI.verifyTrue(searchResultPage.getResultCount() == productCount,
                "The List view does not show all the products of the search results");
        verifyProductOptionsAreDisplayed();

        // ER-2 - the name of a product leads to the Product Display Page
        searchResultPage.clickResultProductName(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display Page is not displayed");
        WebUI.navigateBack();

        // ER-3 - the products are displayed in the Grid view and their options are working
        searchResultPage.clickGridButton();
        WebUI.verifyTrue(searchResultPage.isGridViewActive(), "The 'Grid' option is not the active one");
        WebUI.verifyTrue(searchResultPage.getProductListClass().contains("row-cols-lg-3"),
                "The product list is not shown in the Grid view: " + searchResultPage.getProductListClass());
        WebUI.verifyTrue(searchResultPage.getResultCount() == productCount,
                "The Grid view does not show all the products of the search results");
        verifyProductOptionsAreDisplayed();

        // ER-3 - the image of a product leads to the Product Display Page
        searchResultPage.clickResultProductImage(1);
        WebUI.verifyTrue(productPage.isDisplayed(), "The Product Display Page is not displayed");
    }

    @Test(description = "TC_SF_013 - Validate navigating to Product Compare Page from Search Results page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_013_navigationToProductComparePage() {
        searchWithHeaderSearchBox(PRODUCT_NAME);

        // ER-1 - the customer is taken to the Product Compare page
        WebUI.verifyTrue(searchResultPage.isCompareLinkDisplayed(),
                "The 'Product Compare' link of the search results is not displayed");
        searchResultPage.clickCompareLink();
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=product/compare"),
                "The customer was not taken to the Product Compare page, current URL: " + WebUI.getCurrentUrl());
    }

    @Test(description = "TC_SF_014 - Validate User is able to sort the Products displayed in the Search Results")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_014_sortProductsOfSearchResults() {
        searchWithHeaderSearchBox(MULTIPLE_PRODUCTS_KEYWORD);

        // ER-1 - more than one product is displayed in the search results
        WebUI.verifyTrue(searchResultPage.getResultCount() > 1,
                "The search on '" + MULTIPLE_PRODUCTS_KEYWORD + "' did not return more than one product");

        // ER-2 - the products are sorted by the selected option of the 'Sort By' drop down field
        searchResultPage.selectSortOption("Name (Z - A)");
        List<String> descending = searchResultPage.getResultNames();
        WebUI.verifyTrue(WebUI.verifyEquals(searchResultPage.getSelectedSortOption().trim(), "Name (Z - A)"),
                "The option 'Name (Z - A)' of the 'Sort By' drop down field is not selected");
        WebUI.verifyTrue(isSorted(descending, true),
                "The products are not sorted by their name from Z to A: " + descending);

        searchResultPage.selectSortOption("Name (A - Z)");
        List<String> ascending = searchResultPage.getResultNames();
        WebUI.verifyTrue(WebUI.verifyEquals(searchResultPage.getSelectedSortOption().trim(), "Name (A - Z)"),
                "The option 'Name (A - Z)' of the 'Sort By' drop down field is not selected");
        WebUI.verifyTrue(isSorted(ascending, false),
                "The products are not sorted by their name from A to Z: " + ascending);
    }

    @Test(description = "TC_SF_015 - Validate the User can select how many products can be displayed in the Search Results")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_015_selectNumberOfDisplayedProducts() {
        searchWithHeaderSearchBox(MULTIPLE_PRODUCTS_KEYWORD);

        // ER-1 - more than one product is displayed in the search results
        int productCount = searchResultPage.getResultCount();
        WebUI.verifyTrue(productCount > 1,
                "The search on '" + MULTIPLE_PRODUCTS_KEYWORD + "' did not return more than one product");

        // ER-2 - the selected number of products is displayed in the current search page
        searchResultPage.selectLimitOption("25");
        WebUI.verifyTrue(WebUI.verifyEquals(searchResultPage.getSelectedLimitOption().trim(), "25"),
                "The option '25' of the 'Show' drop down field is not selected");
        // The store holds less products than the selected number, all of them are displayed.
        WebUI.verifyTrue(searchResultPage.getResultCount() == productCount,
                "The search page does not show the products of the search results: "
                        + searchResultPage.getResultCount() + " of " + productCount);
    }

    @Test(description = "TC_SF_016 - Validate 'Search' textbox field and the button having search icon are displayed on all the page of the Application")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SF_016_searchBoxOnAllPages() {
        commonPage.openApplication();

        // ER-1 - the search text box field and the button with the search icon are displayed on
        // every page of the application
        for (String route : ROUTES_OF_THE_APPLICATION) {
            commonPage.navigateTo(route);
            WebUI.verifyTrue(commonPage.isSearchBoxDisplayed(),
                    "The search text box field is not displayed on the page '" + route + "'");
            WebUI.verifyTrue(commonPage.isSearchButtonDisplayed(),
                    "The button with the search icon is not displayed on the page '" + route + "'");
        }
    }

    @Test(description = "TC_SF_017 - Validate navigating to Search page from the Site Map page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_017_navigationToSearchPageFromSiteMap() {
        commonPage.openApplication();

        // The 'Site Map' link of the footer leads to the Site Map page.
        commonPage.clickFooterCustomerServiceLink("Site Map");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=information/sitemap"),
                "The customer was not taken to the Site Map page, current URL: " + WebUI.getCurrentUrl());

        // ER-1 - the customer is taken to the Search page
        commonPage.clickSiteMapSearchLink();
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=" + SEARCH_ROUTE),
                "The customer was not taken to the Search page, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(searchPage.isDisplayed(), "The Search page is not displayed");
    }

    @Test(description = "TC_SF_018 - Validate Breadcrumb of the 'Search' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SF_018_breadcrumbOfSearchPage() {
        searchWithHeaderSearchBox(PRODUCT_NAME);

        // ER-1 - the breadcrumb of the Search page works correctly
        WebUI.verifyTrue(commonPage.isBreadcrumbDisplayed(),
                "The breadcrumb of the Search page is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(commonPage.getBreadcrumbText(), "Search"),
                "The breadcrumb of the Search page does not hold the 'Search' entry: "
                        + commonPage.getBreadcrumbText());
        WebUI.verifyTrue(commonPage.isBreadcrumbHomeIconDisplayed(),
                "The 'Home' icon of the breadcrumb of the Search page is not displayed");
    }

    @Test(description = "TC_SF_019 - Validate we can use all the options of Search functionality using the Keyboard keys")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_SF_019_searchWithKeyboardKeys() {
        commonPage.openApplication();

        // The search operation is performed with the ENTER key of the search text box field of the
        // header.
        commonPage.setSearchTextAndConfirm(PRODUCT_NAME);

        // ER-1 - the search operation is performed with the keyboard
        verifyProductIsInResults(PRODUCT_NAME);

        // The options of the Search page are selected with the keyboard, the TAB key moves the
        // focus to the option 'Search in product descriptions' and the SPACE key checks it.
        commonPage.navigateTo(SEARCH_ROUTE);
        searchPage.setSearchCriteria(DESCRIPTION_TEXT);
        WebUI.verifyTrue(searchPage.focusElementWithKeyboard("input-description", 5),
                "The option 'Search in product descriptions' did not get the keyboard focus");
        searchPage.checkDescriptionSearchWithKeyboard();
        WebUI.verifyTrue(searchPage.isDescriptionSearchChecked(),
                "The option 'Search in product descriptions' could not be checked with the keyboard");

        // The search is started with the ENTER key of the 'Search Criteria' text box field.
        searchPage.confirmSearchWithKeyboard();
        verifyProductIsInResults(PRODUCT_NAME);
    }

    @Test(description = "TC_SF_020 - Validate Page Heading, Page URL and Page Title of the 'Search' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_SF_020_headingUrlAndTitleOfSearchPage() {
        searchWithHeaderSearchBox(PRODUCT_NAME);

        // ER-1 - the Search page shows its heading, its URL and its title
        WebUI.verifyTrue(searchPage.isDisplayed(), "The Search page is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(searchPage.getHeading().trim(), "Search - " + PRODUCT_NAME),
                "Unexpected heading of the Search page: " + searchPage.getHeading());
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=" + SEARCH_ROUTE),
                "Unexpected URL of the Search page: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle().trim(), "Search - " + PRODUCT_NAME),
                "Unexpected title of the Search page: " + WebUI.getPageTitle());
    }

    /**
     * True when the given product names are sorted by their name.
     *
     * @param names names of the products of the search results
     * @param descending true when the names are sorted from Z to A
     * @return true when the names are sorted
     */
    private boolean isSorted(List<String> names, boolean descending) {
        List<String> sorted = names.stream()
                .map(name -> name.trim().toLowerCase())
                .sorted(descending ? Comparator.reverseOrder() : Comparator.naturalOrder())
                .toList();
        return sorted.equals(names.stream().map(name -> name.trim().toLowerCase()).toList());
    }
}
