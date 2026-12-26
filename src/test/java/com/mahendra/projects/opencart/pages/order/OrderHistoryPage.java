package com.mahendra.projects.opencart.pages.order;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

import java.util.List;

/**
 * Order History page of the OpenCart storefront (route=account/order).
 *
 * <p>The page of this build is called 'Orders': the heading and the title of the page hold that
 * name, the breadcrumb of the page holds 'Account' and 'Orders'. The table of the page holds the
 * orders of the customer with the columns 'Order ID', 'No. of Products', 'Status', 'Total' and
 * 'Date Added', the last column holds the 'View' icon of the order.</p>
 */
public class OrderHistoryPage {

    private final By container = ObjectUtils.getByLocatorFromConfig("orderHistory.container");
    private final By heading = ObjectUtils.getByLocatorFromConfig("orderHistory.heading");
    private final By table = ObjectUtils.getByLocatorFromConfig("orderHistory.table");
    private final By columnHeader = ObjectUtils.getByLocatorFromConfig("orderHistory.columnHeader");
    private final By orderRow = ObjectUtils.getByLocatorFromConfig("orderHistory.orderRow");
    private final By orderId = ObjectUtils.getByLocatorFromConfig("orderHistory.orderId");
    private final By productCount = ObjectUtils.getByLocatorFromConfig("orderHistory.productCount");
    private final By status = ObjectUtils.getByLocatorFromConfig("orderHistory.status");
    private final By total = ObjectUtils.getByLocatorFromConfig("orderHistory.total");
    private final By dateAdded = ObjectUtils.getByLocatorFromConfig("orderHistory.dateAdded");
    private final By viewButton = ObjectUtils.getByLocatorFromConfig("orderHistory.viewButton");
    private final By continueButton = ObjectUtils.getByLocatorFromConfig("orderHistory.continueButton");
    private final By pagination = ObjectUtils.getByLocatorFromConfig("orderHistory.pagination");
    private final By paginationInfo = ObjectUtils.getByLocatorFromConfig("orderHistory.paginationInfo");
    private final By breadcrumb = ObjectUtils.getByLocatorFromConfig("orderHistory.breadcrumb");
    private final By breadcrumbItem = ObjectUtils.getByLocatorFromConfig("orderHistory.breadcrumbItem");
    private final By breadcrumbAccountLink = ObjectUtils.getByLocatorFromConfig("orderHistory.breadcrumbAccountLink");

    /** True when the Order History page is displayed. */
    public boolean isDisplayed() {
        return WebUI.isElementVisible(heading, 20);
    }

    /** Heading of the page ('Orders'). */
    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    /** True when the table of the orders is displayed. */
    public boolean isTableDisplayed() {
        return WebUI.verifyElementVisible(table);
    }

    /** Titles of the columns of the table of the orders. */
    public List<String> getColumnHeaders() {
        return WebUI.getListElementsText(columnHeader);
    }

    /** Number of the orders that are shown on the page. */
    public int getOrderCount() {
        return WebUI.getWebElements(orderRow).size();
    }

    /** Ids of the orders that are shown on the page, for example '#76'. */
    public List<String> getOrderIds() {
        return WebUI.getListElementsText(orderId);
    }

    /** Numbers of the products of the orders that are shown on the page. */
    public List<String> getProductCounts() {
        return WebUI.getListElementsText(productCount);
    }

    /** Statuses of the orders that are shown on the page, for example 'Pending'. */
    public List<String> getStatuses() {
        return WebUI.getListElementsText(status);
    }

    /** Totals of the orders that are shown on the page, for example '$252.00'. */
    public List<String> getTotals() {
        return WebUI.getListElementsText(total);
    }

    /** Dates the orders were added, for example '14/11/2026'. */
    public List<String> getDateAdded() {
        return WebUI.getListElementsText(dateAdded);
    }

    /** True when the 'View' icon of the orders is displayed. */
    public boolean isViewButtonDisplayed() {
        return WebUI.verifyElementVisible(viewButton);
    }

    /** Clicks the 'View' icon of the first order of the page. */
    public void clickViewButton() {
        WebUI.clickElement(viewButton);
    }

    /** True when the 'Continue' button of the page is displayed. */
    public boolean isContinueButtonDisplayed() {
        return WebUI.verifyElementVisible(continueButton);
    }

    /** Clicks the 'Continue' button of the page, it leads to the My Account page. */
    public void clickContinueButton() {
        WebUI.clickElement(continueButton);
    }

    /** True when the pagination of the table of the orders is displayed. */
    public boolean isPaginationDisplayed() {
        return WebUI.verifyElementVisible(pagination);
    }

    /** Information about the shown orders, for example 'Showing 1 to 10 of 46 (5 Pages)'. */
    public String getPaginationInfo() {
        return WebUI.getTextElement(paginationInfo).trim();
    }

    /** True when the page shows a breadcrumb. */
    public boolean isBreadcrumbDisplayed() {
        return WebUI.verifyElementVisible(breadcrumb);
    }

    /** Texts of the entries of the breadcrumb, the entry of the home icon holds no text. */
    public List<String> getBreadcrumbItems() {
        return WebUI.getListElementsText(breadcrumbItem);
    }

    /** Clicks the 'Account' entry of the breadcrumb, it leads to the My Account page. */
    public void clickBreadcrumbAccountLink() {
        WebUI.clickElement(breadcrumbAccountLink);
    }
}
