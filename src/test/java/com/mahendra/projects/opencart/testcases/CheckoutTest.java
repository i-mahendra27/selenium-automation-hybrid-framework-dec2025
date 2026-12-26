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
import com.mahendra.projects.opencart.pages.search.SearchResultPage;
import com.mahendra.utils.DataFakerUtils;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

/*
 * TS_012 - Checkout (TC_CO_001 ... TC_CO_018).
 *
 * The scenarios TC_CO_019 (the UI checklist of the 'Checkout' functionality) and TC_CO_020 (the
 * 'Checkout' functionality in all the supported environments) are not automated, they are marked as
 * 'Manual' in the column 'Test Type' of the sheet 'Checkout'.
 *
 * The page of the installed build holds every step of the checkout at the same time: the personal
 * details of a guest, the billing address (the payment address of the application), the delivery
 * address (the shipping address of the application), the shipping method, the payment method and
 * the confirmation of the order. The scenarios are executed against that page.
 *
 * Two settings of the store are switched on while the scenarios of this class run, they are
 * restored when the class is finished:
 * (1) 'config_checkout_payment_address' - the page shows the section of the billing address and the
 *     section of the delivery address, the section of the delivery address of a guest is shown
 *     when the customer unticks the option 'My delivery and billing addresses are the same'.
 * (2) 'config_checkout_id' - the section of the payment method shows the checkbox of the
 *     agreement to the terms and conditions.
 */
public class CheckoutTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final CartPage cartPage = new CartPage();
    private final CheckoutPage checkoutPage = new CheckoutPage();
    private final OrderSuccessPage orderSuccessPage = new OrderSuccessPage();
    private final SearchResultPage searchResultPage = new SearchResultPage();
    private final AccountPage accountPage = new AccountPage();
    private final LoginPage loginPage = new LoginPage();

    /** Existing product of the test data of the sheet 'Checkout'. */
    private static final String PRODUCT_NAME = "iMac";

    /** Country of the addresses of the orders of the scenarios. */
    private static final String ADDRESS_COUNTRY = "United Kingdom";

    /** Name of the shipping method of the store. */
    private static final String EXPECTED_SHIPPING_METHOD = "Flat Shipping Rate";

    /** Name of the payment method of the store. */
    private static final String EXPECTED_PAYMENT_METHOD = "Cash On Delivery";

    /** Heading of the order success page. */
    private static final String EXPECTED_SUCCESS_HEADING = "Your order has been placed!";

    /** Message of the application after the comment of the order was saved. */
    private static final String COMMENT_SUCCESS_MESSAGE = "Success: Comment added!";

    /** Text of the comment of the order of the scenarios TC_CO_014 and TC_CO_015. */
    private static final String ORDER_COMMENT = "Please deliver the order in the morning.";

    /** First name of the address that the scenarios add to the address book of the test account. */
    private static final String ADDRESS_FIRST_NAME = "Mahendra";

    /** Last name of the address that the scenarios add to the address book of the test account. */
    private static final String ADDRESS_LAST_NAME = "Test";

    /** Company of the address that the scenarios add to the address book of the test account. */
    private static final String ADDRESS_COMPANY = "Test Company";

    /** Address 1 of the address that the scenarios add to the address book of the test account. */
    private static final String ADDRESS_LINE_1 = "1 Test Street";

    /** City of the address that the scenarios add to the address book of the test account. */
    private static final String ADDRESS_CITY = "London";

    /** Post code of the address that the scenarios add to the address book of the test account. */
    private static final String ADDRESS_POSTCODE = "NW1 1AA";

    /** Identifier of the country of the address of the test account. */
    private static final int COUNTRY_ID = 222;

    /** Identifier of the region of the address of the test account. */
    private static final int ZONE_ID = 3573;

    /** Customer table name including the configured prefix (from DB_TABLE_PREFIX). */
    private static final String CUSTOMER_TABLE = DatabaseHelpers.getTableName("customer");

    /** Address table name including the configured prefix (from DB_TABLE_PREFIX). */
    private static final String ADDRESS_TABLE = DatabaseHelpers.getTableName("address");

    /** Order table name including the configured prefix (from DB_TABLE_PREFIX). */
    private static final String ORDER_TABLE = DatabaseHelpers.getTableName("order");

    /** Setting table name including the configured prefix (from DB_TABLE_PREFIX). */
    private static final String SETTING_TABLE = DatabaseHelpers.getTableName("setting");

    /** Setting that shows the section of the billing address of the checkout page. */
    private static final String PAYMENT_ADDRESS_SETTING = "config_checkout_payment_address";

    /** Setting that holds the information page of the terms and conditions of the checkout. */
    private static final String CHECKOUT_ID_SETTING = "config_checkout_id";

    /** Identifier of the information page of the terms and conditions of the store. */
    private static final String TERMS_INFORMATION_ID = "2";

    /** Value of the setting that shows the section of the billing address of the checkout page. */
    private static final String PAYMENT_ADDRESS_ENABLED = "1";

    /** Password of the account that the scenario TC_CO_017 registers (from data.properties). */
    private static final String NEW_ACCOUNT_PASSWORD = CommonPageOpenCart.getNewAccountPassword();

    /** Value of the setting before the scenarios of this class run. */
    private String originalPaymentAddressSetting;

    /** Value of the setting before the scenarios of this class run. */
    private String originalCheckoutIdSetting;

    /** E-mail address of the account that the scenario TC_CO_017 registers. */
    private String emailOfTheRegisteredAccount;

    // configuration of the class

    @BeforeClass(alwaysRun = true)
    public void enableTheFeaturesOfTheCheckoutPage() {
        originalPaymentAddressSetting = readSetting(PAYMENT_ADDRESS_SETTING);
        originalCheckoutIdSetting = readSetting(CHECKOUT_ID_SETTING);
        writeSetting(PAYMENT_ADDRESS_SETTING, PAYMENT_ADDRESS_ENABLED);
        writeSetting(CHECKOUT_ID_SETTING, TERMS_INFORMATION_ID);
    }

    @AfterClass(alwaysRun = true)
    public void restoreTheFeaturesOfTheCheckoutPage() {
        restoreSetting(PAYMENT_ADDRESS_SETTING, originalPaymentAddressSetting);
        restoreSetting(CHECKOUT_ID_SETTING, originalCheckoutIdSetting);
    }

    // data helpers

    /** Reads the value of a setting of the store. */
    private String readSetting(String key) {
        return DatabaseHelpers.getSingleValue(
                "SELECT `value` FROM " + SETTING_TABLE + " WHERE store_id = 0 AND `key` = ?", key);
    }

    /** Writes the value of a setting of the store. */
    private void writeSetting(String key, String value) {
        int updated = DatabaseHelpers.executeUpdate(
                "UPDATE " + SETTING_TABLE + " SET `value` = ? WHERE store_id = 0 AND `key` = ?",
                value, key);
        if (updated == 0) {
            DatabaseHelpers.executeUpdate(
                    "INSERT INTO " + SETTING_TABLE + " (store_id, `code`, `key`, `value`) VALUES (0, '', ?, ?)",
                    key, value);
        }
    }

    /** Restores the value of a setting of the store, the setting is removed when it did not exist. */
    private void restoreSetting(String key, String value) {
        if (value == null) {
            DatabaseHelpers.executeUpdate(
                    "DELETE FROM " + SETTING_TABLE + " WHERE store_id = 0 AND `key` = ?", key);
            return;
        }
        writeSetting(key, value);
    }

    /** Identifier of the customer of the test account. */
    private int getTestAccountId() {
        String customerId = DatabaseHelpers.getSingleValue(
                "SELECT customer_id FROM " + CUSTOMER_TABLE + " WHERE email = ?",
                CommonPageOpenCart.getTestAccountEmail());
        return customerId == null ? 0 : Integer.parseInt(customerId);
    }

    /**
     * Adds an address to the address book of the test account.
     *
     * <p>The scenarios that use an existing address need an address in the address book of the
     * customer, the address is removed again when the scenario is finished.</p>
     *
     * @return identifier of the new address
     */
    private int addAddressToTheAddressBookOfTheTestAccount() {
        int customerId = getTestAccountId();
        DatabaseHelpers.executeUpdate(
                "INSERT INTO " + ADDRESS_TABLE + " (customer_id, firstname, lastname, company, address_1,"
                        + " address_2, city, postcode, country_id, zone_id, `default`)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                customerId, ADDRESS_FIRST_NAME, ADDRESS_LAST_NAME, ADDRESS_COMPANY, ADDRESS_LINE_1,
                "Suite 5", ADDRESS_CITY, ADDRESS_POSTCODE, COUNTRY_ID, ZONE_ID, 0);
        String addressId = DatabaseHelpers.getSingleValue(
                "SELECT MAX(address_id) FROM " + ADDRESS_TABLE + " WHERE customer_id = ?", customerId);
        return addressId == null ? 0 : Integer.parseInt(addressId);
    }

    /** Removes the addresses that the scenarios added to the address book of the test account. */
    private void deleteAddressesOfTheTestAccount() {
        DatabaseHelpers.executeUpdate(
                "DELETE FROM " + ADDRESS_TABLE + " WHERE customer_id = ?", getTestAccountId());
    }

    /** Removes the customer that the scenario TC_CO_017 registered. */
    private void deleteCustomer(String email) {
        DatabaseHelpers.executeUpdate(
                "DELETE FROM " + ADDRESS_TABLE + " WHERE customer_id IN"
                        + " (SELECT customer_id FROM " + CUSTOMER_TABLE + " WHERE email = ?)", email);
        DatabaseHelpers.executeUpdate("DELETE FROM " + CUSTOMER_TABLE + " WHERE email = ?", email);
    }

    // helpers

    /** Opens the storefront of the store. */
    private void openApplication() {
        commonPage.openApplication();
    }

    /** Logs the test account in, the application shows the 'My Account' page afterwards. */
    private void loginAsTestAccount() {
        commonPage.loginAsTestAccount();
        WebUI.verifyTrue(accountPage.isDisplayed(),
                "The customer is not logged in, current URL: " + WebUI.getCurrentUrl());
    }

    /**
     * Searches the product of the test data and adds it to the shopping cart.
     *
     * <p>The scenario searches the product in the search text box field of the header and it adds
     * the product of the search results to the shopping cart.</p>
     */
    private void addTheProductToTheShoppingCart() {
        commonPage.searchFor(PRODUCT_NAME);
        List<String> resultNames = searchResultPage.getResultNames();
        int position = 1;
        for (int index = 0; index < resultNames.size(); index++) {
            if (resultNames.get(index).trim().equals(PRODUCT_NAME)) {
                position = index + 1;
                break;
            }
        }
        searchResultPage.clickAddToCartButton(position);
        WebUI.verifyTrue(commonPage.isAddToCartSuccessAlertDisplayed(),
                "The success message of the 'Add to Cart' action is not displayed");
    }

    /** Opens the 'Shopping Cart' page through the link of the success message of the cart. */
    private void openTheShoppingCartPage() {
        commonPage.clickAddToCartSuccessCartLink();
        WebUI.verifyTrue(cartPage.isDisplayed(), "The 'Shopping Cart' page is not displayed");
    }

    /** Opens the 'Checkout' page through the 'Checkout' button of the 'Shopping Cart' page. */
    private void openTheCheckoutPage() {
        cartPage.clickCheckoutButton();
        verifyTheCheckoutPageIsDisplayed();
    }

    /** Validates that the customer is on the 'Checkout' page. */
    private void verifyTheCheckoutPageIsDisplayed() {
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=checkout/checkout"),
                "The customer was not taken to the 'Checkout' page, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(checkoutPage.isDisplayed(), "The 'Checkout' page is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(checkoutPage.getHeading().trim(), "Checkout"),
                "Unexpected heading of the 'Checkout' page");
    }

    /** Fills the mandatory fields of the billing address of the checkout page. */
    private void fillTheMandatoryFieldsOfTheBillingAddress() {
        checkoutPage.setPaymentFirstName(DataFakerUtils.getFaker().name().firstName());
        checkoutPage.setPaymentLastName(DataFakerUtils.getFaker().name().lastName());
        checkoutPage.setPaymentAddress1(DataFakerUtils.getFaker().address().streetAddress());
        checkoutPage.setPaymentCity(DataFakerUtils.getFaker().address().city());
        checkoutPage.setPaymentPostcode(DataFakerUtils.getFaker().address().zipCode());
        checkoutPage.selectPaymentCountry(ADDRESS_COUNTRY);
        checkoutPage.selectPaymentZone();
    }

    /** Fills every field of the billing address of the checkout page. */
    private void fillEveryFieldOfTheBillingAddress() {
        fillTheMandatoryFieldsOfTheBillingAddress();
        checkoutPage.setPaymentCompany(DataFakerUtils.getFaker().company().name());
        checkoutPage.setPaymentAddress2(DataFakerUtils.getFaker().address().secondaryAddress());
    }

    /**
     * Fills the mandatory fields of the billing address of a guest.
     *
     * <p>The billing address of a guest has no fields of the first name and of the last name, the
     * application uses the personal details of the guest for them.</p>
     */
    private void fillTheMandatoryFieldsOfTheBillingAddressOfTheGuest() {
        checkoutPage.setPaymentAddress1(DataFakerUtils.getFaker().address().streetAddress());
        checkoutPage.setPaymentCity(DataFakerUtils.getFaker().address().city());
        checkoutPage.setPaymentPostcode(DataFakerUtils.getFaker().address().zipCode());
        checkoutPage.selectPaymentCountry(ADDRESS_COUNTRY);
        checkoutPage.selectPaymentZone();
    }

    /** Fills every field of the billing address of a guest. */
    private void fillEveryFieldOfTheBillingAddressOfTheGuest() {
        fillTheMandatoryFieldsOfTheBillingAddressOfTheGuest();
        checkoutPage.setPaymentCompany(DataFakerUtils.getFaker().company().name());
        checkoutPage.setPaymentAddress2(DataFakerUtils.getFaker().address().secondaryAddress());
    }

    /** Fills the mandatory fields of the delivery address of the checkout page. */
    private void fillTheMandatoryFieldsOfTheDeliveryAddress() {
        checkoutPage.setShippingFirstName(DataFakerUtils.getFaker().name().firstName());
        checkoutPage.setShippingLastName(DataFakerUtils.getFaker().name().lastName());
        checkoutPage.setAddress1(DataFakerUtils.getFaker().address().streetAddress());
        checkoutPage.setCity(DataFakerUtils.getFaker().address().city());
        checkoutPage.setPostcode(DataFakerUtils.getFaker().address().zipCode());
        checkoutPage.selectCountry(ADDRESS_COUNTRY);
        checkoutPage.selectFirstZone();
    }

    /** Fills every field of the delivery address of the checkout page. */
    private void fillEveryFieldOfTheDeliveryAddress() {
        fillTheMandatoryFieldsOfTheDeliveryAddress();
        checkoutPage.setShippingCompany(DataFakerUtils.getFaker().company().name());
        checkoutPage.setShippingAddress2(DataFakerUtils.getFaker().address().secondaryAddress());
    }

    /**
     * Fills the personal details of a guest or of a new account.
     *
     * @return the e-mail address that was filled in
     */
    private String fillThePersonalDetails() {
        String email = DataFakerUtils.getFaker().internet().emailAddress();
        checkoutPage.setFirstName(DataFakerUtils.getFaker().name().firstName());
        checkoutPage.setLastName(DataFakerUtils.getFaker().name().lastName());
        checkoutPage.setEmail(email);
        return email;
    }

    /**
     * Chooses the shipping method of the order.
     *
     * <p>The application shows the shipping methods in a modal, the first method of the modal is
     * selected by default.</p>
     */
    private void chooseTheShippingMethod() {
        checkoutPage.clickShippingChooseButton();
        WebUI.verifyTrue(checkoutPage.isShippingMethodModalDisplayed(),
                "The modal with the shipping methods is not displayed");
        WebUI.verifyTrue(checkoutPage.isShippingMethodSelected(1),
                "The first shipping method of the modal is not selected by default");
        List<String> labels = checkoutPage.getShippingMethodLabels();
        WebUI.verifyTrue(labels.stream().anyMatch(label -> label.contains(EXPECTED_SHIPPING_METHOD)),
                "The shipping method '" + EXPECTED_SHIPPING_METHOD + "' is not offered: " + labels);
        checkoutPage.clickShippingMethodContinueButton();
    }

    /**
     * Chooses the payment method of the order.
     *
     * <p>The application shows the payment methods in a modal, the first method of the modal is
     * selected by default.</p>
     */
    private void chooseThePaymentMethod() {
        checkoutPage.clickPaymentChooseButton();
        WebUI.verifyTrue(checkoutPage.isPaymentMethodModalDisplayed(),
                "The modal with the payment methods is not displayed");
        WebUI.verifyTrue(checkoutPage.isPaymentMethodSelected(1),
                "The first payment method of the modal is not selected by default");
        List<String> labels = checkoutPage.getPaymentMethodLabels();
        WebUI.verifyTrue(labels.stream().anyMatch(label -> label.contains(EXPECTED_PAYMENT_METHOD)),
                "The payment method '" + EXPECTED_PAYMENT_METHOD + "' is not offered: " + labels);
        checkoutPage.clickPaymentMethodContinueButton();
    }

    /** Ticks the checkbox of the agreement to the terms and conditions. */
    private void agreeToTheTermsAndConditions() {
        WebUI.verifyTrue(checkoutPage.isAgreeCheckboxDisplayed(),
                "The checkbox of the agreement to the terms and conditions is not displayed");
        checkoutPage.clickAgreeCheckbox();
        WebUI.verifyTrue(checkoutPage.isAgreeCheckboxChecked(),
                "The checkbox of the agreement to the terms and conditions is not ticked");
    }

    /** Validates the section of the confirmation of the order. */
    private void verifyTheConfirmationOfTheOrder() {
        WebUI.verifyTrue(checkoutPage.isConfirmSectionDisplayed(),
                "The section of the confirmation of the order is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(checkoutPage.getConfirmProductName(), PRODUCT_NAME),
                "The product of the order is not displayed in the section of the confirmation");
        WebUI.verifyTrue(WebUI.verifyContains(checkoutPage.getConfirmTotal(), "$"),
                "The total of the order is not displayed in the section of the confirmation");
    }

    /** Confirms the order of the scenario and validates the order success page. */
    private void confirmTheOrder() {
        WebUI.verifyTrue(checkoutPage.isConfirmOrderButtonDisplayed(),
                "The button 'Confirm Order' of the section of the confirmation is not displayed");
        checkoutPage.confirmOrder();
        verifyTheOrderSuccessPageIsDisplayed();
    }

    /** Validates the order success page of the order of the scenario. */
    private void verifyTheOrderSuccessPageIsDisplayed() {
        WebUI.verifyTrue(orderSuccessPage.waitUntilDisplayed(30),
                "The order success page is not displayed, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(WebUI.verifyEquals(orderSuccessPage.getHeading().trim(), EXPECTED_SUCCESS_HEADING),
                "Unexpected heading of the order success page");
        WebUI.verifyTrue(WebUI.verifyContains(orderSuccessPage.getMessage(), "successfully processed"),
                "Unexpected message of the order success page");
    }

    /**
     * Validates that the address of the address book is displayed in the section of the billing
     * address or in the section of the delivery address.
     *
     * @param address text of the address that is displayed
     * @param area name of the section of the address
     */
    private void verifyTheAddressOfTheAddressBookIsDisplayed(String address, String area) {
        WebUI.verifyTrue(WebUI.verifyContains(address, ADDRESS_LINE_1),
                "The address of the address book is not displayed in the " + area + ": " + address);
        WebUI.verifyTrue(WebUI.verifyContains(address, ADDRESS_CITY),
                "The city of the address of the address book is not displayed in the " + area + ": " + address);
    }

    /**
     * Validates the placeholder of a field of an address.
     *
     * @param placeholder placeholder of the field
     * @param expected expected placeholder
     */
    private void verifyThePlaceholder(String placeholder, String expected) {
        WebUI.verifyTrue(WebUI.verifyEquals(placeholder.trim(), expected),
                "Unexpected placeholder of the field, expected '" + expected + "' but found '" + placeholder + "'");
    }

    /**
     * Enters the comment of the order, the application saves the comment with an Ajax call.
     */
    private void enterTheCommentOfTheOrder() {
        WebUI.verifyTrue(checkoutPage.isCommentDisplayed(),
                "The field of the comments about the order is not displayed");
        checkoutPage.setComment(ORDER_COMMENT);
        waitForTheConfirmationOfTheComment();
    }

    /**
     * Waits for the message of the application that confirms the comment of the order.
     *
     * <p>The application saves the comment with an Ajax call, the message of the confirmation
     * replaces the message of the previous action of the page.</p>
     */
    private void waitForTheConfirmationOfTheComment() {
        boolean confirmed = false;
        long deadline = System.currentTimeMillis() + 15_000L;
        while (System.currentTimeMillis() < deadline && !confirmed) {
            try {
                confirmed = commonPage.getSuccessAlertText().contains(COMMENT_SUCCESS_MESSAGE);
            } catch (Exception exception) {
                // The message was removed by the next Ajax call of the page, it is read again.
                confirmed = false;
            }
            if (!confirmed) {
                WebUI.sleep(0.5);
            }
        }
        WebUI.verifyTrue(confirmed, "The application did not confirm the comment of the order");
    }

    /**
     * Validates the warning message of a mandatory field of an address.
     *
     * @param message warning message of the field
     * @param field name of the field
     */
    private void verifyTheWarningMessageOfTheField(String message, String field) {
        WebUI.verifyTrue(!message.isEmpty(),
                "The warning message of the field '" + field + "' is not displayed");
    }

    // TEST_CASES

    @Test(description = "TC_CO_001 - Validate navigating to Checkout page when there are no products added to the Shopping Cart")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CO_001_navigatingToTheCheckoutPageWithAnEmptyShoppingCart() {
        openApplication();

        commonPage.clickCheckoutLink();

        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=checkout/cart"),
                "The customer was not taken to the 'Shopping Cart' page, current URL: " + WebUI.getCurrentUrl());
        WebUI.verifyTrue(cartPage.isDisplayed(), "The 'Shopping Cart' page is not displayed");
        WebUI.verifyTrue(cartPage.isEmptyMessageDisplayed(),
                "The message of an empty shopping cart is not displayed");
    }

    @Test(description = "TC_CO_002 - Validate navigating to Checkout page from 'Shopping Cart' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.REGRESSION})
    public void TC_CO_002_navigatingToTheCheckoutPageFromTheShoppingCartPage() {
        openApplication();
        addTheProductToTheShoppingCart();
        openTheShoppingCartPage();

        openTheCheckoutPage();
    }

    @Test(description = "TC_CO_003 - Validate navigating to Checkout page using 'Shopping Cart' header option")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.REGRESSION})
    public void TC_CO_003_navigatingToTheCheckoutPageWithTheCheckoutHeaderOption() {
        openApplication();
        addTheProductToTheShoppingCart();

        commonPage.clickCheckoutLink();

        verifyTheCheckoutPageIsDisplayed();
    }

    @Test(description = "TC_CO_004 - Validate navigating to Checkout page using 'Checkout' option in the Cart block")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.REGRESSION})
    public void TC_CO_004_navigatingToTheCheckoutPageWithTheCheckoutOptionOfTheCartBlock() {
        openApplication();
        addTheProductToTheShoppingCart();

        commonPage.clickCartButton();
        WebUI.verifyTrue(commonPage.isCartDropdownDisplayed(),
                "The drop down of the 'Cart' button of the header is not displayed");
        WebUI.verifyTrue(commonPage.isCartDropdownCheckoutLinkDisplayed(),
                "The 'Checkout' option of the drop down of the 'Cart' button is not displayed");
        commonPage.clickCartDropdownCheckoutLink();

        verifyTheCheckoutPageIsDisplayed();
    }

    @Test(description = "TC_CO_005 - Validate Checkout as SignedIn User (SignIn Checkout) by using an existing address during checkout")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_005_checkoutAsSignedInUserWithAnExistingAddress() {
        int addressId = addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            // ER-1 the billing details use the address of the address book
            WebUI.verifyTrue(checkoutPage.isPaymentAddressSectionDisplayed(),
                    "The section of the billing address is not displayed");
            WebUI.verifyTrue(checkoutPage.isPaymentExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the billing address is not selected");
            checkoutPage.selectPaymentAddress(String.valueOf(addressId));
            verifyTheAddressOfTheAddressBookIsDisplayed(checkoutPage.getSelectedPaymentAddressText(),
                    "billing address");

            // ER-2 the delivery details use the address of the address book
            WebUI.verifyTrue(checkoutPage.isShippingAddressSectionDisplayed(),
                    "The section of the delivery address is not displayed");
            WebUI.verifyTrue(checkoutPage.isShippingExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the delivery address is not selected");
            checkoutPage.selectShippingAddress(String.valueOf(addressId));
            verifyTheAddressOfTheAddressBookIsDisplayed(checkoutPage.getSelectedShippingAddressText(),
                    "delivery address");

            // ER-3 the shipping method
            chooseTheShippingMethod();

            // ER-4 the payment method
            chooseThePaymentMethod();

            // ER-5 the confirmation of the order
            verifyTheConfirmationOfTheOrder();

            // ER-6 the order is placed
            agreeToTheTermsAndConditions();
            confirmTheOrder();
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_006 - Validate Checkout as SignedIn User (SignIn Checkout) by entering new address into the mandatory fields of the Billing Details section during checkout")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_006_checkoutAsSignedInUserWithANewAddressInTheBillingDetails() {
        int addressId = addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            // ER-1 the billing details use the address of the address book by default
            WebUI.verifyTrue(checkoutPage.isPaymentAddressSectionDisplayed(),
                    "The section of the billing address is not displayed");
            WebUI.verifyTrue(checkoutPage.isPaymentExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the billing address is not selected");

            // ER-2 a new address is used for the billing details
            checkoutPage.selectPaymentNewAddress();
            WebUI.verifyTrue(checkoutPage.isPaymentAddressFormDisplayed(),
                    "The form of a new billing address is not displayed");
            fillTheMandatoryFieldsOfTheBillingAddress();
            checkoutPage.clickPaymentContinueButton();

            // ER-3 the delivery details use the address of the address book by default
            WebUI.verifyTrue(checkoutPage.isShippingAddressSectionDisplayed(),
                    "The section of the delivery address is not displayed");
            WebUI.verifyTrue(checkoutPage.isShippingExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the delivery address is not selected");
            checkoutPage.selectShippingAddress(String.valueOf(addressId));
            verifyTheAddressOfTheAddressBookIsDisplayed(checkoutPage.getSelectedShippingAddressText(),
                    "delivery address");

            // ER-4 the shipping method
            chooseTheShippingMethod();

            // ER-5 the payment method
            chooseThePaymentMethod();

            // ER-6 the confirmation of the order
            verifyTheConfirmationOfTheOrder();

            // ER-7 the order is placed
            agreeToTheTermsAndConditions();
            confirmTheOrder();
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_007 - Validate Checkout as SignedIn User (SignIn Checkout) by entering new address into all the fields of the Billing Details section during checkout")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_007_checkoutAsSignedInUserWithANewAddressInEveryFieldOfTheBillingDetails() {
        int addressId = addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            // ER-1 the billing details use the address of the address book by default
            WebUI.verifyTrue(checkoutPage.isPaymentExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the billing address is not selected");

            // ER-2 a new address is used for the billing details
            checkoutPage.selectPaymentNewAddress();
            WebUI.verifyTrue(checkoutPage.isPaymentAddressFormDisplayed(),
                    "The form of a new billing address is not displayed");
            fillEveryFieldOfTheBillingAddress();
            checkoutPage.clickPaymentContinueButton();

            // ER-3 the delivery details use the address of the address book by default
            WebUI.verifyTrue(checkoutPage.isShippingExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the delivery address is not selected");
            checkoutPage.selectShippingAddress(String.valueOf(addressId));
            verifyTheAddressOfTheAddressBookIsDisplayed(checkoutPage.getSelectedShippingAddressText(),
                    "delivery address");

            // ER-4 the shipping method
            chooseTheShippingMethod();

            // ER-5 the payment method
            chooseThePaymentMethod();

            // ER-6 the confirmation of the order
            verifyTheConfirmationOfTheOrder();

            // ER-7 the order is placed
            agreeToTheTermsAndConditions();
            confirmTheOrder();
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_008 - Validate text fields in Billing Details of the Checkout page has Placeholders")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.REGRESSION})
    public void TC_CO_008_theTextFieldsOfTheBillingDetailsHavePlaceholders() {
        // The application hides the options of the address of the customer while the address book
        // of the customer is empty, the scenario needs an address in the address book.
        addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            checkoutPage.selectPaymentNewAddress();
            WebUI.verifyTrue(checkoutPage.isPaymentAddressFormDisplayed(),
                    "The form of a new billing address is not displayed");

            // ER-1 every field of the billing details has its placeholder
            verifyThePlaceholder(checkoutPage.getPaymentFirstNamePlaceholder(), "First Name");
            verifyThePlaceholder(checkoutPage.getPaymentLastNamePlaceholder(), "Last Name");
            verifyThePlaceholder(checkoutPage.getPaymentCompanyPlaceholder(), "Company");
            verifyThePlaceholder(checkoutPage.getPaymentAddress1Placeholder(), "Address 1");
            verifyThePlaceholder(checkoutPage.getPaymentAddress2Placeholder(), "Address 2");
            verifyThePlaceholder(checkoutPage.getPaymentCityPlaceholder(), "City");
            verifyThePlaceholder(checkoutPage.getPaymentPostcodePlaceholder(), "Post Code");
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_009 - Validate without entering any fields in the Billing Section of the Checkout Page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CO_009_theBillingDetailsRejectAnEmptyForm() {
        // The application hides the options of the address of the customer while the address book
        // of the customer is empty, the scenario needs an address in the address book.
        addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            checkoutPage.selectPaymentNewAddress();
            WebUI.verifyTrue(checkoutPage.isPaymentAddressFormDisplayed(),
                    "The form of a new billing address is not displayed");

            // ER-1 the application warns about every mandatory field of the billing details
            checkoutPage.submitThePaymentAddressForm();

            verifyTheWarningMessageOfTheField(checkoutPage.getPaymentAddressError("firstname"), "first name");
            verifyTheWarningMessageOfTheField(checkoutPage.getPaymentAddressError("lastname"), "last name");
            verifyTheWarningMessageOfTheField(checkoutPage.getPaymentAddressError("address_1"), "address 1");
            verifyTheWarningMessageOfTheField(checkoutPage.getPaymentAddressError("city"), "city");
            verifyTheWarningMessageOfTheField(checkoutPage.getPaymentAddressError("postcode"), "post code");
            verifyTheWarningMessageOfTheField(checkoutPage.getPaymentAddressError("zone"), "region / state");
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_010 - Validate Checkout as SignedIn User (SignIn Checkout) by entering new address into the mandatory fields of the Delivery Details section during checkout")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_010_checkoutAsSignedInUserWithANewAddressInTheDeliveryDetails() {
        int addressId = addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            // ER-1 the billing details use the address of the address book by default
            WebUI.verifyTrue(checkoutPage.isPaymentExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the billing address is not selected");
            checkoutPage.selectPaymentAddress(String.valueOf(addressId));
            verifyTheAddressOfTheAddressBookIsDisplayed(checkoutPage.getSelectedPaymentAddressText(),
                    "billing address");

            // ER-2 and ER-3 a new address is used for the delivery details
            checkoutPage.selectShippingNewAddress();
            WebUI.verifyTrue(checkoutPage.isShippingAddressFormDisplayed(),
                    "The form of a new delivery address is not displayed");
            fillTheMandatoryFieldsOfTheDeliveryAddress();
            checkoutPage.continueShippingAddress();

            // ER-4 the shipping method
            chooseTheShippingMethod();

            // ER-5 the payment method
            chooseThePaymentMethod();

            // ER-6 the confirmation of the order
            verifyTheConfirmationOfTheOrder();

            // ER-7 the order is placed
            agreeToTheTermsAndConditions();
            confirmTheOrder();
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_011 - Validate Checkout as SignedIn User (SignIn Checkout) by entering new address into all the fields of the Delivery Details section during checkout")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_011_checkoutAsSignedInUserWithANewAddressInEveryFieldOfTheDeliveryDetails() {
        int addressId = addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            // ER-1 the billing details use the address of the address book by default
            WebUI.verifyTrue(checkoutPage.isPaymentExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the billing address is not selected");
            checkoutPage.selectPaymentAddress(String.valueOf(addressId));
            verifyTheAddressOfTheAddressBookIsDisplayed(checkoutPage.getSelectedPaymentAddressText(),
                    "billing address");

            // ER-2 and ER-3 a new address is used for the delivery details
            checkoutPage.selectShippingNewAddress();
            WebUI.verifyTrue(checkoutPage.isShippingAddressFormDisplayed(),
                    "The form of a new delivery address is not displayed");
            fillEveryFieldOfTheDeliveryAddress();
            checkoutPage.continueShippingAddress();

            // ER-4 the shipping method
            chooseTheShippingMethod();

            // ER-5 the payment method
            chooseThePaymentMethod();

            // ER-6 the confirmation of the order
            verifyTheConfirmationOfTheOrder();

            // ER-7 the order is placed
            agreeToTheTermsAndConditions();
            confirmTheOrder();
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_012 - Validate text fields in Delivery Details of the Checkout page has Placeholders")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.REGRESSION})
    public void TC_CO_012_theTextFieldsOfTheDeliveryDetailsHavePlaceholders() {
        // The application hides the options of the address of the customer while the address book
        // of the customer is empty, the scenario needs an address in the address book.
        addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            checkoutPage.selectShippingNewAddress();
            WebUI.verifyTrue(checkoutPage.isShippingAddressFormDisplayed(),
                    "The form of a new delivery address is not displayed");

            // ER-1 every field of the delivery details has its placeholder
            verifyThePlaceholder(checkoutPage.getShippingFirstNamePlaceholder(), "First Name");
            verifyThePlaceholder(checkoutPage.getShippingLastNamePlaceholder(), "Last Name");
            verifyThePlaceholder(checkoutPage.getShippingCompanyPlaceholder(), "Company");
            verifyThePlaceholder(checkoutPage.getShippingAddress1Placeholder(), "Address 1");
            verifyThePlaceholder(checkoutPage.getShippingAddress2Placeholder(), "Address 2");
            verifyThePlaceholder(checkoutPage.getShippingCityPlaceholder(), "City");
            verifyThePlaceholder(checkoutPage.getShippingPostcodePlaceholder(), "Post Code");
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_013 - Validate without entering any fields in the Delivery Details Section of the Checkout Page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.NEGATIVE})
    public void TC_CO_013_theDeliveryDetailsRejectAnEmptyForm() {
        // The application hides the options of the address of the customer while the address book
        // of the customer is empty, the scenario needs an address in the address book.
        addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            checkoutPage.selectShippingNewAddress();
            WebUI.verifyTrue(checkoutPage.isShippingAddressFormDisplayed(),
                    "The form of a new delivery address is not displayed");

            // ER-1 the application warns about every mandatory field of the delivery details
            checkoutPage.submitTheShippingAddressForm();

            verifyTheWarningMessageOfTheField(checkoutPage.getShippingAddressError("firstname"), "first name");
            verifyTheWarningMessageOfTheField(checkoutPage.getShippingAddressError("lastname"), "last name");
            verifyTheWarningMessageOfTheField(checkoutPage.getShippingAddressError("address_1"), "address 1");
            verifyTheWarningMessageOfTheField(checkoutPage.getShippingAddressError("city"), "city");
            verifyTheWarningMessageOfTheField(checkoutPage.getShippingAddressError("postcode"), "post code");
            verifyTheWarningMessageOfTheField(checkoutPage.getShippingAddressError("zone"), "region / state");
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_014 - Validate adding comments about your order in the 'Delivery Method' section of Checkout page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_014_addingACommentAboutTheOrderBeforeTheShippingMethod() {
        int addressId = addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            checkoutPage.selectPaymentAddress(String.valueOf(addressId));
            checkoutPage.selectShippingAddress(String.valueOf(addressId));

            // the comment of the order is entered before the shipping method is chosen
            enterTheCommentOfTheOrder();

            chooseTheShippingMethod();
            chooseThePaymentMethod();

            // ER-1 the comment is displayed as it is in the section of the payment method
            WebUI.verifyTrue(WebUI.verifyEquals(checkoutPage.getComment().trim(), ORDER_COMMENT),
                    "The comment of the order is not displayed in the section of the payment method");

            agreeToTheTermsAndConditions();
            confirmTheOrder();
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_015 - Validate adding comments about your order in the 'Payment Method' section of Checkout page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_015_addingACommentAboutTheOrderAfterThePaymentMethod() {
        int addressId = addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            loginAsTestAccount();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            checkoutPage.selectPaymentAddress(String.valueOf(addressId));
            checkoutPage.selectShippingAddress(String.valueOf(addressId));

            chooseTheShippingMethod();
            chooseThePaymentMethod();

            // the comment of the order is entered in the section of the payment method
            enterTheCommentOfTheOrder();

            // ER-1 the order is placed
            agreeToTheTermsAndConditions();
            confirmTheOrder();
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }

    @Test(description = "TC_CO_016 - Validate Guest Checkout")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_016_guestCheckout() {
        openApplication();
        addTheProductToTheShoppingCart();
        openTheShoppingCartPage();
        openTheCheckoutPage();

        checkoutPage.selectGuestCheckout();
        WebUI.verifyTrue(checkoutPage.isGuestCheckoutSelected(),
                "The option 'Guest Checkout' of the personal details is not selected");

        // ER-3 the checkbox 'My delivery and billing addresses are the same' is selected by default
        WebUI.verifyTrue(checkoutPage.isAddressMatchCheckboxDisplayed(),
                "The checkbox 'My delivery and billing addresses are the same' is not displayed");
        WebUI.verifyTrue(checkoutPage.isAddressMatchChecked(),
                "The checkbox 'My delivery and billing addresses are the same' is not selected by default");

        fillThePersonalDetails();
        fillEveryFieldOfTheBillingAddressOfTheGuest();
        checkoutPage.clickContinueButton();

        // ER-5 the shipping method
        chooseTheShippingMethod();

        // ER-7 the payment method
        chooseThePaymentMethod();

        // ER-9 the confirmation of the order
        verifyTheConfirmationOfTheOrder();

        // ER-10 the order is placed
        agreeToTheTermsAndConditions();
        confirmTheOrder();
    }

    @Test(description = "TC_CO_017 - Validate Checkout as New User")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_017_checkoutAsNewUser() {
        emailOfTheRegisteredAccount = null;
        try {
            openApplication();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            checkoutPage.selectRegisterAccount();
            WebUI.verifyTrue(checkoutPage.isRegisterAccountSelected(),
                    "The option 'Register Account' of the personal details is not selected");

            emailOfTheRegisteredAccount = fillThePersonalDetails();
            checkoutPage.setPassword(NEW_ACCOUNT_PASSWORD);
            WebUI.verifyTrue(checkoutPage.isPasswordFieldDisplayed(),
                    "The field of the password of the new account is not displayed");

            // the new account has to agree to the privacy policy
            WebUI.verifyTrue(checkoutPage.isRegisterAgreeDisplayed(),
                    "The checkbox of the agreement to the privacy policy is not displayed");
            checkoutPage.clickRegisterAgree();
            WebUI.verifyTrue(checkoutPage.isRegisterAgreeChecked(),
                    "The checkbox of the agreement to the privacy policy is not ticked");

            fillEveryFieldOfTheBillingAddressOfTheGuest();
            checkoutPage.clickContinueButton();

            // ER-5 the shipping method
            chooseTheShippingMethod();

            // ER-7 the payment method
            chooseThePaymentMethod();

            // ER-9 the confirmation of the order
            verifyTheConfirmationOfTheOrder();

            // ER-10 the order is placed
            agreeToTheTermsAndConditions();
            confirmTheOrder();
        } finally {
            if (emailOfTheRegisteredAccount != null) {
                deleteCustomer(emailOfTheRegisteredAccount);
            }
        }
    }

    @Test(description = "TC_CO_018 - Checkout by SigningIn")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CO_018_checkoutBySigningIn() {
        int addressId = addAddressToTheAddressBookOfTheTestAccount();
        try {
            openApplication();
            addTheProductToTheShoppingCart();
            openTheShoppingCartPage();
            openTheCheckoutPage();

            // The checkout page of a customer that is not logged in has no section 'Returning
            // Customer', the customer logs in through the link 'login page' of the section of the
            // personal details and the application returns to the checkout page.
            checkoutPage.clickLoginPageLink();
            loginPage.fillEmail(CommonPageOpenCart.getTestAccountEmail());
            loginPage.fillPassword(CommonPageOpenCart.getTestAccountPassword());
            loginPage.clickLoginButton();
            WebUI.waitForUrlContains("route=checkout/checkout", 30);
            verifyTheCheckoutPageIsDisplayed();

            // ER-3 the billing details use the address of the address book
            WebUI.verifyTrue(checkoutPage.isPaymentExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the billing address is not selected");
            checkoutPage.selectPaymentAddress(String.valueOf(addressId));
            verifyTheAddressOfTheAddressBookIsDisplayed(checkoutPage.getSelectedPaymentAddressText(),
                    "billing address");

            // ER-5 the delivery details use the address of the address book
            WebUI.verifyTrue(checkoutPage.isShippingExistingAddressSelected(),
                    "The option 'I want to use an existing address' of the delivery address is not selected");
            checkoutPage.selectShippingAddress(String.valueOf(addressId));
            verifyTheAddressOfTheAddressBookIsDisplayed(checkoutPage.getSelectedShippingAddressText(),
                    "delivery address");

            // ER-7 the shipping method
            chooseTheShippingMethod();

            // ER-8 the payment method
            chooseThePaymentMethod();

            // ER-9 the confirmation of the order
            verifyTheConfirmationOfTheOrder();

            // ER-10 the order is placed
            agreeToTheTermsAndConditions();
            confirmTheOrder();
        } finally {
            deleteAddressesOfTheTestAccount();
        }
    }
}
