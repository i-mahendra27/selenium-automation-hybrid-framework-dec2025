package com.mahendra.projects.opencart.pages.search;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

import java.util.List;

/**
 * Search results page of the OpenCart storefront (route=product/search).
 *
 * <p>The page holds the 'display control' of the results (the 'Product Compare' link, the 'List'
 * and the 'Grid' option, the 'Sort By' and the 'Show' drop down fields) and the list of the
 * products that match the search criteria.</p>
 *
 * <p>Deviation of the installed build: the 'List' and the 'Grid' option are not links, they switch
 * the layout of the product list with JavaScript and mark the active option with the 'active'
 * class.</p>
 */
public class SearchResultPage {

    private final By resultProduct = ObjectUtils.getByLocatorFromConfig("search.resultProduct");
    private final By resultProductName = ObjectUtils.getByLocatorFromConfig("search.resultProductName");
    private final By resultProductImage = ObjectUtils.getByLocatorFromConfig("search.resultProductImage");
    private final By addToCartButton = ObjectUtils.getByLocatorFromConfig("search.addToCartButton");
    private final By listingAddToCartButton = ObjectUtils.getByLocatorFromConfig("listing.addToCartButton");
    private final By listingCompareButton = ObjectUtils.getByLocatorFromConfig("listing.compareButton");
    private final By wishListButton = ObjectUtils.getByLocatorFromConfig("search.wishListButton");
    private final By compareProductButton = ObjectUtils.getByLocatorFromConfig("search.compareProductButton");
    private final By noResultMessage = ObjectUtils.getByLocatorFromConfig("search.noResultMessage");
    private final By productList = ObjectUtils.getByLocatorFromConfig("search.productList");
    private final By displayControl = ObjectUtils.getByLocatorFromConfig("search.displayControl");
    private final By compareLink = ObjectUtils.getByLocatorFromConfig("search.compareLink");
    private final By listButton = ObjectUtils.getByLocatorFromConfig("search.listButton");
    private final By gridButton = ObjectUtils.getByLocatorFromConfig("search.gridButton");
    private final By sortDropdown = ObjectUtils.getByLocatorFromConfig("search.sortDropdown");
    private final By sortOption = ObjectUtils.getByLocatorFromConfig("search.sortOption");
    private final By limitDropdown = ObjectUtils.getByLocatorFromConfig("search.limitDropdown");
    private final By limitOption = ObjectUtils.getByLocatorFromConfig("search.limitOption");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(resultProduct, 10);
    }

    public int getResultCount() {
        // The results are loaded with the page, the count is taken when they are there.
        WebUI.waitForElementPresent(resultProduct, 10);
        return WebUI.getWebElements(resultProduct).size();
    }

    public List<String> getResultNames() {
        return WebUI.getListElementsText(resultProductName);
    }

    public boolean isAddToCartButtonDisplayed() {
        return WebUI.verifyElementVisible(addToCartButton);
    }

    /** Adds the first product of the result list to the shopping cart. */
    public void clickAddToCartButton() {
        WebUI.clickElement(addToCartButton);
    }

    /**
     * Adds the product at the given position (1 based) to the shopping cart.
     *
     * <p>The option is located with its 'formaction', the 'title' attribute of the option is moved
     * to the 'aria-label' attribute by the tool tip of the theme as soon as the option is hovered.
     * </p>
     */
    public void clickAddToCartButton(int position) {
        WebUI.clickElement(listingAddToCartButtonByPosition(position));
    }

    /**
     * Adds the product at the given position (1 based) to the comparison list.
     *
     * <p>The option is located with its 'formaction', the 'title' attribute of the option is moved
     * to the 'aria-label' attribute by the tool tip of the theme as soon as the option is hovered.
     * </p>
     */
    public void clickCompareButton(int position) {
        WebUI.clickElement(listingCompareButtonByPosition(position));
    }

    /** True when the application shows the 'no product found' message. */
    public boolean isNoResultMessageDisplayed() {
        return WebUI.verifyElementVisible(noResultMessage);
    }

    /** Text of the message that is shown when no product matches the search criteria. */
    public String getNoResultMessage() {
        return WebUI.getTextElement(noResultMessage);
    }

    /** True when the display control of the results is displayed. */
    public boolean isDisplayControlDisplayed() {
        return WebUI.verifyElementVisible(displayControl);
    }

    /** True when the 'Add to Wish List' option of the products is displayed. */
    public boolean isWishListButtonDisplayed() {
        return WebUI.verifyElementVisible(wishListButton);
    }

    /** Adds the product at the given position (1 based) to the wish list. */
    public void clickWishListButton(int position) {
        WebUI.clickElement(wishListButtonByPosition(position));
    }

    /** True when the 'Compare this Product' option of the products is displayed. */
    public boolean isCompareProductButtonDisplayed() {
        return WebUI.verifyElementVisible(compareProductButton);
    }

    /** True when the 'Product Compare' link of the display control is displayed. */
    public boolean isCompareLinkDisplayed() {
        return WebUI.verifyElementVisible(compareLink);
    }

    /** Clicks the 'Product Compare' link of the display control. */
    public void clickCompareLink() {
        WebUI.clickElement(compareLink);
    }

    /** Clicks the 'List' option of the display control. */
    public void clickListButton() {
        WebUI.clickElement(listButton);
    }

    /** Clicks the 'Grid' option of the display control. */
    public void clickGridButton() {
        WebUI.clickElement(gridButton);
    }

    /** True when the 'List' option of the display control is the active one. */
    public boolean isListViewActive() {
        return WebUI.getAttributeElement(listButton, "class").contains("active");
    }

    /** True when the 'Grid' option of the display control is the active one. */
    public boolean isGridViewActive() {
        return WebUI.getAttributeElement(gridButton, "class").contains("active");
    }

    /** Class of the product list, it holds the layout of the results. */
    public String getProductListClass() {
        return WebUI.getAttributeElement(productList, "class");
    }

    /** Clicks the name of the product at the given position (1 based). */
    public void clickResultProductName(int position) {
        WebUI.clickElement(resultProductNameByPosition(position));
    }

    /** Clicks the image of the product at the given position (1 based). */
    public void clickResultProductImage(int position) {
        WebUI.clickElement(resultProductImageByPosition(position));
    }

    /** Selects the given option of the 'Sort By' drop down field. */
    public void selectSortOption(String optionText) {
        WebUI.selectOptionByText(sortDropdown, optionText);
        // The drop down field reloads the page with the chosen sorting.
        WebUI.waitForUrlContains("sort=", 15);
    }

    /** Text of the option that is selected in the 'Sort By' drop down field. */
    public String getSelectedSortOption() {
        return WebUI.getListElementsText(sortOption).get(WebUI.getSelectedOptionIndex(sortDropdown));
    }

    /** Selects the given option of the 'Show' drop down field. */
    public void selectLimitOption(String optionText) {
        WebUI.selectOptionByText(limitDropdown, optionText);
        // The drop down field reloads the page with the chosen number of products.
        WebUI.waitForUrlContains("limit=", 15);
    }

    /** Text of the option that is selected in the 'Show' drop down field. */
    public String getSelectedLimitOption() {
        return WebUI.getListElementsText(limitOption).get(WebUI.getSelectedOptionIndex(limitDropdown));
    }

    /** Name of the product at the given position (1 based). */
    private By resultProductNameByPosition(int position) {
        return By.cssSelector("#product-list > div:nth-of-type(" + position + ") .product-thumb h4 a");
    }

    /** Image of the product at the given position (1 based). */
    private By resultProductImageByPosition(int position) {
        return By.cssSelector("#product-list > div:nth-of-type(" + position + ") .product-thumb .image a");
    }

    /** 'Add to Wish List' option of the product at the given position (1 based). */
    private By wishListButtonByPosition(int position) {
        return By.cssSelector("#product-list > div:nth-of-type(" + position
                + ") .product-thumb button[formaction*='account/wishlist.add']");
    }

    /** 'Add to Cart' option of the product at the given position (1 based). */
    private By listingAddToCartButtonByPosition(int position) {
        return By.xpath("(//div[@id='product-list']//button[contains(@formaction,'checkout/cart.add')])["
                + position + "]");
    }

    /** 'Compare this Product' option of the product at the given position (1 based). */
    private By listingCompareButtonByPosition(int position) {
        return By.xpath("(//div[@id='product-list']//button[contains(@formaction,'product/compare.add')])["
                + position + "]");
    }
}
