package com.mahendra.projects.opencart;

import com.mahendra.constants.FrameworkConstants;
import com.mahendra.exceptions.FrameworkException;
import com.mahendra.helpers.PropertiesHelpers;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.pages.login.LoginPage;
import com.mahendra.utils.LogUtils;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

import java.util.List;

/**
 * Common page of the OpenCart storefront.
 * Holds the elements that are shared by every page: header, top navigation, currency
 * switcher, search box, cart / wish list shortcuts and the footer columns.
 */
public class CommonPageOpenCart {

    private final By logo = ObjectUtils.getByLocatorFromConfig("common.logo");
    private final By logoImage = ObjectUtils.getByLocatorFromConfig("common.logoImage");
    private final By searchInput = ObjectUtils.getByLocatorFromConfig("common.searchInput");
    private final By searchButton = ObjectUtils.getByLocatorFromConfig("common.searchButton");
    private final By cartButton = ObjectUtils.getByLocatorFromConfig("common.cartButton");
    private final By cartLink = ObjectUtils.getByLocatorFromConfig("common.cartLink");
    private final By cartTotalText = ObjectUtils.getByLocatorFromConfig("common.cartTotalText");
    private final By cartDropdown = ObjectUtils.getByLocatorFromConfig("common.cartDropdown");
    private final By cartViewCartLink = ObjectUtils.getByLocatorFromConfig("common.cartViewCartLink");
    private final By cartDropdownCheckoutLink = ObjectUtils.getByLocatorFromConfig("common.cartDropdownCheckoutLink");
    private final By cartDropdownProductName = ObjectUtils.getByLocatorFromConfig("common.cartDropdownProductName");
    private final By checkoutLink = ObjectUtils.getByLocatorFromConfig("common.checkoutLink");
    private final By wishListLink = ObjectUtils.getByLocatorFromConfig("common.wishlistLink");
    private final By contactPhoneLink = ObjectUtils.getByLocatorFromConfig("common.contactPhoneLink");
    private final By myAccountDropdown = ObjectUtils.getByLocatorFromConfig("common.myAccountDropdown");
    private final By myAccountDropdownItem = ObjectUtils.getByLocatorFromConfig("common.myAccountDropdownItem");
    private final By currencyToggle = ObjectUtils.getByLocatorFromConfig("common.currencyToggle");
    private final By currencyCurrent = ObjectUtils.getByLocatorFromConfig("common.currencyCurrent");
    private final By currencyOption = ObjectUtils.getByLocatorFromConfig("common.currencyOption");
    private final By rightColumnLogoutLink = ObjectUtils.getByLocatorFromConfig("common.rightColumnLogoutLink");
    private final By rightColumnMyAccountLink = ObjectUtils.getByLocatorFromConfig("common.rightColumnMyAccountLink");
    private final By rightColumnWishListLink = ObjectUtils.getByLocatorFromConfig("common.rightColumnWishListLink");
    private final By rightColumnOrderHistoryLink = ObjectUtils.getByLocatorFromConfig("common.rightColumnOrderHistoryLink");
    private final By breadcrumb = ObjectUtils.getByLocatorFromConfig("common.breadcrumb");
    private final By breadcrumbHomeLink = ObjectUtils.getByLocatorFromConfig("common.breadcrumbHomeLink");
    private final By breadcrumbHomeIcon = ObjectUtils.getByLocatorFromConfig("common.breadcrumbHomeIcon");
    private final By successAlert = ObjectUtils.getByLocatorFromConfig("common.pageAlertSuccess");
    private final By successAlertCartLink = ObjectUtils.getByLocatorFromConfig("common.successAlertCartLink");
    private final By successAlertWishListLink = ObjectUtils.getByLocatorFromConfig("common.successAlertWishListLink");
    private final By pageAlertDanger = ObjectUtils.getByLocatorFromConfig("common.pageAlertDanger");
    private final By pageAlertCloseButton = ObjectUtils.getByLocatorFromConfig("common.pageAlertCloseButton");
    private final By cartDropdownEmptyMessage = ObjectUtils.getByLocatorFromConfig("common.cartDropdownEmptyMessage");
    private final By footerInformationLink = ObjectUtils.getByLocatorFromConfig("common.footerInformationLink");
    private final By footerCustomerServiceLink = ObjectUtils.getByLocatorFromConfig("common.footerCustomerServiceLink");
    private final By footerExtrasLink = ObjectUtils.getByLocatorFromConfig("common.footerExtrasLink");
    private final By footerMyAccountLink = ObjectUtils.getByLocatorFromConfig("common.footerMyAccountLink");
    private final By footerWishListLink = ObjectUtils.getByLocatorFromConfig("common.footerWishListLink");
    private final By footerCopyright = ObjectUtils.getByLocatorFromConfig("common.footerCopyright");
    private final By footerPoweredBy = ObjectUtils.getByLocatorFromConfig("common.footerPoweredBy");
    private final By siteMapSearchLink = ObjectUtils.getByLocatorFromConfig("common.siteMapSearchLink");
    private final By siteMapMyAccountLink = ObjectUtils.getByLocatorFromConfig("common.siteMapMyAccountLink");
    private final By siteMapCartLink = ObjectUtils.getByLocatorFromConfig("common.siteMapCartLink");
    private final By siteMapOrderHistoryLink = ObjectUtils.getByLocatorFromConfig("common.siteMapOrderHistoryLink");

    public static final String BASE_URL = FrameworkConstants.URL_OPENCART;

    /** Test account credentials - email from data.properties, password from secrets.properties. */
    private static final String TEST_EMAIL = requiredValue("OPENCART_TEST_EMAIL");
    private static final String TEST_PASSWORD = requiredValue("OPENCART_TEST_PASSWORD");

    /** Password used for the accounts created by the test scenarios. */
    private static final String NEW_ACCOUNT_PASSWORD = requiredValue("NEW_ACCOUNT_PASSWORD");

    /** E-Mail address that the Login page has to reject. */
    private static final String INVALID_EMAIL = requiredValue("OPENCART_INVALID_EMAIL");

    /** Password that the Login page has to reject. */
    private static final String INVALID_PASSWORD = requiredValue("OPENCART_INVALID_PASSWORD");

    /** Password used while the password of the test account is changed temporarily. */
    private static final String TEMP_PASSWORD = requiredValue("OPENCART_TEMP_PASSWORD");

    public void openApplication() {
        WebUI.openWebsite(BASE_URL);
    }

    public void navigateTo(String route) {
        WebUI.navigateToUrl(BASE_URL + "index.php?route=" + route);
    }

    public boolean isLogoDisplayed() {
        return WebUI.verifyElementVisible(logo);
    }

    public String getLogoAltText() {
        return WebUI.getAttributeElement(logoImage, "alt");
    }

    public void clickLogo() {
        WebUI.clickElement(logo);
    }

    public void setSearchText(String keyword) {
        WebUI.setText(searchInput, keyword);
    }

    public void clickSearchButton() {
        // The drop menu of 'My Account' overlaps the button of the search icon as soon as the
        // customer is logged in, the click is done with JavaScript to reach the button in every
        // state of the header.
        WebUI.clickElementWithJs(searchButton);
    }

    public void searchFor(String keyword) {
        setSearchText(keyword);
        clickSearchButton();
    }

    public String getSearchText() {
        return WebUI.getAttributeElement(searchInput, "value");
    }

    /** Enters the given text into the search text box field of the header and confirms it. */
    public void setSearchTextAndConfirm(String keyword) {
        WebUI.setText(searchInput, keyword, Keys.ENTER);
    }

    /** Clicks the 'Search' link of the Site Map page. */
    public void clickSiteMapSearchLink() {
        WebUI.clickElement(siteMapSearchLink);
    }

    /** True when the search text box field of the header is displayed. */
    public boolean isSearchBoxDisplayed() {
        return WebUI.verifyElementVisible(searchInput);
    }

    /** True when the button with the search icon of the header is displayed. */
    public boolean isSearchButtonDisplayed() {
        return WebUI.verifyElementVisible(searchButton);
    }

    /** Placeholder of the search text box field of the header. */
    public String getSearchPlaceholder() {
        return WebUI.getAttributeElement(searchInput, "placeholder");
    }

    /** Text of the breadcrumb of the page. */
    public String getBreadcrumbText() {
        return WebUI.getTextElement(breadcrumb);
    }

    public void clickCartButton() {
        WebUI.clickElement(cartButton);
    }

    /** True when the drop down of the black 'Cart' button of the header is displayed. */
    public boolean isCartDropdownDisplayed() {
        return WebUI.verifyElementVisible(cartDropdown, 5);
    }

    /** True when the drop down of the black 'Cart' button of the header holds the 'View Cart' option. */
    public boolean isViewCartLinkDisplayed() {
        return WebUI.verifyElementVisible(cartViewCartLink, 5);
    }

    /**
     * Clicks the 'View Cart' option of the drop down of the black 'Cart' button of the header, it
     * leads to the 'Shopping Cart' page.
     */
    public void clickViewCartLink() {
        // The drop down of the header is closed as soon as the page is scrolled, the click is done
        // with JavaScript to reach the option in every state of the header.
        WebUI.clickElementWithJs(cartViewCartLink);
    }

    /** Names of the products that are displayed in the drop down of the 'Cart' button. */
    public List<String> getCartDropdownProductNames() {
        return WebUI.getListElementsText(cartDropdownProductName);
    }

    /** True when the drop down of the black 'Cart' button of the header holds the 'Checkout' option. */
    public boolean isCartDropdownCheckoutLinkDisplayed() {
        return WebUI.verifyElementVisible(cartDropdownCheckoutLink, 5);
    }

    /**
     * Clicks the 'Checkout' option of the drop down of the black 'Cart' button of the header, it
     * leads to the 'Checkout' page.
     */
    public void clickCartDropdownCheckoutLink() {
        // The drop down of the header is closed as soon as the page is scrolled, the click is done
        // with JavaScript to reach the option in every state of the header.
        WebUI.clickElementWithJs(cartDropdownCheckoutLink);
    }

    /** True when the drop down of the black 'Cart' button of the header shows the message of an empty cart. */
    public boolean isCartDropdownEmptyMessageDisplayed() {
        return WebUI.verifyElementVisible(cartDropdownEmptyMessage, 5);
    }

    /** Message of an empty cart in the drop down of the black 'Cart' button of the header. */
    public String getCartDropdownEmptyMessage() {
        return WebUI.getTextElement(cartDropdownEmptyMessage).trim();
    }

    /** True when the page shows a warning message. */
    public boolean isPageAlertDangerDisplayed() {
        return WebUI.verifyElementVisible(pageAlertDanger, 10);
    }

    /** Text of the warning message of the page. */
    public String getPageAlertDangerText() {
        return WebUI.getTextElement(pageAlertDanger).trim();
    }

    /** Clicks the option that closes the warning message of the page. */
    public void clickPageAlertCloseButton() {
        WebUI.clickElement(pageAlertCloseButton);
    }

    /** True when the warning message of the page is not displayed anymore. */
    public boolean isPageAlertDangerClosed() {
        return !WebUI.checkElementExist(pageAlertDanger, 3, 500);
    }

    public void clickCartLink() {
        WebUI.clickElement(cartLink);
    }

    public String getCartTotalText() {
        return WebUI.getTextElement(cartTotalText);
    }

    public void clickCheckoutLink() {
        WebUI.clickElement(checkoutLink);
    }

    public void clickWishListLink() {
        WebUI.clickElement(wishListLink);
    }

    public String getContactPhoneText() {
        return WebUI.getTextElement(contactPhoneLink);
    }

    public void clickContactPhoneLink() {
        WebUI.clickElement(contactPhoneLink);
    }

    public void openMyAccountDropdown() {
        WebUI.clickElement(myAccountDropdown);
    }

    public void clickMyAccountDropdownItem(String itemText) {
        By item = By.xpath("//nav[@id='top']//ul[contains(@class,'dropdown-menu')]//a[contains(@class,'dropdown-item')]"
                + "[normalize-space(text())='" + itemText + "']");
        // The drop menu is only opened when the entry is not visible yet, a click on the toggle
        // of an open menu would close it again.
        if (!WebUI.isElementVisible(item, 1)) {
            openMyAccountDropdown();
        }
        WebUI.clickElement(item);
    }

    public boolean isMyAccountDropdownItemPresent(String itemText) {
        openMyAccountDropdown();
        return WebUI.verifyElementTextContains(myAccountDropdownItem, itemText);
    }

    public String getCurrentCurrencySymbol() {
        return WebUI.getTextElement(currencyCurrent);
    }

    public void selectCurrency(String currencyCode) {
        WebUI.clickElement(currencyToggle);
        WebUI.clickElement(By.xpath("//form[@id='form-currency']//span[@data-code='" + currencyCode + "']"));
    }

    /**
     * Opens the drop down of the currency switcher of the header.
     *
     * <p>The drop down is only opened when it is closed, a second click on the toggle would close
     * it again.</p>
     */
    public void openCurrencyDropdown() {
        if (!WebUI.isElementVisible(currencyOption, 1)) {
            WebUI.clickElement(currencyToggle);
        }
    }

    /** Names of the currencies that the drop down of the currency switcher of the header offers. */
    public List<String> getCurrencyOptions() {
        openCurrencyDropdown();
        return WebUI.getListElementsText(currencyOption);
    }

    /** True when the drop down of the currency switcher offers the currency with the given name. */
    public boolean isCurrencyOptionPresent(String currencyName) {
        return getCurrencyOptions().stream()
                .anyMatch(option -> option.trim().endsWith(currencyName.trim()));
    }

    /**
     * Selects the currency with the given name in the currency switcher of the header.
     *
     * <p>The options of the switcher show the symbol and the name of the currency (for example
     * '€ Euro'), the option is therefore located with the name of the currency at the end of its
     * text. The application saves the currency in the session and reloads the page afterwards.</p>
     *
     * @param currencyName name of the currency, for example 'Euro'
     */
    public void selectCurrencyByName(String currencyName) {
        openCurrencyDropdown();
        WebUI.clickElement(currencyOptionByName(currencyName));
    }

    /**
     * Waits until the currency switcher of the header shows the given symbol.
     *
     * <p>The application reloads the page when a currency is selected, the symbol of the header
     * cannot be read while the page is loading.</p>
     *
     * @param symbol symbol of the currency, for example '€'
     * @param timeoutSeconds number of seconds to wait
     * @return true when the header shows the given symbol
     */
    public boolean waitForCurrencySymbol(String symbol, int timeoutSeconds) {
        for (int attempt = 0; attempt < timeoutSeconds * 2; attempt++) {
            if (symbol.equals(getCurrentCurrencySymbolSafely())) {
                return true;
            }
            WebUI.sleep(0.5);
        }
        return symbol.equals(getCurrentCurrencySymbolSafely());
    }

    /** Symbol of the currency of the header, an empty text while the page is loading. */
    private String getCurrentCurrencySymbolSafely() {
        try {
            return WebUI.getWebElement(currencyCurrent).getText().trim();
        } catch (Exception e) {
            // The application reloads the page when a currency is selected, the symbol of the
            // header cannot be read while the page is loading.
            return "";
        }
    }

    /** Option of the drop down of the currency switcher that holds the given currency. */
    private By currencyOptionByName(String currencyName) {
        return By.xpath(ObjectUtils.getXpathDynamic(
                "//form[@id='form-currency']//span[@data-code][contains(normalize-space(text()),'%s')]",
                currencyName));
    }

    public void clickFooterInformationLink(String linkText) {
        WebUI.clickLinkText(linkText);
    }

    public void clickFooterCustomerServiceLink(String linkText) {
        WebUI.clickLinkText(linkText);
    }

    public void clickFooterExtrasLink(String linkText) {
        WebUI.clickLinkText(linkText);
    }

    public void clickFooterMyAccountLink(String linkText) {
        WebUI.clickLinkText(linkText);
    }

    public boolean isFooterInformationLinkPresent(String linkText) {
        return footerLinkPresent(footerInformationLink, linkText);
    }

    public boolean isFooterCustomerServiceLinkPresent(String linkText) {
        return footerLinkPresent(footerCustomerServiceLink, linkText);
    }

    public boolean isFooterExtrasLinkPresent(String linkText) {
        return footerLinkPresent(footerExtrasLink, linkText);
    }

    public boolean isFooterMyAccountLinkPresent(String linkText) {
        return footerLinkPresent(footerMyAccountLink, linkText);
    }

    /** True when the given footer column holds a link with the given text. */
    private boolean footerLinkPresent(By footerLinks, String linkText) {
        return WebUI.getListElementsText(footerLinks).stream()
                .anyMatch(text -> text.trim().equalsIgnoreCase(linkText.trim()));
    }

    public String getFooterCopyright() {
        return WebUI.getTextElement(footerCopyright);
    }

    public String getFooterPoweredByText() {
        return WebUI.getTextElement(footerPoweredBy);
    }

    /** Logs in with the standard test account. */
    public void loginAsTestAccount() {
        login(TEST_EMAIL, TEST_PASSWORD);
    }

    /** Email of the standard test account (from data.properties). */
    public static String getTestAccountEmail() {
        return TEST_EMAIL;
    }

    /** Password of the standard test account (from secrets.properties). */
    public static String getTestAccountPassword() {
        return TEST_PASSWORD;
    }

    /** Password used for the accounts created by the test scenarios (from secrets.properties). */
    public static String getNewAccountPassword() {
        return NEW_ACCOUNT_PASSWORD;
    }

    /** E-Mail address that the Login page has to reject (from data.properties). */
    public static String getInvalidAccountEmail() {
        return INVALID_EMAIL;
    }

    /** Password that the Login page has to reject (from secrets.properties). */
    public static String getInvalidAccountPassword() {
        return INVALID_PASSWORD;
    }

    /** Password used while the password of the test account is changed temporarily (from secrets.properties). */
    public static String getTempPassword() {
        return TEMP_PASSWORD;
    }

    /** True when the 'My Account' drop menu offers the 'Logout' option. */
    public boolean isLoggedIn() {
        return getMyAccountDropdownItems().stream().anyMatch(item -> item.trim().equalsIgnoreCase("Logout"));
    }

    /** True when the 'My Account' drop menu offers the 'Login' option. */
    public boolean isLoginOptionPresent() {
        return getMyAccountDropdownItems().stream().anyMatch(item -> item.trim().equalsIgnoreCase("Login"));
    }

    /** True when the 'My Account' drop menu offers the 'Logout' option. */
    public boolean isLogoutOptionPresent() {
        return getMyAccountDropdownItems().stream().anyMatch(item -> item.trim().equalsIgnoreCase("Logout"));
    }

    /** True when the Right Column of the page offers the 'Logout' option. */
    public boolean isRightColumnLogoutPresent() {
        return WebUI.checkElementExist(rightColumnLogoutLink, 2, 500);
    }

    /** True when the page shows a breadcrumb. */
    public boolean isBreadcrumbDisplayed() {
        return WebUI.verifyElementVisible(breadcrumb);
    }

    /** True when the breadcrumb offers the 'Home' entry. */
    public boolean isBreadcrumbHomeLinkDisplayed() {
        return WebUI.verifyElementVisible(breadcrumbHomeLink);
    }

    /** True when the 'Home' entry of the breadcrumb shows the home icon. */
    public boolean isBreadcrumbHomeIconDisplayed() {
        return WebUI.verifyElementVisible(breadcrumbHomeIcon);
    }

    /** Clicks the 'Home' entry of the breadcrumb, it leads to the Home page. */
    public void clickBreadcrumbHomeLink() {
        // The entry holds the home icon only, the click is done by JavaScript so that the sticky
        // header of the page does not intercept it.
        WebUI.clickElementWithJs(breadcrumbHomeLink);
    }

    /** True when the success message of the 'Add to Cart' action is displayed. */
    public boolean isAddToCartSuccessAlertDisplayed() {
        return WebUI.verifyElementVisible(successAlert);
    }

    /** Clicks the 'shopping cart' link of the success message of the 'Add to Cart' action. */
    public void clickAddToCartSuccessCartLink() {
        WebUI.clickElement(successAlertCartLink);
    }

    /** Text of the success message of the page (the 'Add to Cart' / 'Add to Wish List' action). */
    public String getSuccessAlertText() {
        return WebUI.getTextElement(successAlert);
    }

    /**
     * Waits for the success message of the page and returns its text.
     *
     * <p>The application removes the success message of the page when the next Ajax call of the
     * page is done. The message is read again when that happens, otherwise the text of a message
     * that is removed in the meantime cannot be read.</p>
     *
     * @param timeoutSeconds number of seconds to wait for the message
     * @return text of the success message
     */
    public String getSuccessAlertTextWhenStable(int timeoutSeconds) {
        long deadline = System.currentTimeMillis() + timeoutSeconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            if (WebUI.checkElementExist(successAlert, 1, 500)) {
                try {
                    String text = getSuccessAlertText();
                    if (!text.isBlank()) {
                        return text;
                    }
                } catch (Exception e) {
                    // The success message was removed by the next Ajax call of the page, it is read
                    // again in the next run of the loop.
                    LogUtils.warn("The success message of the page was removed before it could be read");
                }
            }
        }
        throw new FrameworkException("The success message of the application is not displayed: " + successAlert);
    }

    /** True when the success message of the page is displayed. */
    public boolean isSuccessAlertDisplayed() {
        return WebUI.verifyElementVisible(successAlert);
    }

    /** True when the success message of the page holds the 'wish list' link. */
    public boolean isSuccessAlertWishListLinkPresent() {
        return WebUI.checkElementExist(successAlertWishListLink, 2, 500);
    }

    /** Clicks the 'wish list' link of the success message, it leads to the 'My Wishlist' page. */
    public void clickSuccessAlertWishListLink() {
        // The application removes the success message a few seconds after it was displayed, the
        // click is done with JavaScript to reach the link in every state of the page.
        WebUI.clickElementWithJs(successAlertWishListLink);
    }

    /** True when the Right Column of the page offers the 'Wish List' option. */
    public boolean isRightColumnWishListLinkPresent() {
        return WebUI.checkElementExist(rightColumnWishListLink, 2, 500);
    }

    /** Clicks the 'Wish List' option of the Right Column. */
    public void clickRightColumnWishListLink() {
        WebUI.clickElement(rightColumnWishListLink);
    }

    /** Clicks the 'Wish List' link of the 'My Account' column of the footer. */
    public void clickFooterWishListLink() {
        WebUI.clickElement(footerWishListLink);
    }

    /** True when the 'My Account' column of the footer holds the 'Wish List' link. */
    public boolean isFooterWishListLinkPresent() {
        return WebUI.checkElementExist(footerWishListLink, 2, 500);
    }

    /** Text of the 'Logout' option of the Right Column. */
    public String getRightColumnLogoutText() {
        return WebUI.getTextElement(rightColumnLogoutLink);
    }

    /** Clicks the 'Logout' option of the Right Column. */
    public void clickRightColumnLogout() {
        WebUI.clickElement(rightColumnLogoutLink);
    }

    /** True when the Right Column of the page offers the 'My Account' option. */
    public boolean isRightColumnMyAccountLinkPresent() {
        return WebUI.checkElementExist(rightColumnMyAccountLink, 2, 500);
    }

    /** Clicks the 'My Account' option of the Right Column. */
    public void clickRightColumnMyAccountLink() {
        WebUI.clickElement(rightColumnMyAccountLink);
    }

    /** Clicks the 'My Account' link of the Site Map page. */
    public void clickSiteMapMyAccountLink() {
        WebUI.clickElement(siteMapMyAccountLink);
    }

    /** Clicks the 'Shopping Cart' link of the Site Map page, it leads to the 'Shopping Cart' page. */
    public void clickSiteMapCartLink() {
        WebUI.clickElement(siteMapCartLink);
    }

    /** True when the Right Column of the page offers the 'Order History' option. */
    public boolean isRightColumnOrderHistoryLinkPresent() {
        return WebUI.checkElementExist(rightColumnOrderHistoryLink, 2, 500);
    }

    /** Clicks the 'Order History' option of the Right Column. */
    public void clickRightColumnOrderHistoryLink() {
        WebUI.clickElement(rightColumnOrderHistoryLink);
    }

    /** True when the Site Map page offers the 'Order History' link. */
    public boolean isSiteMapOrderHistoryLinkPresent() {
        return WebUI.checkElementExist(siteMapOrderHistoryLink, 2, 500);
    }

    /** Clicks the 'Order History' link of the Site Map page. */
    public void clickSiteMapOrderHistoryLink() {
        WebUI.clickElement(siteMapOrderHistoryLink);
    }

    /** Texts of the entries of the 'My Account' drop menu. */
    public List<String> getMyAccountDropdownItems() {
        if (!WebUI.isElementVisible(myAccountDropdownItem, 1)) {
            openMyAccountDropdown();
        }
        return WebUI.getListElementsText(myAccountDropdownItem);
    }

    /** Logs in with the given credentials. */
    public void login(String email, String password) {
        navigateTo("account/login");
        LoginPage loginPage = new LoginPage();
        loginPage.setEmail(email);
        loginPage.setPassword(password);
        loginPage.clickLoginButton();
        // The application logs the customer in with an Ajax call and redirects to the 'My Account'
        // page afterwards, the redirect carries the customer token that the pages of the customer
        // need. The login is only finished when that redirect is done.
        WebUI.waitForUrlContains("customer_token=", 20);
    }

    /** Logs out the current customer. */
    public void logout() {
        navigateTo("account/logout");
    }

    public void reloadAllProperties() {
        PropertiesHelpers.loadAllFiles();
    }

    /**
     * Reads a mandatory value from the configuration files.
     * @param key property key
     * @return the trimmed value
     */
    private static String requiredValue(String key) {
        String value = PropertiesHelpers.getValue(key);
        if (value == null || value.isBlank()) {
            throw new FrameworkException("Missing test data property '" + key
                    + "' in src/test/resources/config/data.properties or secrets.properties");
        }
        return value.trim();
    }
}
