package com.mahendra.projects.opencart.pages.product;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

import java.util.List;

/**
 * Product page of the OpenCart storefront (route=product/product).
 */
public class ProductPage {

    private final By addToCartButton = ObjectUtils.getByLocatorFromConfig("product.addToCartButton");
    private final By addToCartForm = ObjectUtils.getByLocatorFromConfig("product.addToCartForm");
    private final By quantityInput = ObjectUtils.getByLocatorFromConfig("product.quantityInput");
    private final By name = ObjectUtils.getByLocatorFromConfig("product.name");
    private final By price = ObjectUtils.getByLocatorFromConfig("product.price");
    private final By wishListButton = ObjectUtils.getByLocatorFromConfig("product.wishListButton");
    private final By compareButton = ObjectUtils.getByLocatorFromConfig("product.compareButton");
    private final By relatedProductsHeading = ObjectUtils.getByLocatorFromConfig("product.relatedProductsHeading");
    private final By relatedProductName = ObjectUtils.getByLocatorFromConfig("product.relatedProductName");
    private final By relatedWishListButton = ObjectUtils.getByLocatorFromConfig("product.relatedWishListButton");
    private final By relatedAddToCartButton = ObjectUtils.getByLocatorFromConfig("product.relatedAddToCartButton");
    private final By productCode = ObjectUtils.getByLocatorFromConfig("product.productCode");
    private final By mainImage = ObjectUtils.getByLocatorFromConfig("product.mainImage");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(name, 10);
    }

    public String getName() {
        return WebUI.getTextElement(name);
    }

    public String getPrice() {
        return WebUI.getTextElement(price);
    }

    public boolean isAddToCartButtonDisplayed() {
        return WebUI.verifyElementVisible(addToCartButton);
    }

    /** Adds the product to the shopping cart. */
    public void clickAddToCartButton() {
        WebUI.clickElement(addToCartButton);
    }

    /** Text of the 'Add to Cart' option of the product. */
    public String getAddToCartButtonText() {
        return WebUI.getTextElement(addToCartButton).trim();
    }

    /** True when the 'Add to Cart' option of the product can be used. */
    public boolean isAddToCartButtonEnabled() {
        return WebUI.isElementEnabled(addToCartButton, 5);
    }

    /** True when the quantity field of the product is displayed. */
    public boolean isQuantityInputDisplayed() {
        return WebUI.verifyElementVisible(quantityInput);
    }

    /** Value of the quantity field of the product. */
    public String getQuantity() {
        return WebUI.getAttributeElement(quantityInput, "value");
    }

    /** True when the 'Add to Cart' option belongs to the form of the product. */
    public boolean isAddToCartFormDisplayed() {
        return WebUI.verifyElementVisible(addToCartForm);
    }

    /** True when the 'Add to Wish List' option of the product is displayed. */
    public boolean isWishListButtonDisplayed() {
        return WebUI.verifyElementVisible(wishListButton);
    }

    /** Adds the product to the wish list of the customer. */
    public void clickWishListButton() {
        WebUI.clickElement(wishListButton);
    }

    /** True when the page shows the 'Related Products' section. */
    public boolean isRelatedProductsDisplayed() {
        return WebUI.verifyElementVisible(relatedProductsHeading);
    }

    /** Names of the products of the 'Related Products' section. */
    public List<String> getRelatedProductNames() {
        return WebUI.getListElementsText(relatedProductName);
    }

    /** Name of the related product at the given position (1 based). */
    public String getRelatedProductName(int position) {
        return WebUI.getTextElement(relatedProductNameByPosition(position));
    }

    /** Adds the related product at the given position (1 based) to the wish list. */
    public void clickRelatedWishListButton(int position) {
        WebUI.clickElement(relatedWishListButtonByPosition(position));
    }

    /** Adds the related product at the given position (1 based) to the shopping cart. */
    public void clickRelatedAddToCartButton(int position) {
        WebUI.clickElement(relatedAddToCartButtonByPosition(position));
    }

    /** Adds the product itself to the comparison list. */
    public void clickCompareButton() {
        WebUI.clickElement(compareButton);
    }

    /** Code of the product ('Product Code: ...'), the text of the entry holds the label too. */
    public String getProductCode() {
        String code = WebUI.getTextElement(productCode).trim();
        int separator = code.indexOf(':');
        return separator < 0 ? code : code.substring(separator + 1).trim();
    }

    /** Source of the main image of the product. */
    public String getMainImageSource() {
        return WebUI.getAttributeElement(mainImage, "src");
    }

    // --- Dynamic locators ---

    private By relatedProductNameByPosition(int position) {
        return By.xpath("(//h3[normalize-space(text())='Related Products']/following-sibling::div[1]//h4/a)[" + position + "]");
    }

    private By relatedWishListButtonByPosition(int position) {
        return By.xpath("(//h3[normalize-space(text())='Related Products']/following-sibling::div[1]"
                + "//button[contains(@formaction,'account/wishlist.add')])[" + position + "]");
    }

    private By relatedAddToCartButtonByPosition(int position) {
        return By.xpath("(//h3[normalize-space(text())='Related Products']/following-sibling::div[1]"
                + "//button[contains(@formaction,'checkout/cart.add')])[" + position + "]");
    }
}
