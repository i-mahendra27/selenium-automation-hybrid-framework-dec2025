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
import com.mahendra.projects.opencart.pages.login.LoginPage;
import com.mahendra.projects.opencart.pages.order.OrderHistoryPage;
import com.mahendra.projects.opencart.pages.register.RegisterPage;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/*
 * TS_017 - Order History (TC_OH_001 ... TC_OH_010).
 *
 * Deviation of this build: the page is called 'Orders' (heading, page title and the entry of
 * the breadcrumb), the table of the orders has no column 'Customer' and the table is paginated.
 */
public class OrderHistoryTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final AccountPage accountPage = new AccountPage();
    private final OrderHistoryPage orderHistoryPage = new OrderHistoryPage();
    private final RegisterPage registerPage = new RegisterPage();
    private final LoginPage loginPage = new LoginPage();

    /** Heading of the Order History page of this build. */
    private static final String EXPECTED_HEADING = "Orders";

    /** Title of the Order History page of this build. */
    private static final String EXPECTED_TITLE = "Orders";

    /** Columns of the table of the orders. */
    private static final String[] EXPECTED_COLUMNS = {
            "Order ID", "No. of Products", "Status", "Total", "Date Added"
    };

    /** Number of the orders that are shown on one page of the table. */
    private static final int ORDERS_PER_PAGE = 10;

    /** Table of the orders, the name includes the configured prefix. */
    private static final String ORDER_TABLE = DatabaseHelpers.getTableName("order");

    /** Table of the products of the orders, the name includes the configured prefix. */
    private static final String ORDER_PRODUCT_TABLE = DatabaseHelpers.getTableName("order_product");

    /** Table of the statuses of the orders, the name includes the configured prefix. */
    private static final String ORDER_STATUS_TABLE = DatabaseHelpers.getTableName("order_status");

    /** Table of the customers, the name includes the configured prefix. */
    private static final String CUSTOMER_TABLE = DatabaseHelpers.getTableName("customer");

    /** Format of the date of an order that is displayed by the application. */
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

    /** Validates that the Order History page is displayed. */
    private void verifyOrderHistoryPageIsDisplayed() {
        WebUI.verifyTrue(orderHistoryPage.isDisplayed(),
                "The Order History page is not displayed, current URL: " + WebUI.getCurrentUrl());
        String currentUrl = WebUI.getCurrentUrl();
        WebUI.verifyTrue(WebUI.verifyContains(currentUrl, "route=account/order"),
                "The customer was not taken to the Order History page, current URL: " + currentUrl);
    }

    /** Reads the id of the customer of the test account. */
    private int readCustomerId() {
        String customerId = DatabaseHelpers.getSingleValue(
                "SELECT customer_id FROM " + CUSTOMER_TABLE + " WHERE email = ?",
                CommonPageOpenCart.getTestAccountEmail());

        return customerId == null ? 0 : Integer.parseInt(customerId.trim());
    }

    /**
     * Reads the orders of the test account from the database, the newest order first.
     *
     * @param customerId id of the customer
     * @param limit      number of the orders to read
     * @return the orders with their id, their total, their date, their status and the number of
     *         their products
     */
    private List<Map<String, Object>> readOrdersFromTheDatabase(int customerId, int limit) {
        return DatabaseHelpers.getRows(
                "SELECT o.order_id, o.total, o.date_added, s.name AS status_name,"
                        + " (SELECT COUNT(*) FROM " + ORDER_PRODUCT_TABLE + " op WHERE op.order_id = o.order_id)"
                        + " AS product_count FROM " + ORDER_TABLE + " o"
                        + " LEFT JOIN " + ORDER_STATUS_TABLE + " s ON s.order_status_id = o.order_status_id"
                        + " AND s.language_id = o.language_id"
                        + " WHERE o.customer_id = ? ORDER BY o.order_id DESC LIMIT ?",
                customerId, limit);
    }

    /** Reads the number of the orders of the test account. */
    private int readOrderCountFromTheDatabase(int customerId) {
        return DatabaseHelpers.getRowCount(
                "SELECT COUNT(*) FROM " + ORDER_TABLE + " WHERE customer_id = ?", customerId);
    }

    /** Removes the currency symbol and the thousands separator of a total of the application. */
    private double parseTotal(String text) {
        return Double.parseDouble(text.replaceAll("[^0-9.]", ""));
    }

    /** Removes the number sign of the id of an order of the application. */
    private String parseOrderId(String text) {
        return text.trim().replace("#", "");
    }

    /** Reads the date of an order of the database in the format of the application. */
    private String formatDate(Object dateAdded) {
        LocalDateTime dateTime;
        if (dateAdded instanceof LocalDateTime localDateTime) {
            dateTime = localDateTime;
        } else {
            dateTime = ((java.sql.Timestamp) dateAdded).toLocalDateTime();
        }
        return dateTime.format(DATE_FORMAT);
    }

    //  test cases

    @Test(description = "TC_OH_001 - Validate navigating to 'Order History' page from 'My Account' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_OH_001_orderHistoryPageFromTheMyAccountPage() {
        loginAsTestAccount();

        // ER-1 - the 'View your order history' link of the My Account page
        WebUI.verifyTrue(accountPage.isDashboardLinkPresent("View your order history"),
                "The link 'View your order history' is not displayed on the My Account page");
        accountPage.clickOrderHistory();

        // ER-1 - the customer is taken to the Order History page
        verifyOrderHistoryPageIsDisplayed();
    }

    @Test(description = "TC_OH_002 - Validate navigating to 'Order History' page from 'My Account' dropmenu")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_OH_002_orderHistoryPageFromTheMyAccountDropMenu() {
        loginAsTestAccount();

        // ER-1 - the 'Order History' option of the 'My Account' drop menu
        commonPage.clickMyAccountDropdownItem("Order History");

        verifyOrderHistoryPageIsDisplayed();
    }

    @Test(description = "TC_OH_003 - Validate navigating to 'Order History' page using 'Order History' Right Column option")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_OH_003_orderHistoryPageFromTheRightColumn() {
        loginAsTestAccount();

        // ER-1 - the 'Order History' option of the Right Column
        WebUI.verifyTrue(commonPage.isRightColumnOrderHistoryLinkPresent(),
                "The 'Order History' option of the Right Column is not displayed");
        commonPage.clickRightColumnOrderHistoryLink();

        verifyOrderHistoryPageIsDisplayed();
    }

    @Test(description = "TC_OH_004 - Validate navigating to 'Order History' page from 'Site Map' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_OH_004_orderHistoryPageFromTheSiteMapPage() {
        loginAsTestAccount();

        // The 'Site Map' link of the footer opens the Site Map page
        commonPage.clickFooterCustomerServiceLink("Site Map");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=information/sitemap"),
                "The customer was not taken to the Site Map page, current URL: " + WebUI.getCurrentUrl());

        // ER-1 - the 'Order History' link of the Site Map page
        WebUI.verifyTrue(commonPage.isSiteMapOrderHistoryLinkPresent(),
                "The 'Order History' link is not displayed on the Site Map page");
        commonPage.clickSiteMapOrderHistoryLink();

        verifyOrderHistoryPageIsDisplayed();
    }

    @Test(description = "TC_OH_005 - Validate navigating to 'Order History' page from Right Column options before logging into the Application")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_OH_005_orderHistoryPageFromTheRightColumnBeforeTheLogin() {
        commonPage.openApplication();
        WebUI.verifyTrue(commonPage.isLoginOptionPresent(),
                "The customer is logged in before the login of the scenario");

        // The 'Register' option of the 'My Account' drop menu opens the Register page
        commonPage.clickMyAccountDropdownItem("Register");
        WebUI.verifyTrue(registerPage.isFormDisplayed(), "The Register page is not displayed");

        // The 'Order History' option of the Right Column of the Register page leads to the Login
        // page, the application keeps the requested page of the customer.
        WebUI.verifyTrue(commonPage.isRightColumnOrderHistoryLinkPresent(),
                "The 'Order History' option of the Right Column is not displayed on the Register page");
        commonPage.clickRightColumnOrderHistoryLink();
        WebUI.verifyTrue(loginPage.isFormDisplayed(),
                "The Login page is not displayed, current URL: " + WebUI.getCurrentUrl());

        // ER-2 - the customer is logged in with the credentials of the test account
        loginPage.fillEmail(CommonPageOpenCart.getTestAccountEmail());
        loginPage.fillPassword(CommonPageOpenCart.getTestAccountPassword());
        loginPage.clickLoginButton();
        WebUI.waitForUrlContains("customer_token=", 20);
        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in");

        // ER-1 - the customer is taken to the Order History page
        verifyOrderHistoryPageIsDisplayed();
    }

    @Test(description = "TC_OH_006 - Validate all the orders made till date are displayed in the 'Order History' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_OH_006_allOrdersAreDisplayedInTheOrderHistoryPage() {
        loginAsTestAccount();

        // ER-1 - the 'Order History' option of the Right Column
        commonPage.clickRightColumnOrderHistoryLink();
        verifyOrderHistoryPageIsDisplayed();

        // ER-1 - the columns of the table of the orders
        WebUI.verifyTrue(orderHistoryPage.isTableDisplayed(), "The table of the orders is not displayed");
        List<String> headers = orderHistoryPage.getColumnHeaders();
        for (String column : EXPECTED_COLUMNS) {
            WebUI.verifyTrue(headers.stream().anyMatch(header -> header.trim().equals(column)),
                    "The column '" + column + "' is not displayed in the table of the orders: " + headers);
        }

        // ER-1 - all the orders of the customer are displayed, the table is paginated
        int customerId = readCustomerId();
        int orderCount = readOrderCountFromTheDatabase(customerId);
        WebUI.verifyTrue(WebUI.verifyContains(orderHistoryPage.getPaginationInfo(), "of " + orderCount),
                "The table of the orders does not show the " + orderCount + " orders of the customer: "
                        + orderHistoryPage.getPaginationInfo());

        // ER-1 - the details of the orders are displayed correctly
        List<String> orderIds = orderHistoryPage.getOrderIds();
        List<String> productCounts = orderHistoryPage.getProductCounts();
        List<String> statuses = orderHistoryPage.getStatuses();
        List<String> totals = orderHistoryPage.getTotals();
        List<String> dates = orderHistoryPage.getDateAdded();

        List<Map<String, Object>> orders = readOrdersFromTheDatabase(customerId, ORDERS_PER_PAGE);
        WebUI.verifyTrue(WebUI.verifyEquals(orderIds.size(), orders.size()),
                "The number of the orders of the table does not match the orders of the database");

        for (int i = 0; i < Math.min(orderIds.size(), orders.size()); i++) {
            Map<String, Object> order = orders.get(i);

            WebUI.verifyTrue(WebUI.verifyEquals(parseOrderId(orderIds.get(i)), String.valueOf(order.get("order_id"))),
                    "Unexpected order id in the table of the orders: " + orderIds.get(i));
            WebUI.verifyTrue(WebUI.verifyEquals(productCounts.get(i).trim(), String.valueOf(order.get("product_count"))),
                    "Unexpected number of products of the order " + orderIds.get(i) + ": " + productCounts.get(i));
            WebUI.verifyTrue(WebUI.verifyEquals(statuses.get(i).trim(), String.valueOf(order.get("status_name"))),
                    "Unexpected status of the order " + orderIds.get(i) + ": " + statuses.get(i));
            WebUI.verifyTrue(WebUI.verifyEquals(parseTotal(totals.get(i)),
                            ((BigDecimal) order.get("total")).doubleValue()),
                    "Unexpected total of the order " + orderIds.get(i) + ": " + totals.get(i));
            WebUI.verifyTrue(WebUI.verifyEquals(dates.get(i).trim(), formatDate(order.get("date_added"))),
                    "Unexpected date of the order " + orderIds.get(i) + ": " + dates.get(i));
        }
    }

    @Test(description = "TC_OH_007 - Validate Continue button in the 'Order History' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_OH_007_continueButtonOfTheOrderHistoryPage() {
        loginAsTestAccount();

        commonPage.clickRightColumnOrderHistoryLink();
        verifyOrderHistoryPageIsDisplayed();

        // ER-1 - the 'Continue' button of the Order History page
        WebUI.verifyTrue(orderHistoryPage.isContinueButtonDisplayed(),
                "The 'Continue' button is not displayed on the Order History page");
        orderHistoryPage.clickContinueButton();

        // ER-1 - the customer is taken to the My Account page
        WebUI.verifyTrue(accountPage.isDisplayed(),
                "The My Account page is not displayed, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/account"),
                "The customer was not taken to the My Account page, current URL: " + WebUI.getCurrentUrl());
    }

    @Test(description = "TC_OH_008 - Validate navigating to 'Order Information' page from 'Order History' page using 'View' icon option")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_OH_008_orderInformationPageFromTheOrderHistoryPage() {
        loginAsTestAccount();

        commonPage.clickRightColumnOrderHistoryLink();
        verifyOrderHistoryPageIsDisplayed();

        // ER-1 - the 'View' icon of an order of the table
        WebUI.verifyTrue(orderHistoryPage.isViewButtonDisplayed(),
                "The 'View' icon of the orders is not displayed on the Order History page");
        orderHistoryPage.clickViewButton();

        // ER-1 - the customer is taken to the Order Information page
        String currentUrl = WebUI.getCurrentUrl();
        WebUI.verifyTrue(WebUI.verifyContains(currentUrl, "route=account/order.info"),
                "The customer was not taken to the Order Information page, current URL: " + currentUrl);
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getPageTitle(), "Order #"),
                "Unexpected page title of the Order Information page: " + WebUI.getPageTitle());
    }

    @Test(description = "TC_OH_009 - Validate the Breadcrumb of 'Order History' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_OH_009_breadcrumbOfTheOrderHistoryPage() {
        loginAsTestAccount();

        commonPage.clickRightColumnOrderHistoryLink();
        verifyOrderHistoryPageIsDisplayed();

        // ER-1 - the breadcrumb of the Order History page is displayed
        WebUI.verifyTrue(orderHistoryPage.isBreadcrumbDisplayed(),
                "The breadcrumb of the Order History page is not displayed");
        List<String> breadcrumbs = orderHistoryPage.getBreadcrumbItems();
        WebUI.verifyTrue(breadcrumbs.stream().anyMatch(item -> item.trim().equals("Account")),
                "The 'Account' entry of the breadcrumb is missing: " + breadcrumbs);
        WebUI.verifyTrue(breadcrumbs.stream().anyMatch(item -> item.trim().equals(EXPECTED_HEADING)),
                "The '" + EXPECTED_HEADING + "' entry of the breadcrumb is missing: " + breadcrumbs);

        // ER-1 - the breadcrumb works, the 'Account' entry leads to the My Account page
        orderHistoryPage.clickBreadcrumbAccountLink();
        WebUI.verifyTrue(accountPage.isDisplayed(),
                "The My Account page is not displayed, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/account"),
                "The customer was not taken to the My Account page by the breadcrumb, current URL: "
                        + WebUI.getCurrentUrl());
    }

    @Test(description = "TC_OH_010 - Validate the Page URL, Page Heading and Page Title of 'Order History' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_OH_010_pageUrlHeadingAndTitleOfTheOrderHistoryPage() {
        loginAsTestAccount();

        commonPage.clickRightColumnOrderHistoryLink();
        verifyOrderHistoryPageIsDisplayed();

        // ER-1 - the page shows its URL, its title and its heading
        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle().trim(), EXPECTED_TITLE),
                "Unexpected page title of the Order History page");
        WebUI.verifyTrue(WebUI.verifyEquals(orderHistoryPage.getHeading().trim(), EXPECTED_HEADING),
                "Unexpected page heading of the Order History page");
    }
}
