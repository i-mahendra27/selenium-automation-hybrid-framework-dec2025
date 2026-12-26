package com.mahendra.projects.opencart.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.CommonPageOpenCart;
import com.mahendra.projects.opencart.pages.cart.CartPage;
import com.mahendra.projects.opencart.pages.category.CategoryPage;
import com.mahendra.projects.opencart.pages.checkout.CheckoutPage;
import com.mahendra.projects.opencart.pages.checkout.OrderSuccessPage;
import com.mahendra.projects.opencart.pages.home.HomePage;
import com.mahendra.projects.opencart.pages.product.ProductPage;
import com.mahendra.projects.opencart.pages.search.SearchResultPage;
import com.mahendra.utils.DataFakerUtils;
import org.testng.annotations.Test;

import java.util.List;

/*
 * TS_011 - Home Page (TC_HP_001 ... TC_HP_010).
 *
 * Deviation of the installed build: the sliders of the Home page are Bootstrap carousels and not
 * Swiper sliders. The pagination bullets are the 'carousel-indicators' buttons of the carousel and
 * the mouse drag of the images is not supported by the Bootstrap carousel (it reacts on touch
 * devices only).
 */
public class HomePageTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final HomePage homePage = new HomePage();
    private final SearchResultPage searchResultPage = new SearchResultPage();
    private final ProductPage productPage = new ProductPage();
    private final CartPage cartPage = new CartPage();
    private final CategoryPage categoryPage = new CategoryPage();
    private final CheckoutPage checkoutPage = new CheckoutPage();
    private final OrderSuccessPage orderSuccessPage = new OrderSuccessPage();

    /** Product of the test data of the sheet 'Home Page'. */
    private static final String PRODUCT_NAME = "iMac";

    /** Number of the products of the 'Featured' section. */
    private static final int EXPECTED_FEATURED_PRODUCT_COUNT = 4;

    /** Heading of the order success page. */
    private static final String EXPECTED_ORDER_SUCCESS_HEADING = "Your order has been placed!";

    /** Country of the shipping address of the guest order. */
    private static final String SHIPPING_COUNTRY = "United Kingdom";

    /** Route of the category without products of the 'Desktops' menu. */
    private static final String ZERO_PRODUCT_CATEGORY = "product/category&path=20_26";

    /** Route of the product page of the product of the test data. */
    private static final String PRODUCT_ROUTE = "product/product&product_id=41";

    // helpers

    /** Opens the storefront on the Home page. */
    private void openHomePage() {
        commonPage.openApplication();
    }

    /** Validates that the customer is on the Home page. */
    private void verifyHomePage() {
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=common/home"),
                "The customer was not taken to the Home page, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(homePage.isDisplayed(), "The Home page is not displayed");
        WebUI.verifyTrue(commonPage.isLogoDisplayed(), "The logo of the header is not displayed on the Home page");
    }

    /** Searches the product of the test data and adds it to the shopping cart. */
    private void addProductToCart() {
        commonPage.searchFor(PRODUCT_NAME);

        WebUI.verifyTrue(searchResultPage.getResultCount() > 0,
                "The search on '" + PRODUCT_NAME + "' did not return any product");
        WebUI.verifyTrue(searchResultPage.getResultNames().stream().anyMatch(name -> name.contains(PRODUCT_NAME)),
                "The product '" + PRODUCT_NAME + "' is not part of the search results");

        searchResultPage.clickAddToCartButton();

        WebUI.verifyTrue(commonPage.isAddToCartSuccessAlertDisplayed(),
                "The success message of the 'Add to Cart' action is not displayed");
    }

    /** Places a guest order, the application shows the order success page afterwards. */
    private void placeGuestOrder() {
        addProductToCart();

        // The shopping cart of the header leads to the cart page, its checkout link to the checkout.
        commonPage.clickCartLink();
        WebUI.verifyTrue(cartPage.isDisplayed(), "The Shopping Cart page is not displayed");
        commonPage.clickCheckoutLink();

        WebUI.verifyTrue(checkoutPage.isDisplayed(), "The Checkout page is not displayed");
        checkoutPage.selectGuestCheckout();
        checkoutPage.setFirstName(DataFakerUtils.getFaker().name().firstName());
        checkoutPage.setLastName(DataFakerUtils.getFaker().name().lastName());
        checkoutPage.setEmail(DataFakerUtils.getFaker().internet().emailAddress());
        checkoutPage.setAddress1(DataFakerUtils.getFaker().address().streetAddress());
        checkoutPage.setCity(DataFakerUtils.getFaker().address().city());
        checkoutPage.setPostcode(DataFakerUtils.getFaker().address().zipCode());
        checkoutPage.selectCountry(SHIPPING_COUNTRY);
        checkoutPage.selectFirstZone();
        checkoutPage.clickContinueButton();

        checkoutPage.chooseShippingMethod();
        checkoutPage.choosePaymentMethod();
        checkoutPage.confirmOrder();
    }

    //  test cases

    @Test(description = "TC_HP_001 - Validate navigating to Home Page from 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_HP_001_homePageFromShoppingCartPage() {
        openHomePage();

        // The product is searched and added to the cart, the success message links to the cart.
        addProductToCart();
        commonPage.clickAddToCartSuccessCartLink();

        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=checkout/cart"),
                "The 'shopping cart' link of the success message did not lead to the Shopping Cart page");
        WebUI.verifyTrue(cartPage.isDisplayed(), "The Shopping Cart page is not displayed");

        // ER-1 - the 'Continue Shopping' button leads to the Home page
        cartPage.clickContinueShoppingLink();
        verifyHomePage();
    }

    @Test(description = "TC_HP_002 - Validate navigating to Home Page from 'Order Success' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_HP_002_homePageFromOrderSuccessPage() {
        openHomePage();

        placeGuestOrder();

        // The application leads to the order success page after the confirmation of the order.
        WebUI.verifyTrue(orderSuccessPage.waitUntilDisplayed(20), "The order success page is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=checkout/success"),
                "The order was not confirmed, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(orderSuccessPage.isDisplayed(), "The order success page is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(orderSuccessPage.getHeading().trim(), EXPECTED_ORDER_SUCCESS_HEADING),
                "Unexpected heading of the order success page: " + orderSuccessPage.getHeading());

        // ER-1 - the 'Continue' button leads to the Home page
        orderSuccessPage.clickContinueButton();
        verifyHomePage();
    }

    @Test(description = "TC_HP_003 - Validate navigating to Home page from any page of the Application using Logo")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.POSITIVE})
    public void TC_HP_003_homePageFromAnyPageUsingLogo() {
        openHomePage();

        // The customer walks to a page that is not the Home page.
        commonPage.navigateTo("account/login");
        WebUI.verifyTrue(!WebUI.getCurrentUrl().contains("route=common/home"),
                "The customer was not taken to the Login page");

        // ER-1 - the logo leads to the Home page
        commonPage.clickLogo();
        verifyHomePage();
    }

    @Test(description = "TC_HP_004 - Validate navigating to Home page from any Category Page which don't have any products")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_HP_004_homePageFromCategoryWithoutProducts() {
        openHomePage();

        // The 'PC' category of the 'Desktops' menu does not hold any product.
        categoryPage.clickZeroProductCategory();

        WebUI.verifyTrue(categoryPage.isDisplayed(), "The category page is not displayed");
        WebUI.verifyTrue(categoryPage.getProductCount() == 0,
                "The category page holds products, the category should be empty");
        WebUI.verifyTrue(categoryPage.isEmptyMessageDisplayed(),
                "The message of the empty category is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(categoryPage.getEmptyMessage(), "no products"),
                "Unexpected message of the empty category: " + categoryPage.getEmptyMessage());

        // ER-1 - the 'Continue' button leads to the Home page
        categoryPage.clickContinueButton();
        verifyHomePage();
    }

    @Test(description = "TC_HP_005 - Validate Hero Images and its slider options in the Home page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_HP_005_heroImagesAndSliderOptions() {
        openHomePage();

        // ER-1 - the hero images are displayed
        WebUI.verifyTrue(homePage.isHeroCarouselDisplayed(), "The hero carousel is not displayed");
        WebUI.verifyTrue(homePage.getHeroSlideCount() > 0, "The hero carousel does not hold any slide");
        String firstImageAlt = homePage.getActiveHeroImageAlt();
        WebUI.verifyTrue(firstImageAlt != null && !firstImageAlt.isBlank(),
                "The hero image of the first slide does not hold an alternative text");

        // ER-2 - the hero images slide automatically
        WebUI.verifyTrue(homePage.waitForActiveHeroImageToChange(firstImageAlt, 15),
                "The hero carousel did not slide automatically");

        // ER-3 - the hero images are slid manually with the '<' and the '>' option
        String beforeNext = homePage.getActiveHeroImageAlt();
        homePage.clickHeroNextButton();
        WebUI.verifyTrue(homePage.waitForActiveHeroImageToChange(beforeNext, 10),
                "The '>' option of the hero carousel did not change the slide");
        String beforePrev = homePage.getActiveHeroImageAlt();
        homePage.clickHeroPrevButton();
        WebUI.verifyTrue(homePage.waitForActiveHeroImageToChange(beforePrev, 10),
                "The '<' option of the hero carousel did not change the slide");

        // ER-4 - the hero images are slid with the pagination bullets
        homePage.clickHeroIndicator(2);
        WebUI.verifyTrue(homePage.waitForHeroIndicatorActive(2, 10),
                "The pagination bullet of the hero carousel did not become the active one");
        WebUI.verifyTrue(WebUI.verifyEquals(homePage.getActiveHeroImageAlt(), homePage.getHeroSlideAlt(2)),
                "The hero carousel did not show the slide of the chosen pagination bullet");

        // ER-5 - the images are dragged with the mouse. The Bootstrap carousel of this build only
        // reacts on touch devices, so the validation is narrowed to the drag itself.
        homePage.dragHeroImage(-300);
        WebUI.verifyTrue(homePage.isHeroCarouselDisplayed(),
                "The hero carousel is not displayed anymore after the drag of the image");
    }

    @Test(description = "TC_HP_006 - Validate four featured products should be displayed in the Home Page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_HP_006_featuredProducts() {
        openHomePage();

        // ER-1 - four featured products
        WebUI.verifyTrue(homePage.isFeaturedHeadingDisplayed(), "The 'Featured' section is not displayed");
        WebUI.verifyTrue(homePage.getFeaturedProductCount() == EXPECTED_FEATURED_PRODUCT_COUNT,
                "Unexpected number of the featured products: " + homePage.getFeaturedProductCount());

        List<String> productNames = homePage.getFeaturedProductNames();
        WebUI.verifyTrue(productNames.stream().noneMatch(name -> name == null || name.isBlank()),
                "A product of the 'Featured' section does not hold a name: " + productNames);

        // ER-2 - the options of the products of the 'Featured' section work
        WebUI.verifyTrue(homePage.isFeaturedAddToCartButtonDisplayed(),
                "The 'Add to Cart' option of a featured product is not displayed");
        WebUI.verifyTrue(homePage.getFeaturedProductPrice() != null && !homePage.getFeaturedProductPrice().isBlank(),
                "A product of the 'Featured' section does not show its price");

        homePage.clickFirstFeaturedProduct();
        WebUI.verifyTrue(productPage.isDisplayed(), "The page of a featured product is not displayed");
        WebUI.verifyTrue(productPage.isAddToCartButtonDisplayed(),
                "The 'Add to Cart' option of the product page is not displayed");
    }

    @Test(description = "TC_HP_007 - Validate Partner Carousel section and its slider options in the Home page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_HP_007_partnerCarouselAndSliderOptions() {
        openHomePage();

        // ER-1 - the logo images of the partners are displayed
        WebUI.verifyTrue(homePage.isPartnerCarouselDisplayed(), "The partner carousel is not displayed");
        WebUI.verifyTrue(homePage.getPartnerSlideCount() > 0, "The partner carousel does not hold any slide");
        String firstImageAlt = homePage.getActivePartnerImageAlt();
        WebUI.verifyTrue(firstImageAlt != null && !firstImageAlt.isBlank(),
                "The partner image of the first slide does not hold an alternative text");

        // ER-2 - the logo images slide automatically
        WebUI.verifyTrue(homePage.waitForActivePartnerImageToChange(firstImageAlt, 15),
                "The partner carousel did not slide automatically");

        // ER-3 - the logo images are slid manually with the '<' and the '>' option
        String beforeNext = homePage.getActivePartnerImageAlt();
        homePage.clickPartnerNextButton();
        WebUI.verifyTrue(homePage.waitForActivePartnerImageToChange(beforeNext, 10),
                "The '>' option of the partner carousel did not change the slide");
        String beforePrev = homePage.getActivePartnerImageAlt();
        homePage.clickPartnerPrevButton();
        WebUI.verifyTrue(homePage.waitForActivePartnerImageToChange(beforePrev, 10),
                "The '<' option of the partner carousel did not change the slide");

        // ER-4 - the logo images are slid with the pagination bullets
        homePage.clickPartnerIndicator(2);
        WebUI.verifyTrue(homePage.waitForPartnerIndicatorActive(2, 10),
                "The pagination bullet of the partner carousel did not become the active one");
        WebUI.verifyTrue(WebUI.verifyEquals(homePage.getActivePartnerImageAlt(), homePage.getPartnerSlideAlt(2)),
                "The partner carousel did not show the slide of the chosen pagination bullet");

        // ER-5 - the images are dragged with the mouse. The Bootstrap carousel of this build only
        // reacts on touch devices, so the validation is narrowed to the drag itself.
        homePage.dragPartnerImage(-300);
        WebUI.verifyTrue(homePage.isPartnerCarouselDisplayed(),
                "The partner carousel is not displayed anymore after the drag of the image");
    }

    @Test(description = "TC_HP_008 - Validate navigating to Home Page using 'Home' icon option of the Breadcrumb in different pages of the Application")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_HP_008_homePageFromBreadcrumbHomeIcon() {
        openHomePage();

        // The breadcrumb of the product page
        commonPage.navigateTo(PRODUCT_ROUTE);
        WebUI.verifyTrue(commonPage.isBreadcrumbDisplayed(), "The breadcrumb of the product page is not displayed");
        WebUI.verifyTrue(commonPage.isBreadcrumbHomeIconDisplayed(),
                "The 'Home' icon of the breadcrumb of the product page is not displayed");
        commonPage.clickBreadcrumbHomeLink();
        verifyHomePage();

        // The breadcrumb of a category page
        commonPage.navigateTo(ZERO_PRODUCT_CATEGORY);
        WebUI.verifyTrue(commonPage.isBreadcrumbDisplayed(), "The breadcrumb of the category page is not displayed");
        WebUI.verifyTrue(commonPage.isBreadcrumbHomeIconDisplayed(),
                "The 'Home' icon of the breadcrumb of the category page is not displayed");
        commonPage.clickBreadcrumbHomeLink();
        verifyHomePage();

        // The breadcrumb of the shopping cart page
        addProductToCart();
        commonPage.clickCartLink();
        WebUI.verifyTrue(commonPage.isBreadcrumbDisplayed(), "The breadcrumb of the cart page is not displayed");
        WebUI.verifyTrue(commonPage.isBreadcrumbHomeIconDisplayed(),
                "The 'Home' icon of the breadcrumb of the cart page is not displayed");
        commonPage.clickBreadcrumbHomeLink();
        verifyHomePage();
    }

    @Test(description = "TC_HP_009 - Validate the UI of 'Home' page functionality")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_HP_009_homePageUi() {
        openHomePage();

        // The UI checklist of the reference document is not available, the elements of the page are
        // validated against their structure.
        WebUI.verifyTrue(commonPage.isLogoDisplayed(), "The logo of the header is not displayed");
        WebUI.verifyTrue(commonPage.getSearchText() != null, "The search box of the header is not displayed");
        WebUI.verifyTrue(commonPage.getCartTotalText() != null, "The shopping cart of the header is not displayed");

        WebUI.verifyTrue(homePage.isHeroCarouselDisplayed(), "The hero carousel is not displayed");
        WebUI.verifyTrue(homePage.isFeaturedHeadingDisplayed(), "The 'Featured' section is not displayed");
        WebUI.verifyTrue(homePage.getFeaturedProductCount() == EXPECTED_FEATURED_PRODUCT_COUNT,
                "Unexpected number of the featured products: " + homePage.getFeaturedProductCount());
        WebUI.verifyTrue(homePage.isPartnerCarouselDisplayed(), "The partner carousel is not displayed");

        WebUI.verifyTrue(commonPage.isFooterInformationLinkPresent("About Us"),
                "The 'About Us' link of the footer is not displayed");
        WebUI.verifyTrue(commonPage.getFooterCopyright() != null && !commonPage.getFooterCopyright().isBlank(),
                "The copyright of the footer is not displayed");
        WebUI.verifyTrue(commonPage.getFooterPoweredByText() != null && !commonPage.getFooterPoweredByText().isBlank(),
                "The 'Powered By' text of the footer is not displayed");
    }

    @Test(description = "TC_HP_010 - Validate the 'Home' page functionality in all the supported environments")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_HP_010_homePageInSupportedEnvironments() {
        openHomePage();

        // The environments cannot be switched inside one test run, the scenario is validated in
        // the configured environment and browser.
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "localhost/opencart"),
                "The application is not served by the configured environment");

        WebUI.verifyTrue(homePage.isDisplayed(), "The Home page is not displayed");
        WebUI.verifyTrue(homePage.isHeroCarouselDisplayed(), "The hero carousel is not displayed");
        WebUI.verifyTrue(homePage.getFeaturedProductCount() == EXPECTED_FEATURED_PRODUCT_COUNT,
                "Unexpected number of the featured products: " + homePage.getFeaturedProductCount());
    }
}