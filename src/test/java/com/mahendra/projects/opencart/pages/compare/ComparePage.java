package com.mahendra.projects.opencart.pages.compare;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

/**
 * Product comparison page of the OpenCart storefront (route=product/compare).
 *
 * <p>The page shows the products of the comparison list of the customer in a table, every column
 * of the table holds one product. The last row of the table holds the 'Add to Cart' option and
 * the 'Remove' option of every product.</p>
 *
 * <p>Deviation of the installed build: every product of the comparison list uses the same id for
 * its 'Add to Cart' option ('button-confirm'), the option of a product is therefore addressed with
 * its position in the table.</p>
 */
public class ComparePage {

    private final By container = ObjectUtils.getByLocatorFromConfig("compare.container");
    private final By addToCartButton = ObjectUtils.getByLocatorFromConfig("compare.addToCartButton");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(container, 10);
    }

    /** Number of the products of the comparison list. */
    public int getProductCount() {
        return WebUI.getWebElements(addToCartButton).size();
    }

    /** True when the 'Add to Cart' option of a product of the comparison list is displayed. */
    public boolean isAddToCartButtonDisplayed() {
        return WebUI.verifyElementVisible(addToCartButton);
    }

    /** Adds the product at the given position (1 based) to the shopping cart. */
    public void clickAddToCartButton(int position) {
        WebUI.clickElement(addToCartButtonByPosition(position));
    }

    // --- Dynamic locators ---

    private By addToCartButtonByPosition(int position) {
        return By.xpath("(//div[@id='product-compare']//button[@id='button-confirm'])[" + position + "]");
    }
}
