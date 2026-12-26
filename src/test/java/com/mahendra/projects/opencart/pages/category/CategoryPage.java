package com.mahendra.projects.opencart.pages.category;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

/**
 * Category page of the OpenCart storefront (route=product/category).
 *
 * <p>The page shows the products of the category. A category without products shows the
 * 'There are no products to list in this category' message and a 'Continue' button that leads to
 * the Home page.</p>
 */
public class CategoryPage {

    private final By heading = ObjectUtils.getByLocatorFromConfig("category.heading");
    private final By emptyMessage = ObjectUtils.getByLocatorFromConfig("category.emptyMessage");
    private final By continueButton = ObjectUtils.getByLocatorFromConfig("category.continueButton");
    private final By product = ObjectUtils.getByLocatorFromConfig("category.product");
    private final By wishListButton = ObjectUtils.getByLocatorFromConfig("category.wishListButton");
    private final By listingAddToCartButton = ObjectUtils.getByLocatorFromConfig("listing.addToCartButton");
    private final By leftColumnLink = ObjectUtils.getByLocatorFromConfig("category.leftColumnLink");
    private final By desktopsMenuItem = ObjectUtils.getByLocatorFromConfig("nav.desktopsMenuItem");
    private final By showAllDesktopsLink = ObjectUtils.getByLocatorFromConfig("nav.showAllDesktopsLink");
    private final By zeroProductCategoryLink = ObjectUtils.getByLocatorFromConfig("nav.zeroProductCategoryLink");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(heading, 10);
    }

    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    public int getProductCount() {
        return WebUI.getWebElements(product).size();
    }

    /** True when the category holds the message that it has no products. */
    public boolean isEmptyMessageDisplayed() {
        return WebUI.verifyElementVisible(emptyMessage);
    }

    public String getEmptyMessage() {
        return WebUI.getTextElement(emptyMessage);
    }

    public boolean isContinueButtonDisplayed() {
        return WebUI.verifyElementVisible(continueButton);
    }

    /** Clicks the 'Continue' button of the category page, it leads to the Home page. */
    public void clickContinueButton() {
        WebUI.clickElement(continueButton);
    }

    /**
     * Opens the category without products of the 'Desktops' menu of the header.
     *
     * <p>The drop menu of the header reacts on a click, the mouse is moved over the menu entry
     * first as the scenario asks for it.</p>
     */
    public void clickZeroProductCategory() {
        WebUI.mouseHover(desktopsMenuItem);
        if (!WebUI.isElementVisible(zeroProductCategoryLink, 2)) {
            WebUI.clickElement(desktopsMenuItem);
        }
        WebUI.waitForElementVisible(zeroProductCategoryLink, 10);
        WebUI.clickElement(zeroProductCategoryLink);
    }

    /**
     * Opens the 'Desktops' category with the 'Show All Desktops' option of the main menu.
     *
     * <p>The drop menu of the header reacts on a click, the mouse is moved over the menu entry
     * first as the scenario asks for it.</p>
     */
    public void clickShowAllDesktops() {
        WebUI.mouseHover(desktopsMenuItem);
        if (!WebUI.isElementVisible(showAllDesktopsLink, 2)) {
            WebUI.clickElement(desktopsMenuItem);
        }
        WebUI.waitForElementVisible(showAllDesktopsLink, 10);
        WebUI.clickElement(showAllDesktopsLink);
    }

    /**
     * Clicks the category of the left column that holds the given text.
     *
     * @param categoryText text of the category, e.g. 'Mac ('
     */
    public void clickLeftColumnCategory(String categoryText) {
        WebUI.clickElement(leftColumnCategoryByText(categoryText));
    }

    /** True when the products of the category offer the 'Add to Wish List' option. */
    public boolean isWishListButtonDisplayed() {
        return WebUI.verifyElementVisible(wishListButton);
    }

    /** Adds the product at the given position (1 based) to the wish list. */
    public void clickWishListButton(int position) {
        WebUI.clickElement(wishListButtonByPosition(position));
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

    /** Name of the product at the given position (1 based). */
    public String getProductName(int position) {
        return WebUI.getTextElement(productNameByPosition(position));
    }

    // --- Dynamic locators ---

    private By leftColumnCategoryByText(String categoryText) {
        return By.xpath("//aside[@id='column-left']//a[contains(normalize-space(text()), '" + categoryText + "')]");
    }

    private By wishListButtonByPosition(int position) {
        return By.cssSelector("#product-list > div:nth-of-type(" + position
                + ") .product-thumb button[formaction*='account/wishlist.add']");
    }

    private By productNameByPosition(int position) {
        return By.cssSelector("#product-list > div:nth-of-type(" + position + ") .product-thumb h4 a");
    }

    /** 'Add to Cart' option of the product at the given position (1 based). */
    private By listingAddToCartButtonByPosition(int position) {
        return By.xpath("(//div[@id='product-list']//button[contains(@formaction,'checkout/cart.add')])["
                + position + "]");
    }
}
