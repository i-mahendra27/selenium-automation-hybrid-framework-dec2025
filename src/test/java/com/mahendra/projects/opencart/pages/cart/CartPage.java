package com.mahendra.projects.opencart.pages.cart;

import com.mahendra.exceptions.FrameworkException;
import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;

import java.util.List;

/**
 * Shopping cart page of the OpenCart storefront (route=checkout/cart).
 *
 * <p>The page shows the products of the cart in a table with the columns 'Image', 'Product',
 * 'Quantity', 'Unit Price' and 'Total'. An empty cart shows the message 'Your shopping cart is
 * empty!' and a 'Continue' button that leads to the Home page.</p>
 *
 * <p>The changes of the cart (the update and the removal of a product) and the options of the
 * accordion ('Use Coupon Code' and 'Estimate Shipping & Taxes') are Ajax calls, the application
 * reloads the content of the cart after every change.</p>
 */
public class CartPage {

    private final By heading = ObjectUtils.getByLocatorFromConfig("cart.heading");
    private final By continueShoppingLink = ObjectUtils.getByLocatorFromConfig("cart.continueShoppingLink");
    private final By productRow = ObjectUtils.getByLocatorFromConfig("cart.productRow");
    private final By total = ObjectUtils.getByLocatorFromConfig("cart.total");
    private final By productNameLink = ObjectUtils.getByLocatorFromConfig("cart.productNameLink");
    private final By quantityInput = ObjectUtils.getByLocatorFromConfig("cart.quantityInput");
    private final By productImage = ObjectUtils.getByLocatorFromConfig("cart.productImage");
    private final By productModel = ObjectUtils.getByLocatorFromConfig("cart.productModel");
    private final By unitPrice = ObjectUtils.getByLocatorFromConfig("cart.unitPrice");
    private final By productTotal = ObjectUtils.getByLocatorFromConfig("cart.productTotal");
    private final By updateButton = ObjectUtils.getByLocatorFromConfig("cart.updateButton");
    private final By removeButton = ObjectUtils.getByLocatorFromConfig("cart.removeButton");
    private final By emptyMessage = ObjectUtils.getByLocatorFromConfig("cart.emptyMessage");
    private final By emptyContinueButton = ObjectUtils.getByLocatorFromConfig("cart.emptyContinueButton");
    private final By totalRowTitle = ObjectUtils.getByLocatorFromConfig("cart.totalRowTitle");
    private final By checkoutButton = ObjectUtils.getByLocatorFromConfig("cart.checkoutButton");
    private final By couponForm = ObjectUtils.getByLocatorFromConfig("cart.couponForm");
    private final By couponSectionButton = ObjectUtils.getByLocatorFromConfig("cart.couponSectionButton");
    private final By couponInput = ObjectUtils.getByLocatorFromConfig("cart.couponInput");
    private final By applyCouponButton = ObjectUtils.getByLocatorFromConfig("cart.applyCouponButton");
    private final By couponRemoveButton = ObjectUtils.getByLocatorFromConfig("cart.couponRemoveButton");
    private final By quoteForm = ObjectUtils.getByLocatorFromConfig("cart.quoteForm");
    private final By shippingSectionButton = ObjectUtils.getByLocatorFromConfig("cart.shippingSectionButton");
    private final By countrySelect = ObjectUtils.getByLocatorFromConfig("cart.countrySelect");
    private final By zoneSelect = ObjectUtils.getByLocatorFromConfig("cart.zoneSelect");
    private final By postcodeInput = ObjectUtils.getByLocatorFromConfig("cart.postcodeInput");
    private final By getQuotesButton = ObjectUtils.getByLocatorFromConfig("cart.getQuotesButton");
    private final By countryError = ObjectUtils.getByLocatorFromConfig("cart.countryError");
    private final By zoneError = ObjectUtils.getByLocatorFromConfig("cart.zoneError");
    private final By postcodeError = ObjectUtils.getByLocatorFromConfig("cart.postcodeError");
    private final By shippingModal = ObjectUtils.getByLocatorFromConfig("cart.shippingModal");
    private final By shippingModalText = ObjectUtils.getByLocatorFromConfig("cart.shippingModalText");
    private final By shippingMethodRadio = ObjectUtils.getByLocatorFromConfig("cart.shippingMethodRadio");
    private final By shippingMethodLabel = ObjectUtils.getByLocatorFromConfig("cart.shippingMethodLabel");
    private final By applyShippingButton = ObjectUtils.getByLocatorFromConfig("cart.applyShippingButton");
    private final By closeShippingModalButton = ObjectUtils.getByLocatorFromConfig("cart.closeShippingModalButton");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(heading, 10);
    }

    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    public int getProductCount() {
        return WebUI.getWebElements(productRow).size();
    }

    public String getTotal() {
        return WebUI.getTextElement(total);
    }

    public boolean isContinueShoppingLinkDisplayed() {
        return WebUI.verifyElementVisible(continueShoppingLink);
    }

    /** Clicks the 'Continue Shopping' button, it leads to the Home page. */
    public void clickContinueShoppingLink() {
        WebUI.clickElement(continueShoppingLink);
    }

    /** Names of the products that are displayed in the cart. */
    public List<String> getProductNames() {
        return WebUI.getListElementsText(productNameLink);
    }

    /** Quantity of the product at the given position (1 based). */
    public String getQuantity(int position) {
        return WebUI.getAttributeElement(quantityInputByPosition(position), "value");
    }

    /** Source of the image of the product at the given position (1 based). */
    public String getProductImageSource(int position) {
        return WebUI.getAttributeElement(productImageByPosition(position), "src");
    }

    /** Model of the product at the given position (1 based), the text of the cell holds the label too. */
    public String getProductModel(int position) {
        String model = WebUI.getTextElement(productModelByPosition(position)).trim();
        int separator = model.indexOf(':');
        return separator < 0 ? model : model.substring(separator + 1).trim();
    }

    /** Unit price of the product at the given position (1 based). */
    public String getUnitPrice(int position) {
        return WebUI.getTextElement(unitPriceByPosition(position)).trim();
    }

    /** Total price of the product at the given position (1 based). */
    public String getProductTotal(int position) {
        return WebUI.getTextElement(productTotalByPosition(position)).trim();
    }

    /** Enters the given quantity into the quantity field of the product at the given position (1 based). */
    public void setQuantity(int position, String quantity) {
        WebUI.clearAndFillText(quantityInputByPosition(position), quantity);
    }

    /** Clicks the 'Update' option of the product at the given position (1 based). */
    public void clickUpdateButton(int position) {
        WebUI.clickElement(updateButtonByPosition(position));
    }

    /** Clicks the 'Remove' option of the product at the given position (1 based). */
    public void clickRemoveButton(int position) {
        WebUI.clickElement(removeButtonByPosition(position));
    }

    /**
     * Waits until the cart holds the given number of products.
     *
     * @param count expected number of products
     * @param timeoutSeconds number of seconds to wait
     * @return true when the cart holds the expected number of products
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

    /**
     * Waits until the quantity field of the product at the given position holds the given value.
     *
     * @param position position of the product (1 based)
     * @param quantity expected quantity
     * @param timeoutSeconds number of seconds to wait
     * @return true when the quantity field holds the expected value
     */
    public boolean waitForQuantity(int position, String quantity, int timeoutSeconds) {
        for (int attempt = 0; attempt < timeoutSeconds * 2; attempt++) {
            if (getProductCount() > 0 && quantity.equals(getQuantity(position))) {
                return true;
            }
            WebUI.sleep(0.5);
        }
        return getProductCount() > 0 && quantity.equals(getQuantity(position));
    }

    /** True when the cart is empty and the page shows the message of an empty cart. */
    public boolean isEmptyMessageDisplayed() {
        return WebUI.verifyElementVisible(emptyMessage, 10);
    }

    /** Message of an empty cart. */
    public String getEmptyMessage() {
        return WebUI.getTextElement(emptyMessage).trim();
    }

    /** Clicks the 'Continue' button of an empty cart, it leads to the Home page. */
    public void clickEmptyContinueButton() {
        WebUI.clickElement(emptyContinueButton);
    }

    /** Titles of the rows of the table of the totals of the cart. */
    public List<String> getTotalRowTitles() {
        return WebUI.getListElementsText(totalRowTitle);
    }

    /** True when the page shows the 'Checkout' button. */
    public boolean isCheckoutButtonDisplayed() {
        return WebUI.verifyElementVisible(checkoutButton);
    }

    /** Clicks the 'Checkout' button of the cart page, it leads to the Checkout page. */
    public void clickCheckoutButton() {
        WebUI.clickElement(checkoutButton);
    }

    /** True when the page shows the 'Use Coupon Code' section. */
    public boolean isCouponFormDisplayed() {
        return WebUI.verifyElementVisible(couponForm);
    }

    /** Opens the 'Use Coupon Code' section of the page, it is folded up by default. */
    public void clickCouponSectionButton() {
        WebUI.clickElement(couponSectionButton);
        WebUI.verifyElementVisible(couponInput, 10);
    }

    /** Placeholder of the field of the coupon code. */
    public String getCouponPlaceholder() {
        return WebUI.getAttributeElement(couponInput, "placeholder");
    }

    /** Enters the given coupon code into the field of the coupon code. */
    public void setCouponCode(String couponCode) {
        WebUI.clearAndFillText(couponInput, couponCode);
    }

    /** Clicks the 'Apply Coupon' button, it is an Ajax call of the coupon of the cart. */
    public void clickApplyCouponButton() {
        WebUI.clickElement(applyCouponButton);
    }

    /** True when the page shows the 'Remove' option of the applied coupon. */
    public boolean isCouponRemoveButtonDisplayed() {
        return WebUI.verifyElementVisible(couponRemoveButton, 10);
    }

    /** True when the page shows the 'Estimate Shipping & Taxes' section. */
    public boolean isQuoteFormDisplayed() {
        return WebUI.verifyElementVisible(quoteForm);
    }

    /** Opens the 'Estimate Shipping & Taxes' section of the page, it is folded up by default. */
    public void clickShippingSectionButton() {
        WebUI.clickElement(shippingSectionButton);
        WebUI.verifyElementVisible(getQuotesButton, 10);
    }

    /**
     * Selects the empty option of the country of the estimate of the shipping.
     *
     * <p>The country of the session is selected by default, the option of the customer that does
     * not choose a country is the empty option of the list.</p>
     */
    public void selectEmptyCountry() {
        WebUI.selectOptionByValue(countrySelect, "");
    }

    /**
     * Selects the country of the estimate of the shipping.
     *
     * <p>The application loads the list of the regions of the chosen country with an Ajax call when
     * the country changes, the event of the change is dispatched again because the country of the
     * session is already the chosen one.</p>
     *
     * @param countryName name of the country
     */
    public void selectCountry(String countryName) {
        for (int attempt = 0; attempt < 10; attempt++) {
            try {
                WebUI.selectOptionByText(countrySelect, countryName);
                WebUI.getJsExecutor().executeScript("arguments[0].dispatchEvent(new Event('change'));",
                        WebUI.getWebElement(countrySelect));
                return;
            } catch (StaleElementReferenceException e) {
                // The application replaced the list of the countries while it was read, the
                // country is chosen again.
                WebUI.sleep(0.25);
            }
        }
        throw new FrameworkException("The country '" + countryName + "' could not be selected");
    }

    /**
     * Selects the region of the chosen country.
     *
     * <p>The application loads the list of the regions of the chosen country with an Ajax call, the
     * method waits for the options of the list and it selects the region again as long as the
     * selection does not stay.</p>
     *
     * @param zoneName name of the region
     */
    public void selectZone(String zoneName) {
        for (int attempt = 0; attempt < 60; attempt++) {
            try {
                // The application disables the field of the regions while it loads the regions of
                // the country, an option of a disabled field cannot be selected.
                if (WebUI.getOptionTotal(zoneSelect) > 1 && WebUI.isElementEnabled(zoneSelect, 2)) {
                    int index = getZoneIndex(zoneName);
                    if (index >= 0) {
                        WebUI.selectOptionByIndex(zoneSelect, index);
                        if (zoneName.equals(getSelectedZone())) {
                            return;
                        }
                    }
                }
            } catch (StaleElementReferenceException e) {
                // The application replaced the list of the regions while it was read, the list is
                // read again.
            }
            WebUI.sleep(0.25);
        }
        throw new FrameworkException("The region '" + zoneName + "' could not be selected");
    }

    /** Region that is selected in the field of the regions. */
    public String getSelectedZone() {
        Object selected = WebUI.getJsExecutor().executeScript(
                "return arguments[0].options[arguments[0].selectedIndex].text;",
                WebUI.getWebElement(zoneSelect));
        return selected == null ? "" : selected.toString().trim();
    }

    /** Enters the given post code into the field of the post code. */
    public void setPostcode(String postcode) {
        WebUI.clearAndFillText(postcodeInput, postcode);
    }

    /** Placeholder of the field of the post code. */
    public String getPostcodePlaceholder() {
        return WebUI.getAttributeElement(postcodeInput, "placeholder");
    }

    /** Clicks the 'Get Quotes' button, the application answers with the shipping methods. */
    public void clickGetQuotesButton() {
        WebUI.clickElement(getQuotesButton);
    }

    /** Message of the field of the country. */
    public String getCountryError() {
        return WebUI.getTextElement(countryError).trim();
    }

    /** Message of the field of the regions. */
    public String getZoneError() {
        return WebUI.getTextElement(zoneError).trim();
    }

    /** Message of the field of the post code. */
    public String getPostcodeError() {
        return WebUI.getTextElement(postcodeError).trim();
    }

    /** True when the modal with the shipping methods is displayed. */
    public boolean isShippingModalDisplayed() {
        return WebUI.verifyElementVisible(shippingModal, 15);
    }

    /** True when the modal with the shipping methods is not displayed. */
    public boolean isShippingModalNotDisplayed() {
        return !WebUI.checkElementExist(shippingModal, 3, 500);
    }

    /** Text of the modal with the shipping methods. */
    public String getShippingModalText() {
        return WebUI.getTextElement(shippingModalText).trim();
    }

    /** Labels of the shipping methods of the modal. */
    public List<String> getShippingMethodLabels() {
        return WebUI.getListElementsText(shippingMethodLabel);
    }

    /** True when the shipping method at the given position (1 based) is selected. */
    public boolean isShippingMethodSelected(int position) {
        return WebUI.isElementSelected(shippingMethodRadioByPosition(position), 5);
    }

    /** Selects the shipping method at the given position (1 based). */
    public void selectShippingMethod(int position) {
        WebUI.clickElement(shippingMethodRadioByPosition(position));
    }

    /** Clicks the 'Apply Shipping' button of the modal, it applies the chosen shipping method. */
    public void clickApplyShippingButton() {
        WebUI.clickElement(applyShippingButton);
    }

    /** Clicks the option that closes the modal with the shipping methods. */
    public void closeShippingModal() {
        WebUI.clickElement(closeShippingModalButton);
    }

    // --- Dynamic locators ---

    private By quantityInputByPosition(int position) {
        return By.cssSelector("#output-cart tbody tr:nth-of-type(" + position + ") input[name='quantity']");
    }

    private By productImageByPosition(int position) {
        return By.cssSelector("#output-cart tbody tr:nth-of-type(" + position + ") td:nth-child(1) img");
    }

    private By productModelByPosition(int position) {
        return By.cssSelector("#output-cart tbody tr:nth-of-type(" + position + ") td:nth-child(2) ul li small");
    }

    private By unitPriceByPosition(int position) {
        return By.cssSelector("#output-cart tbody tr:nth-of-type(" + position + ") td:nth-child(4)");
    }

    private By productTotalByPosition(int position) {
        return By.cssSelector("#output-cart tbody tr:nth-of-type(" + position + ") td:nth-child(5)");
    }

    private By updateButtonByPosition(int position) {
        return By.cssSelector("#output-cart tbody tr:nth-of-type(" + position + ") button[formaction*='checkout/cart.edit']");
    }

    private By removeButtonByPosition(int position) {
        return By.cssSelector("#output-cart tbody tr:nth-of-type(" + position + ") a[href*='checkout/cart.remove']");
    }

    private By shippingMethodRadioByPosition(int position) {
        return By.xpath("(//div[@id='modal-shipping']//input[@name='shipping_method'])[" + position + "]");
    }

    /**
     * Position of the option with the given text in the list of the regions.
     *
     * @param zoneName name of the region
     * @return position of the option, -1 when the list does not hold the region
     */
    private int getZoneIndex(String zoneName) {
        Object index = WebUI.getJsExecutor().executeScript(
                "var s=arguments[0]; for (var i=0;i<s.options.length;i++){if(s.options[i].text.trim()===arguments[1]){return i;}} return -1;",
                WebUI.getWebElement(zoneSelect), zoneName);
        return index == null ? -1 : ((Number) index).intValue();
    }
}
