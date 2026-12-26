package com.mahendra.projects.opencart.pages.wishlist;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

import java.util.List;

/**
 * My Wishlist page of the OpenCart storefront (route=account/wishlist).
 *
 * <p>The page shows the products of the wish list of the customer in a table with the columns
 * 'Image', 'Product Name', 'Model', 'Stock', 'Unit Price' and 'Action'. An empty wish list shows
 * the message 'Your wish list is empty.'</p>
 *
 * <p>The 'Remove' option of a product is an Ajax call, the application reloads the list of the
 * products of the wish list after it.</p>
 */
public class WishListPage {

    private final By container = ObjectUtils.getByLocatorFromConfig("wishlist.container");
    private final By heading = ObjectUtils.getByLocatorFromConfig("wishlist.heading");
    private final By table = ObjectUtils.getByLocatorFromConfig("wishlist.table");
    private final By columnHeader = ObjectUtils.getByLocatorFromConfig("wishlist.columnHeader");
    private final By productRow = ObjectUtils.getByLocatorFromConfig("wishlist.productRow");
    private final By productImageLink = ObjectUtils.getByLocatorFromConfig("wishlist.productImageLink");
    private final By productNameLink = ObjectUtils.getByLocatorFromConfig("wishlist.productNameLink");
    private final By productModel = ObjectUtils.getByLocatorFromConfig("wishlist.productModel");
    private final By productStock = ObjectUtils.getByLocatorFromConfig("wishlist.productStock");
    private final By productPrice = ObjectUtils.getByLocatorFromConfig("wishlist.productPrice");
    private final By addToCartButton = ObjectUtils.getByLocatorFromConfig("wishlist.addToCartButton");
    private final By removeButton = ObjectUtils.getByLocatorFromConfig("wishlist.removeButton");
    private final By emptyMessage = ObjectUtils.getByLocatorFromConfig("wishlist.emptyMessage");
    private final By continueButton = ObjectUtils.getByLocatorFromConfig("wishlist.continueButton");
    private final By breadcrumb = ObjectUtils.getByLocatorFromConfig("wishlist.breadcrumb");
    private final By breadcrumbItem = ObjectUtils.getByLocatorFromConfig("wishlist.breadcrumbItem");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(container, 10);
    }

    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    /** Number of the products of the wish list. */
    public int getProductCount() {
        return WebUI.getWebElements(productRow).size();
    }

    /** Titles of the columns of the table of the wish list. */
    public List<String> getColumnHeaders() {
        return WebUI.getListElementsText(columnHeader);
    }

    /** Names of the products of the wish list. */
    public List<String> getProductNames() {
        return WebUI.getListElementsText(productNameLink);
    }

    /** Models of the products of the wish list. */
    public List<String> getProductModels() {
        return WebUI.getListElementsText(productModel);
    }

    /** Stocks of the products of the wish list. */
    public List<String> getProductStocks() {
        return WebUI.getListElementsText(productStock);
    }

    /** Prices of the products of the wish list. */
    public List<String> getProductPrices() {
        return WebUI.getListElementsText(productPrice);
    }

    /** True when the wish list is empty and the page shows the message of an empty wish list. */
    public boolean isEmptyMessageDisplayed() {
        return WebUI.verifyElementVisible(emptyMessage);
    }

    /** Message of an empty wish list. */
    public String getEmptyMessage() {
        return WebUI.getTextElement(emptyMessage);
    }

    /** Clicks the 'Continue' button of the page, it leads to the 'My Account' page. */
    public void clickContinueButton() {
        WebUI.clickElement(continueButton);
    }

    /** Clicks the 'Remove' option of the product at the given position (1 based). */
    public void clickRemoveButton(int position) {
        // The success message of the application is displayed above the list of the products and
        // covers the 'Remove' option, the click is done with JavaScript to reach the option in
        // every state of the page.
        WebUI.clickElementWithJs(removeButtonByPosition(position));
    }

    /** Clicks the 'Add to Cart' option of the product at the given position (1 based). */
    public void clickAddToCartButton(int position) {
        WebUI.clickElement(addToCartButtonByPosition(position));
    }

    /** Clicks the name of the product at the given position (1 based). */
    public void clickProductName(int position) {
        WebUI.clickElement(productNameLinkByPosition(position));
    }

    /** Clicks the image of the product at the given position (1 based). */
    public void clickProductImage(int position) {
        WebUI.clickElement(productImageLinkByPosition(position));
    }

    /** True when the page shows the table of the wish list. */
    public boolean isTableDisplayed() {
        return WebUI.verifyElementVisible(table);
    }

    /** True when the page shows a breadcrumb. */
    public boolean isBreadcrumbDisplayed() {
        return WebUI.verifyElementVisible(breadcrumb);
    }

    /** Texts of the entries of the breadcrumb, the entry of the home icon holds no text. */
    public List<String> getBreadcrumbItems() {
        return WebUI.getListElementsText(breadcrumbItem);
    }

    /** Clicks the entry of the breadcrumb that holds the given text. */
    public void clickBreadcrumbItem(String itemText) {
        WebUI.clickElement(breadcrumbItemByText(itemText));
    }

    /**
     * Waits until the wish list holds the given number of products.
     *
     * @param count expected number of products
     * @param timeoutSeconds number of seconds to wait
     * @return true when the wish list holds the expected number of products
     */
    public boolean waitForProductCount(int count, int timeoutSeconds) {
        for (int attempt = 0; attempt < timeoutSeconds * 2; attempt++) {
            if (getProductCount() == count) {
                return true;
            }
            WebUI.sleep(0.5);
        }
        return getProductCount() == count;
    }

    // --- Dynamic locators ---

    private By removeButtonByPosition(int position) {
        return By.cssSelector("#wishlist tbody tr:nth-of-type(" + position + ") td:last-child a.btn-danger");
    }

    private By addToCartButtonByPosition(int position) {
        return By.cssSelector("#wishlist tbody tr:nth-of-type(" + position + ") td:last-child button");
    }

    private By productNameLinkByPosition(int position) {
        return By.cssSelector("#wishlist tbody tr:nth-of-type(" + position + ") td:nth-child(2) a");
    }

    private By productImageLinkByPosition(int position) {
        return By.cssSelector("#wishlist tbody tr:nth-of-type(" + position + ") td:nth-child(1) a");
    }

    private By breadcrumbItemByText(String itemText) {
        return By.xpath("//ul[@class='breadcrumb']//a[normalize-space(text())='" + itemText + "']");
    }
}
