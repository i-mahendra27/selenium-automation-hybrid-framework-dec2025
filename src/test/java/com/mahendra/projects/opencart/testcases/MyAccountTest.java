package com.mahendra.projects.opencart.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.helpers.DatabaseHelpers;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.CommonPageOpenCart;
import com.mahendra.projects.opencart.pages.account.AccountPage;
import com.mahendra.projects.opencart.pages.cart.CartPage;
import com.mahendra.projects.opencart.pages.checkout.CheckoutPage;
import com.mahendra.projects.opencart.pages.checkout.OrderSuccessPage;
import com.mahendra.projects.opencart.pages.login.LoginPage;
import com.mahendra.projects.opencart.pages.product.ProductPage;
import com.mahendra.utils.DataFakerUtils;
import org.testng.annotations.Test;

import java.util.List;

/*
 * TS_013 - My Account (TC_MA_001 ... TC_MA_009).
 */
public class MyAccountTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final AccountPage accountPage = new AccountPage();
    private final OrderSuccessPage orderSuccessPage = new OrderSuccessPage();
    private final CheckoutPage checkoutPage = new CheckoutPage();
    private final CartPage cartPage = new CartPage();
    private final ProductPage productPage = new ProductPage();
    private final LoginPage loginPage = new LoginPage();

    /** Product of the test data of the sheet 'My Account'. */
    private static final String PRODUCT_NAME = "iMac";

    /** Route of the product page of the product of the test data. */
    private static final String PRODUCT_ROUTE = "product/product&product_id=41";

    /** Heading of the My Account page. */
    private static final String EXPECTED_HEADING = "My Account";

    /** Title of the My Account page. */
    private static final String EXPECTED_TITLE = "My Account";

    /** Country of the shipping address of the order of the scenario TC_MA_001. */
    private static final String SHIPPING_COUNTRY = "United Kingdom";

    /** Address table name including the configured prefix (from DB_TABLE_PREFIX). */
    private static final String ADDRESS_TABLE = DatabaseHelpers.getTableName("address");

    /** Sections of the dashboard of the My Account page. */
    private static final String[] EXPECTED_SECTIONS = {"My Orders", "My Affiliate Account", "Newsletter"};

    /** Links of the dashboard of the My Account page. */
    private static final String[] EXPECTED_DASHBOARD_LINKS = {
            "Edit your account information",
            "Change your password",
            "Stored payment methods",
            "Modify your address book entries",
            "Modify your wish list",
            "View your order history",
            "Your Reward Points",
            "Your Transactions"
    };

    /** Options of the Right Column of the My Account page. */
    private static final String[] EXPECTED_RIGHT_COLUMN_OPTIONS = {
            "My Account", "Edit Account", "Password", "Payment Methods", "Address Book",
            "Wish List", "Order History", "Downloads", "Subscriptions", "Reward Points",
            "Returns", "Transactions", "Newsletter", "Logout"
    };

    // helpers

    /** Logs the test account in, the application shows the My Account page afterwards. */
    private void loginAsTestAccount() {
        commonPage.openApplication();
        commonPage.loginAsTestAccount();
        // The application shows the My Account page after the login, the scenario waits for the
        // page before it continues with the next step.
        WebUI.verifyTrue(accountPage.isDisplayed(),
                "The My Account page is not displayed after the login, current URL: " + WebUI.getCurrentUrl());
    }

    /** Validates that the My Account page is displayed. */
    private void verifyMyAccountPageIsDisplayed() {
        WebUI.verifyTrue(accountPage.isDisplayed(),
                "The My Account page is not displayed, current URL: " + WebUI.getCurrentUrl());
        String currentUrl = WebUI.getCurrentUrl();
        WebUI.verifyTrue(WebUI.verifyContains(currentUrl, "route=account/account"),
                "The customer was not taken to the My Account page, current URL: " + currentUrl);
    }

    /**
     * Places an order of the product of the test data with the logged in test account.
     *
     * <p>The customer has no address in the address book, so the checkout shows the form of a new
     * shipping address. The address is stored in the address book of the customer, the scenario
     * removes it again.</p>
     */
    private void placeOrderWithTheTestAccount() {
        commonPage.navigateTo(PRODUCT_ROUTE);
        WebUI.verifyTrue(productPage.isDisplayed(),
                "The product page of '" + PRODUCT_NAME + "' is not displayed");
        productPage.clickAddToCartButton();
        // The application adds the product to the cart with an AJAX request, the scenario waits
        // for the message of the success before it opens the cart.
        WebUI.verifyTrue(commonPage.isAddToCartSuccessAlertDisplayed(),
                "The success message of the 'Add to Cart' action is not displayed");

        commonPage.clickCartLink();
        WebUI.verifyTrue(cartPage.isDisplayed(), "The Shopping Cart page is not displayed");
        WebUI.verifyTrue(cartPage.getProductCount() > 0, "The shopping cart does not hold the product");

        commonPage.clickCheckoutLink();
        WebUI.verifyTrue(checkoutPage.isShippingAddressDisplayed(),
                "The Checkout page does not show the form of the shipping address");

        checkoutPage.setShippingFirstName(DataFakerUtils.getFaker().name().firstName());
        checkoutPage.setShippingLastName(DataFakerUtils.getFaker().name().lastName());
        checkoutPage.setAddress1(DataFakerUtils.getFaker().address().streetAddress());
        checkoutPage.setCity(DataFakerUtils.getFaker().address().city());
        checkoutPage.setPostcode(DataFakerUtils.getFaker().address().zipCode());
        checkoutPage.selectCountry(SHIPPING_COUNTRY);
        checkoutPage.selectFirstZone();
        checkoutPage.continueShippingAddress();

        checkoutPage.chooseShippingMethod();
        checkoutPage.choosePaymentMethod();
        checkoutPage.confirmOrder();
    }

    /** Reads the number of the last address of the address book. */
    private int readLastAddressId() {
        String lastAddressId = DatabaseHelpers.getSingleValue(
                "SELECT MAX(address_id) FROM " + ADDRESS_TABLE);

        return lastAddressId == null ? 0 : Integer.parseInt(lastAddressId);
    }

    /** Removes the addresses that the order of the scenario added to the address book. */
    private void deleteAddressesAddedAfter(int lastAddressId) {
        DatabaseHelpers.executeUpdate(
                "DELETE FROM " + ADDRESS_TABLE + " WHERE address_id > ?", lastAddressId);
    }

    //  test cases

    @Test(description = "TC_MA_001 - Validate navigating to 'My Account' page from the 'Order Success' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_MA_001_myAccountPageFromTheOrderSuccessPage() {
        int lastAddressId = readLastAddressId();

        try {
            loginAsTestAccount();
            placeOrderWithTheTestAccount();

            // ER-1 - the Order Success page of the order of the logged in customer holds the
            // 'my account' link
            WebUI.verifyTrue(orderSuccessPage.waitUntilDisplayed(20), "The order success page is not displayed");
            WebUI.verifyTrue(orderSuccessPage.isMyAccountLinkDisplayed(),
                    "The 'my account' link of the Order Success page is not displayed");

            orderSuccessPage.clickMyAccountLink();

            // ER-1 - the customer is taken to the 'My Account' page
            verifyMyAccountPageIsDisplayed();
        } finally {
            deleteAddressesAddedAfter(lastAddressId);
        }
    }

    @Test(description = "TC_MA_002 - Validate navigating to 'My Account' page on login")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.POSITIVE})
    public void TC_MA_002_myAccountPageOnLogin() {
        commonPage.openApplication();

        // The 'Login' option of the 'My Account' drop menu opens the Login page
        commonPage.clickMyAccountDropdownItem("Login");
        WebUI.verifyTrue(loginPage.isFormDisplayed(), "The Login page is not displayed");

        loginPage.fillEmail(CommonPageOpenCart.getTestAccountEmail());
        loginPage.fillPassword(CommonPageOpenCart.getTestAccountPassword());
        loginPage.clickLoginButton();

        // ER-1 - the customer is able to login and is taken to the 'My Account' page
        WebUI.verifyTrue(accountPage.isDisplayed(),
                "The My Account page is not displayed after the login, current URL: " + WebUI.getCurrentUrl());
        verifyMyAccountPageIsDisplayed();
        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in");
    }

    @Test(description = "TC_MA_003 - Validate navigating to 'My Account' page using 'My Account' option")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.POSITIVE})
    public void TC_MA_003_myAccountPageFromTheMyAccountDropMenu() {
        loginAsTestAccount();

        // ER-1 - the 'My Account' option of the 'My Account' drop menu
        commonPage.clickMyAccountDropdownItem("My Account");

        verifyMyAccountPageIsDisplayed();
    }

    @Test(description = "TC_MA_004 - Validate navigating to 'My Account' page using 'Right Column' options")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_MA_004_myAccountPageFromTheRightColumn() {
        loginAsTestAccount();

        // The Right Column of the account pages holds the 'My Account' option. The Order History
        // page is opened by the drop menu of the header, the link of the menu holds the token of
        // the customer.
        commonPage.clickMyAccountDropdownItem("Order History");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/order"),
                "The customer was not taken to the Order History page, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(commonPage.isRightColumnMyAccountLinkPresent(),
                "The 'My Account' option of the Right Column is not displayed on the Order History page");

        commonPage.clickRightColumnMyAccountLink();

        // ER-1 - the customer is taken to the 'My Account' page
        verifyMyAccountPageIsDisplayed();
    }

    @Test(description = "TC_MA_005 - Validate navigating to 'My Account' page using 'My Account' option in Site Map page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_MA_005_myAccountPageFromTheSiteMapPage() {
        loginAsTestAccount();

        // The 'Site Map' link of the footer opens the Site Map page
        commonPage.clickFooterCustomerServiceLink("Site Map");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=information/sitemap"),
                "The customer was not taken to the Site Map page, current URL: " + WebUI.getCurrentUrl());

        // ER-1 - the 'My Account' link of the Site Map page
        commonPage.clickSiteMapMyAccountLink();

        verifyMyAccountPageIsDisplayed();
    }

    @Test(description = "TC_MA_006 - Validate Breadcrump in 'My Account' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_MA_006_breadcrumbOfTheMyAccountPage() {
        loginAsTestAccount();

        // ER-1 - the breadcrumb of the 'My Account' page is displayed
        WebUI.verifyTrue(accountPage.isBreadcrumbDisplayed(), "The breadcrumb of the My Account page is not displayed");

        List<String> breadcrumbs = accountPage.getBreadcrumbItems();
        WebUI.verifyTrue(breadcrumbs.stream().anyMatch(item -> item.trim().equals("Account")),
                "The 'Account' entry of the breadcrumb is missing: " + breadcrumbs);
        WebUI.verifyTrue(commonPage.isBreadcrumbHomeIconDisplayed(),
                "The home icon of the breadcrumb of the My Account page is not displayed");

        // ER-1 - the breadcrumb works, the home entry leads to the Home page
        commonPage.clickBreadcrumbHomeLink();
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=common/home"),
                "The customer was not taken to the Home page by the breadcrumb, current URL: " + WebUI.getCurrentUrl());
    }

    @Test(description = "TC_MA_007 - Validate Page URL, Page Heading and Page Title of the 'My Account' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_MA_007_pageUrlHeadingAndTitleOfTheMyAccountPage() {
        loginAsTestAccount();

        // ER-1 - the page shows its URL, its title and its heading
        WebUI.verifyTrue(accountPage.isDisplayed(), "The My Account page is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle().trim(), EXPECTED_TITLE),
                "Unexpected page title of the My Account page");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/account"),
                "Unexpected page URL of the My Account page: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(WebUI.verifyEquals(accountPage.getHeading().trim(), EXPECTED_HEADING),
                "Unexpected page heading of the My Account page");
    }

    @Test(description = "TC_MA_008 - Validate the UI of 'My Account' page functionality")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_MA_008_uiOfTheMyAccountPage() {
        loginAsTestAccount();

        // ER-1 - the heading of the page
        WebUI.verifyTrue(WebUI.verifyEquals(accountPage.getHeading().trim(), EXPECTED_HEADING),
                "Unexpected page heading of the My Account page");

        // ER-1 - the sections of the dashboard
        List<String> sections = accountPage.getSectionHeadings();
        for (String section : EXPECTED_SECTIONS) {
            WebUI.verifyTrue(sections.stream().anyMatch(item -> item.trim().equals(section)),
                    "The section '" + section + "' is not displayed on the My Account page: " + sections);
        }

        // ER-1 - the links of the dashboard
        for (String link : EXPECTED_DASHBOARD_LINKS) {
            WebUI.verifyTrue(accountPage.isDashboardLinkPresent(link),
                    "The link '" + link + "' is not displayed on the My Account page");
        }

        // ER-1 - the options of the Right Column
        for (String option : EXPECTED_RIGHT_COLUMN_OPTIONS) {
            WebUI.verifyTrue(accountPage.isRightColumnLinkPresent(option),
                    "The option '" + option + "' is not displayed in the Right Column of the My Account page");
        }
    }

    @Test(description = "TC_MA_009 - Validate the 'My Account' page functionality in all the supported environments")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_MA_009_myAccountPageInSupportedEnvironments() {
        loginAsTestAccount();

        // ER-1 - the application is served by the configured environment
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "localhost/opencart"),
                "The application is not served by the configured environment");

        // The functionality of the page has to work in the environment that is used for the run
        verifyMyAccountPageIsDisplayed();
        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in");
    }
}
