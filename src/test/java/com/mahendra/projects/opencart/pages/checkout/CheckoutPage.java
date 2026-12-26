package com.mahendra.projects.opencart.pages.checkout;

import com.mahendra.exceptions.FrameworkException;
import com.mahendra.keywords.WebUI;
import com.mahendra.utils.LogUtils;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

import java.util.List;

/**
 * Checkout page of the OpenCart storefront (route=checkout/checkout).
 *
 * <p>The page of this build holds every step of the checkout at the same time: the personal
 * details of a guest, the billing address (the payment address of the application), the delivery
 * address (the shipping address of the application), the shipping method, the payment method and
 * the confirmation of the order. The steps of the addresses of a customer that is logged in are
 * Ajax calls of the application, the page reloads the confirmation of the order after every
 * step.</p>
 */
public class CheckoutPage {

    private final By heading = ObjectUtils.getByLocatorFromConfig("checkout.heading");
    private final By guestRadio = ObjectUtils.getByLocatorFromConfig("checkout.guestRadio");
    private final By registerRadio = ObjectUtils.getByLocatorFromConfig("checkout.registerRadio");
    private final By loginPageLink = ObjectUtils.getByLocatorFromConfig("checkout.loginPageLink");
    private final By firstName = ObjectUtils.getByLocatorFromConfig("checkout.firstName");
    private final By lastName = ObjectUtils.getByLocatorFromConfig("checkout.lastName");
    private final By email = ObjectUtils.getByLocatorFromConfig("checkout.email");
    private final By password = ObjectUtils.getByLocatorFromConfig("checkout.password");
    private final By newsletter = ObjectUtils.getByLocatorFromConfig("checkout.newsletter");
    private final By registerAgree = ObjectUtils.getByLocatorFromConfig("checkout.registerAgree");
    private final By addressMatchCheckbox = ObjectUtils.getByLocatorFromConfig("checkout.addressMatchCheckbox");
    private final By continueButton = ObjectUtils.getByLocatorFromConfig("checkout.continueButton");
    private final By errorFirstName = ObjectUtils.getByLocatorFromConfig("checkout.errorFirstName");
    private final By errorLastName = ObjectUtils.getByLocatorFromConfig("checkout.errorLastName");
    private final By errorEmail = ObjectUtils.getByLocatorFromConfig("checkout.errorEmail");
    private final By errorPassword = ObjectUtils.getByLocatorFromConfig("checkout.errorPassword");

    private final By paymentAddressSection = ObjectUtils.getByLocatorFromConfig("checkout.paymentAddressSection");
    private final By paymentAddressLegend = ObjectUtils.getByLocatorFromConfig("checkout.paymentAddressLegend");
    private final By paymentExistingRadio = ObjectUtils.getByLocatorFromConfig("checkout.paymentExistingRadio");
    private final By paymentNewRadio = ObjectUtils.getByLocatorFromConfig("checkout.paymentNewRadio");
    private final By paymentAddressSelect = ObjectUtils.getByLocatorFromConfig("checkout.paymentAddressSelect");
    private final By paymentAddressOption = ObjectUtils.getByLocatorFromConfig("checkout.paymentAddressOption");
    private final By paymentAddressForm = ObjectUtils.getByLocatorFromConfig("checkout.paymentAddressForm");
    private final By paymentFirstName = ObjectUtils.getByLocatorFromConfig("checkout.paymentFirstName");
    private final By paymentLastName = ObjectUtils.getByLocatorFromConfig("checkout.paymentLastName");
    private final By paymentCompany = ObjectUtils.getByLocatorFromConfig("checkout.paymentCompany");
    private final By paymentAddress1 = ObjectUtils.getByLocatorFromConfig("checkout.paymentAddress1");
    private final By paymentAddress2 = ObjectUtils.getByLocatorFromConfig("checkout.paymentAddress2");
    private final By paymentCity = ObjectUtils.getByLocatorFromConfig("checkout.paymentCity");
    private final By paymentPostcode = ObjectUtils.getByLocatorFromConfig("checkout.paymentPostcode");
    private final By paymentCountry = ObjectUtils.getByLocatorFromConfig("checkout.paymentCountry");
    private final By paymentZone = ObjectUtils.getByLocatorFromConfig("checkout.paymentZone");
    private final By paymentContinueButton = ObjectUtils.getByLocatorFromConfig("checkout.paymentContinueButton");
    private final By errorPaymentFirstName = ObjectUtils.getByLocatorFromConfig("checkout.errorPaymentFirstName");
    private final By errorPaymentLastName = ObjectUtils.getByLocatorFromConfig("checkout.errorPaymentLastName");
    private final By errorPaymentAddress1 = ObjectUtils.getByLocatorFromConfig("checkout.errorPaymentAddress1");
    private final By errorPaymentCity = ObjectUtils.getByLocatorFromConfig("checkout.errorPaymentCity");
    private final By errorPaymentPostcode = ObjectUtils.getByLocatorFromConfig("checkout.errorPaymentPostcode");
    private final By errorPaymentCountry = ObjectUtils.getByLocatorFromConfig("checkout.errorPaymentCountry");
    private final By errorPaymentZone = ObjectUtils.getByLocatorFromConfig("checkout.errorPaymentZone");

    private final By shippingAddressSection = ObjectUtils.getByLocatorFromConfig("checkout.shippingAddressSection");
    private final By shippingAddressLegend = ObjectUtils.getByLocatorFromConfig("checkout.shippingAddressLegend");
    private final By shippingExistingRadio = ObjectUtils.getByLocatorFromConfig("checkout.shippingExistingRadio");
    private final By shippingNewRadio = ObjectUtils.getByLocatorFromConfig("checkout.shippingNewRadio");
    private final By shippingAddressSelect = ObjectUtils.getByLocatorFromConfig("checkout.shippingAddressSelect");
    private final By shippingAddressOption = ObjectUtils.getByLocatorFromConfig("checkout.shippingAddressOption");
    private final By shippingAddressForm = ObjectUtils.getByLocatorFromConfig("checkout.shippingAddressForm");
    private final By shippingFirstName = ObjectUtils.getByLocatorFromConfig("checkout.shippingFirstName");
    private final By shippingLastName = ObjectUtils.getByLocatorFromConfig("checkout.shippingLastName");
    private final By shippingCompany = ObjectUtils.getByLocatorFromConfig("checkout.shippingCompany");
    private final By shippingAddress1 = ObjectUtils.getByLocatorFromConfig("checkout.shippingAddress1");
    private final By shippingAddress2 = ObjectUtils.getByLocatorFromConfig("checkout.shippingAddress2");
    private final By shippingCity = ObjectUtils.getByLocatorFromConfig("checkout.shippingCity");
    private final By shippingPostcode = ObjectUtils.getByLocatorFromConfig("checkout.shippingPostcode");
    private final By shippingCountry = ObjectUtils.getByLocatorFromConfig("checkout.shippingCountry");
    private final By shippingZone = ObjectUtils.getByLocatorFromConfig("checkout.shippingZone");
    private final By shippingAddressContinueButton = ObjectUtils.getByLocatorFromConfig("checkout.shippingAddressContinueButton");
    private final By errorShippingFirstName = ObjectUtils.getByLocatorFromConfig("checkout.errorShippingFirstName");
    private final By errorShippingLastName = ObjectUtils.getByLocatorFromConfig("checkout.errorShippingLastName");
    private final By errorShippingAddress1 = ObjectUtils.getByLocatorFromConfig("checkout.errorShippingAddress1");
    private final By errorShippingCity = ObjectUtils.getByLocatorFromConfig("checkout.errorShippingCity");
    private final By errorShippingPostcode = ObjectUtils.getByLocatorFromConfig("checkout.errorShippingPostcode");
    private final By errorShippingCountry = ObjectUtils.getByLocatorFromConfig("checkout.errorShippingCountry");
    private final By errorShippingZone = ObjectUtils.getByLocatorFromConfig("checkout.errorShippingZone");
    private final By errorShippingAddress = ObjectUtils.getByLocatorFromConfig("checkout.errorShippingAddress");

    private final By shippingMethodSection = ObjectUtils.getByLocatorFromConfig("checkout.shippingMethodSection");
    private final By shippingMethodLegend = ObjectUtils.getByLocatorFromConfig("checkout.shippingMethodLegend");
    private final By shippingMethodModal = ObjectUtils.getByLocatorFromConfig("checkout.shippingMethodModal");
    private final By shippingMethodModalOpen = ObjectUtils.getByLocatorFromConfig("checkout.shippingMethodModalOpen");
    private final By shippingMethodText = ObjectUtils.getByLocatorFromConfig("checkout.shippingMethodText");
    private final By shippingChooseButton = ObjectUtils.getByLocatorFromConfig("checkout.shippingChooseButton");
    private final By shippingMethodRadio = ObjectUtils.getByLocatorFromConfig("checkout.shippingMethodRadio");
    private final By shippingMethodLabel = ObjectUtils.getByLocatorFromConfig("checkout.shippingMethodLabel");
    private final By shippingMethodContinueButton = ObjectUtils.getByLocatorFromConfig("checkout.shippingMethodContinueButton");
    private final By paymentMethodSection = ObjectUtils.getByLocatorFromConfig("checkout.paymentMethodSection");
    private final By paymentMethodLegend = ObjectUtils.getByLocatorFromConfig("checkout.paymentMethodLegend");
    private final By paymentMethodModal = ObjectUtils.getByLocatorFromConfig("checkout.paymentMethodModal");
    private final By paymentMethodModalOpen = ObjectUtils.getByLocatorFromConfig("checkout.paymentMethodModalOpen");
    private final By paymentMethodText = ObjectUtils.getByLocatorFromConfig("checkout.paymentMethodText");
    private final By paymentChooseButton = ObjectUtils.getByLocatorFromConfig("checkout.paymentChooseButton");
    private final By paymentMethodRadio = ObjectUtils.getByLocatorFromConfig("checkout.paymentMethodRadio");
    private final By paymentMethodLabel = ObjectUtils.getByLocatorFromConfig("checkout.paymentMethodLabel");
    private final By paymentMethodContinueButton = ObjectUtils.getByLocatorFromConfig("checkout.paymentMethodContinueButton");
    private final By comment = ObjectUtils.getByLocatorFromConfig("checkout.comment");
    private final By agreeCheckbox = ObjectUtils.getByLocatorFromConfig("checkout.agreeCheckbox");
    private final By confirmSection = ObjectUtils.getByLocatorFromConfig("checkout.confirmSection");
    private final By confirmProductLink = ObjectUtils.getByLocatorFromConfig("checkout.confirmProductLink");
    private final By confirmTotal = ObjectUtils.getByLocatorFromConfig("checkout.confirmTotal");
    private final By confirmButton = ObjectUtils.getByLocatorFromConfig("checkout.confirmButton");
    private final By successAlert = ObjectUtils.getByLocatorFromConfig("common.pageAlertSuccess");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(heading, 10);
    }

    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    /**
     * True when the form of the shipping address of a logged in customer is displayed.
     *
     * <p>The checkout of a guest holds the option 'Guest Checkout', the checkout of a logged in
     * customer holds the form of the delivery address instead.</p>
     */
    public boolean isShippingAddressDisplayed() {
        return WebUI.verifyElementVisible(shippingFirstName, 15);
    }

    // --- personal details of a guest ---

    /** Selects the 'Guest Checkout' option of the customer details. */
    public void selectGuestCheckout() {
        WebUI.clickElement(guestRadio);
    }

    /** Clicks the link 'login page' of the personal details, it opens the Login page. */
    public void clickLoginPageLink() {
        WebUI.clickElement(loginPageLink);
    }

    /** Selects the 'Register Account' option of the customer details. */
    public void selectRegisterAccount() {
        WebUI.clickElement(registerRadio);
    }

    /** True when the 'Guest Checkout' option is selected. */
    public boolean isGuestCheckoutSelected() {
        return WebUI.isElementSelected(guestRadio, 5);
    }

    /** True when the 'Register Account' option is selected. */
    public boolean isRegisterAccountSelected() {
        return WebUI.isElementSelected(registerRadio, 5);
    }

    public void setFirstName(String value) {
        WebUI.setText(firstName, value);
    }

    public void setLastName(String value) {
        WebUI.setText(lastName, value);
    }

    public void setEmail(String value) {
        WebUI.setText(email, value);
    }

    /** Fills the password of the account that is registered during the checkout. */
    public void setPassword(String value) {
        WebUI.setText(password, value);
    }

    /** True when the field of the password of the new account is displayed. */
    public boolean isPasswordFieldDisplayed() {
        return WebUI.verifyElementVisible(password, 5);
    }

    /** True when the checkbox of the agreement to the privacy policy is displayed. */
    public boolean isRegisterAgreeDisplayed() {
        return WebUI.verifyElementVisible(registerAgree, 5);
    }

    /** Ticks the checkbox of the agreement to the privacy policy. */
    public void clickRegisterAgree() {
        WebUI.clickElement(registerAgree);
    }

    /** True when the checkbox of the agreement to the privacy policy is ticked. */
    public boolean isRegisterAgreeChecked() {
        return WebUI.isElementSelected(registerAgree, 5);
    }

    /** True when the checkbox of the newsletter of the new account is displayed. */
    public boolean isNewsletterDisplayed() {
        return WebUI.verifyElementVisible(newsletter, 5);
    }

    /** True when the checkbox 'My delivery and billing addresses are the same' is displayed. */
    public boolean isAddressMatchCheckboxDisplayed() {
        return WebUI.verifyElementVisible(addressMatchCheckbox, 5);
    }

    /** True when the checkbox 'My delivery and billing addresses are the same' is ticked. */
    public boolean isAddressMatchChecked() {
        return WebUI.isElementSelected(addressMatchCheckbox, 5);
    }

    /** Ticks the checkbox 'My delivery and billing addresses are the same'. */
    public void clickAddressMatchCheckbox() {
        WebUI.clickElement(addressMatchCheckbox);
    }

    /** Message of the field of the first name of the personal details. */
    public String getFirstNameError() {
        return WebUI.getTextElement(errorFirstName).trim();
    }

    /** Message of the field of the last name of the personal details. */
    public String getLastNameError() {
        return WebUI.getTextElement(errorLastName).trim();
    }

    /** Message of the field of the e-mail address of the personal details. */
    public String getEmailError() {
        return WebUI.getTextElement(errorEmail).trim();
    }

    /** Message of the field of the password of the new account. */
    public String getPasswordError() {
        return WebUI.getTextElement(errorPassword).trim();
    }

    /** Sends the details of the guest to the application. */
    public void clickContinueButton() {
        WebUI.clickElement(continueButton);
        // The application confirms the saved details of the guest.
        WebUI.verifyElementVisible(successAlert, 15);
    }

    // --- billing address (the payment address of the application) ---

    /** True when the section of the billing address is displayed. */
    public boolean isPaymentAddressSectionDisplayed() {
        return WebUI.verifyElementVisible(paymentAddressSection, 10);
    }

    /** Title of the section of the billing address. */
    public String getPaymentAddressLegend() {
        return WebUI.getTextElement(paymentAddressLegend).trim();
    }

    /** True when the form of a new billing address is displayed. */
    public boolean isPaymentAddressFormDisplayed() {
        return WebUI.verifyElementVisible(paymentAddressForm, 10);
    }

    /** Selects the option 'I want to use an existing address' of the billing address. */
    public void selectPaymentExistingAddress() {
        WebUI.clickElement(paymentExistingRadio);
    }

    /** Selects the option 'I want to use a new address' of the billing address. */
    public void selectPaymentNewAddress() {
        WebUI.clickElement(paymentNewRadio);
    }

    /** True when the option 'I want to use an existing address' of the billing address is selected. */
    public boolean isPaymentExistingAddressSelected() {
        return WebUI.isElementSelected(paymentExistingRadio, 5);
    }

    /** True when the option 'I want to use a new address' of the billing address is selected. */
    public boolean isPaymentNewAddressSelected() {
        return WebUI.isElementSelected(paymentNewRadio, 5);
    }

    /** True when the list of the addresses of the address book of the customer is displayed. */
    public boolean isPaymentAddressListDisplayed() {
        return WebUI.verifyElementVisible(paymentAddressSelect, 5);
    }

    /** Entries of the list of the addresses of the address book of the customer. */
    public List<String> getPaymentAddressOptions() {
        return WebUI.getListElementsText(paymentAddressOption);
    }

    /**
     * Chooses one of the addresses of the address book of the customer for the billing address.
     *
     * <p>The application saves the address with an Ajax call when the address is chosen, the
     * method waits for the message that confirms the saved address.</p>
     *
     * @param addressId identifier of the address
     */
    public void selectPaymentAddress(String addressId) {
        WebUI.selectOptionByValue(paymentAddressSelect, addressId);
        waitForTheConfirmationOfTheSavedAddress();
    }

    /**
     * Chooses one of the addresses of the address book of the customer for the billing address.
     *
     * @param index position of the address in the list (0 based)
     */
    public void selectPaymentAddressByIndex(int index) {
        WebUI.selectOptionByIndex(paymentAddressSelect, index);
        waitForTheConfirmationOfTheSavedAddress();
    }

    /**
     * Chooses one of the addresses of the address book of the customer for the delivery address.
     *
     * <p>The application saves the address with an Ajax call when the address is chosen, the
     * method waits for the message that confirms the saved address.</p>
     *
     * @param addressId identifier of the address
     */
    public void selectShippingAddress(String addressId) {
        WebUI.selectOptionByValue(shippingAddressSelect, addressId);
        waitForTheConfirmationOfTheSavedAddress();
    }

    /**
     * Chooses one of the addresses of the address book of the customer for the delivery address.
     *
     * @param index position of the address in the list (0 based)
     */
    public void selectShippingAddressByIndex(int index) {
        WebUI.selectOptionByIndex(shippingAddressSelect, index);
        waitForTheConfirmationOfTheSavedAddress();
    }

    /** Text of the address that is chosen in the list of the addresses of the billing address. */
    public String getSelectedPaymentAddressText() {
        return getSelectedAddressText(paymentAddressSelect, getPaymentAddressOptions());
    }

    /** Text of the address that is chosen in the list of the addresses of the delivery address. */
    public String getSelectedShippingAddressText() {
        return getSelectedAddressText(shippingAddressSelect, getShippingAddressOptions());
    }

    public void setPaymentFirstName(String value) {
        WebUI.setText(paymentFirstName, value);
    }

    public void setPaymentLastName(String value) {
        WebUI.setText(paymentLastName, value);
    }

    public void setPaymentCompany(String value) {
        WebUI.setText(paymentCompany, value);
    }

    public void setPaymentAddress1(String value) {
        WebUI.setText(paymentAddress1, value);
    }

    public void setPaymentAddress2(String value) {
        WebUI.setText(paymentAddress2, value);
    }

    public void setPaymentCity(String value) {
        WebUI.setText(paymentCity, value);
    }

    public void setPaymentPostcode(String value) {
        WebUI.setText(paymentPostcode, value);
    }

    /** Placeholder of the field of the first name of the billing address. */
    public String getPaymentFirstNamePlaceholder() {
        return WebUI.getAttributeElement(paymentFirstName, "placeholder");
    }

    /** Placeholder of the field of the last name of the billing address. */
    public String getPaymentLastNamePlaceholder() {
        return WebUI.getAttributeElement(paymentLastName, "placeholder");
    }

    /** Placeholder of the field of the company of the billing address. */
    public String getPaymentCompanyPlaceholder() {
        return WebUI.getAttributeElement(paymentCompany, "placeholder");
    }

    /** Placeholder of the field of the address 1 of the billing address. */
    public String getPaymentAddress1Placeholder() {
        return WebUI.getAttributeElement(paymentAddress1, "placeholder");
    }

    /** Placeholder of the field of the address 2 of the billing address. */
    public String getPaymentAddress2Placeholder() {
        return WebUI.getAttributeElement(paymentAddress2, "placeholder");
    }

    /** Placeholder of the field of the city of the billing address. */
    public String getPaymentCityPlaceholder() {
        return WebUI.getAttributeElement(paymentCity, "placeholder");
    }

    /** Placeholder of the field of the post code of the billing address. */
    public String getPaymentPostcodePlaceholder() {
        return WebUI.getAttributeElement(paymentPostcode, "placeholder");
    }

    /**
     * Selects the country of the billing address by its name.
     *
     * @param countryName name of the country
     */
    public void selectPaymentCountry(String countryName) {
        selectCountry(paymentCountry, countryName);
    }

    /** Selects the first zone (state) of the chosen country of the billing address. */
    public void selectPaymentZone() {
        selectFirstZone(paymentZone);
    }

    /** Sends the billing address of the customer to the application. */
    public void clickPaymentContinueButton() {
        WebUI.clickElement(paymentContinueButton);
        // The application confirms the saved billing address.
        WebUI.verifyElementVisible(successAlert, 15);
    }

    /**
     * Sends the billing address of the customer to the application without waiting for the message
     * that confirms the saved address.
     *
     * <p>The application rejects the address when a mandatory field is empty, the method is used
     * by the scenarios that validate the warning messages of the fields.</p>
     */
    public void submitThePaymentAddressForm() {
        WebUI.clickElement(paymentContinueButton);
    }

    /**
     * Message of the field of the billing address.
     *
     * @param field name of the field: firstname, lastname, address_1, city, postcode, country or
     *              zone
     * @return the message of the field
     */
    public String getPaymentAddressError(String field) {
        return WebUI.getTextElement(paymentErrorLocator(field)).trim();
    }

    // --- delivery address (the shipping address of the application) ---

    /** True when the section of the delivery address is displayed. */
    public boolean isShippingAddressSectionDisplayed() {
        return WebUI.verifyElementVisible(shippingAddressSection, 10);
    }

    /** Title of the section of the delivery address. */
    public String getShippingAddressLegend() {
        return WebUI.getTextElement(shippingAddressLegend).trim();
    }

    /** True when the form of a new delivery address is displayed. */
    public boolean isShippingAddressFormDisplayed() {
        return WebUI.verifyElementVisible(shippingAddressForm, 10);
    }

    /** Selects the option 'I want to use an existing address' of the delivery address. */
    public void selectShippingExistingAddress() {
        WebUI.clickElement(shippingExistingRadio);
    }

    /** Selects the option 'I want to use a new address' of the delivery address. */
    public void selectShippingNewAddress() {
        WebUI.clickElement(shippingNewRadio);
    }

    /** True when the option 'I want to use an existing address' of the delivery address is selected. */
    public boolean isShippingExistingAddressSelected() {
        return WebUI.isElementSelected(shippingExistingRadio, 5);
    }

    /** True when the option 'I want to use a new address' of the delivery address is selected. */
    public boolean isShippingNewAddressSelected() {
        return WebUI.isElementSelected(shippingNewRadio, 5);
    }

    /** True when the list of the addresses of the address book of the customer is displayed. */
    public boolean isShippingAddressListDisplayed() {
        return WebUI.verifyElementVisible(shippingAddressSelect, 5);
    }

    /** Entries of the list of the addresses of the address book of the customer. */
    public List<String> getShippingAddressOptions() {
        return WebUI.getListElementsText(shippingAddressOption);
    }

    /** Fills the first name of the address of a logged in customer. */
    public void setShippingFirstName(String value) {
        WebUI.setText(shippingFirstName, value);
    }

    /** Fills the last name of the address of a logged in customer. */
    public void setShippingLastName(String value) {
        WebUI.setText(shippingLastName, value);
    }

    /** Fills the company of the address of a logged in customer. */
    public void setShippingCompany(String value) {
        WebUI.setText(shippingCompany, value);
    }

    /** Fills the address 1 of the address of a logged in customer. */
    public void setAddress1(String value) {
        WebUI.setText(shippingAddress1, value);
    }

    /** Fills the address 2 of the address of a logged in customer. */
    public void setShippingAddress2(String value) {
        WebUI.setText(shippingAddress2, value);
    }

    /** Fills the city of the address of a logged in customer. */
    public void setCity(String value) {
        WebUI.setText(shippingCity, value);
    }

    /** Fills the post code of the address of a logged in customer. */
    public void setPostcode(String value) {
        WebUI.setText(shippingPostcode, value);
    }

    /** Placeholder of the field of the first name of the delivery address. */
    public String getShippingFirstNamePlaceholder() {
        return WebUI.getAttributeElement(shippingFirstName, "placeholder");
    }

    /** Placeholder of the field of the last name of the delivery address. */
    public String getShippingLastNamePlaceholder() {
        return WebUI.getAttributeElement(shippingLastName, "placeholder");
    }

    /** Placeholder of the field of the company of the delivery address. */
    public String getShippingCompanyPlaceholder() {
        return WebUI.getAttributeElement(shippingCompany, "placeholder");
    }

    /** Placeholder of the field of the address 1 of the delivery address. */
    public String getShippingAddress1Placeholder() {
        return WebUI.getAttributeElement(shippingAddress1, "placeholder");
    }

    /** Placeholder of the field of the address 2 of the delivery address. */
    public String getShippingAddress2Placeholder() {
        return WebUI.getAttributeElement(shippingAddress2, "placeholder");
    }

    /** Placeholder of the field of the city of the delivery address. */
    public String getShippingCityPlaceholder() {
        return WebUI.getAttributeElement(shippingCity, "placeholder");
    }

    /** Placeholder of the field of the post code of the delivery address. */
    public String getShippingPostcodePlaceholder() {
        return WebUI.getAttributeElement(shippingPostcode, "placeholder");
    }

    /**
     * Selects the country of the delivery address by its name.
     *
     * @param countryName name of the country
     */
    public void selectCountry(String countryName) {
        selectCountry(shippingCountry, countryName);
    }

    /** Selects the first zone (state) of the chosen country of the delivery address. */
    public void selectFirstZone() {
        selectFirstZone(shippingZone);
    }

    /**
     * Sends the address of a logged in customer to the application.
     *
     * <p>The customer has no address in the address book, so the checkout shows the form of a new
     * address. The button of the address step belongs to the shipping address of the customer.</p>
     */
    public void continueShippingAddress() {
        WebUI.clickElement(shippingAddressContinueButton);
        // The application confirms the saved address of the customer.
        WebUI.verifyElementVisible(successAlert, 15);
    }

    /**
     * Sends the address of the customer to the application without waiting for the message that
     * confirms the saved address.
     *
     * <p>The application rejects the address when a mandatory field is empty, the method is used
     * by the scenarios that validate the warning messages of the fields.</p>
     */
    public void submitTheShippingAddressForm() {
        WebUI.clickElement(shippingAddressContinueButton);
    }

    /**
     * Message of the field of the delivery address.
     *
     * @param field name of the field: firstname, lastname, address_1, city, postcode, country or
     *              zone
     * @return the message of the field
     */
    public String getShippingAddressError(String field) {
        return WebUI.getTextElement(shippingErrorLocator(field)).trim();
    }

    /** Message of the list of the addresses of the address book of the customer. */
    public String getShippingAddressError() {
        return WebUI.getTextElement(errorShippingAddress).trim();
    }

    // --- shipping method, payment method and the confirmation of the order ---

    /** True when the section of the shipping method is displayed. */
    public boolean isShippingMethodSectionDisplayed() {
        return WebUI.verifyElementVisible(shippingMethodSection, 10);
    }

    /** Title of the section of the shipping method. */
    public String getShippingMethodLegend() {
        return WebUI.getTextElement(shippingMethodLegend).trim();
    }

    /** True when the section of the payment method is displayed. */
    public boolean isPaymentMethodSectionDisplayed() {
        return WebUI.verifyElementVisible(paymentMethodSection, 10);
    }

    /** Title of the section of the payment method. */
    public String getPaymentMethodLegend() {
        return WebUI.getTextElement(paymentMethodLegend).trim();
    }

    /** Shipping method that is chosen in the section of the shipping method. */
    public String getShippingMethodText() {
        return WebUI.getAttributeElement(shippingMethodText, "value");
    }

    /** Payment method that is chosen in the section of the payment method. */
    public String getPaymentMethodText() {
        return WebUI.getAttributeElement(paymentMethodText, "value");
    }

    /** Labels of the shipping methods of the modal of the shipping method. */
    public List<String> getShippingMethodLabels() {
        return WebUI.getListElementsText(shippingMethodLabel);
    }

    /** True when the modal with the shipping methods is displayed. */
    public boolean isShippingMethodModalDisplayed() {
        return WebUI.verifyElementVisible(shippingMethodModal, 15);
    }

    /** True when the modal with the payment methods is displayed. */
    public boolean isPaymentMethodModalDisplayed() {
        return WebUI.verifyElementVisible(paymentMethodModal, 15);
    }

    /** Labels of the payment methods of the modal of the payment method. */
    public List<String> getPaymentMethodLabels() {
        return WebUI.getListElementsText(paymentMethodLabel);
    }

    /** Clicks the 'Choose' button of the section of the shipping method. */
    public void clickShippingChooseButton() {
        WebUI.clickElement(shippingChooseButton);
    }

    /** Clicks the 'Continue' button of the modal of the shipping method. */
    public void clickShippingMethodContinueButton() {
        WebUI.clickElement(shippingMethodContinueButton);
        waitForTheModalToClose(shippingMethodModalOpen, shippingMethodContinueButton);
    }

    /** True when the shipping method at the given position is selected (1 based). */
    public boolean isShippingMethodSelected(int position) {
        return WebUI.isElementSelected(shippingMethodRadioByPosition(position), 5);
    }

    /** Selects the shipping method at the given position (1 based). */
    public void clickShippingMethod(int position) {
        WebUI.clickElement(shippingMethodRadioByPosition(position));
    }

    /** Clicks the 'Choose' button of the section of the payment method. */
    public void clickPaymentChooseButton() {
        WebUI.clickElement(paymentChooseButton);
    }

    /** Clicks the 'Continue' button of the modal of the payment method. */
    public void clickPaymentMethodContinueButton() {
        WebUI.clickElement(paymentMethodContinueButton);
        waitForTheModalToClose(paymentMethodModalOpen, paymentMethodContinueButton);
    }

    /** True when the payment method at the given position is selected (1 based). */
    public boolean isPaymentMethodSelected(int position) {
        return WebUI.isElementSelected(paymentMethodRadioByPosition(position), 5);
    }

    /** Selects the payment method at the given position (1 based). */
    public void clickPaymentMethod(int position) {
        WebUI.clickElement(paymentMethodRadioByPosition(position));
    }

    /** Picks the first shipping method of the modal of the shipping step. */
    public void chooseShippingMethod() {
        for (int attempt = 0; attempt < 3; attempt++) {
            WebUI.waitForElementVisible(shippingChooseButton, 15);
            WebUI.clickElement(shippingChooseButton);
            if (WebUI.checkElementExist(shippingMethodRadio, 10, 500)) {
                WebUI.clickElement(shippingMethodRadio);
                WebUI.clickElement(shippingMethodContinueButton);
                return;
            }
        }
        throw new FrameworkException("The modal of the shipping step did not offer any shipping method");
    }

    /** Picks the first payment method of the modal of the payment step. */
    public void choosePaymentMethod() {
        for (int attempt = 0; attempt < 3; attempt++) {
            WebUI.waitForElementVisible(paymentChooseButton, 15);
            WebUI.clickElement(paymentChooseButton);
            if (WebUI.checkElementExist(paymentMethodRadio, 10, 500)) {
                WebUI.clickElement(paymentMethodRadio);
                WebUI.clickElement(paymentMethodContinueButton);
                return;
            }
        }
        throw new FrameworkException("The modal of the payment step did not offer any payment method");
    }

    /** Enters the given text into the field of the comments about the order. */
    public void setComment(String value) {
        WebUI.clearAndFillText(comment, value);
    }

    /** Text of the field of the comments about the order. */
    public String getComment() {
        return WebUI.getAttributeElement(comment, "value");
    }

    /** True when the field of the comments about the order is displayed. */
    public boolean isCommentDisplayed() {
        return WebUI.verifyElementVisible(comment, 10);
    }

    /** True when the checkbox of the agreement to the terms and conditions is displayed. */
    public boolean isAgreeCheckboxDisplayed() {
        return WebUI.verifyElementVisible(agreeCheckbox, 5);
    }

    /** Ticks the checkbox of the agreement to the terms and conditions. */
    public void clickAgreeCheckbox() {
        WebUI.clickElement(agreeCheckbox);
    }

    /** True when the checkbox of the agreement to the terms and conditions is ticked. */
    public boolean isAgreeCheckboxChecked() {
        return WebUI.isElementSelected(agreeCheckbox, 5);
    }

    /** True when the section of the confirmation of the order is displayed. */
    public boolean isConfirmSectionDisplayed() {
        return WebUI.verifyElementVisible(confirmSection, 10);
    }

    /** Name of the product of the section of the confirmation of the order. */
    public String getConfirmProductName() {
        return WebUI.getTextElement(confirmProductLink).trim();
    }

    /** Total of the order of the section of the confirmation of the order. */
    public String getConfirmTotal() {
        return WebUI.getTextElement(confirmTotal).trim();
    }

    /** True when the button 'Confirm Order' of the section of the confirmation is displayed. */
    public boolean isConfirmOrderButtonDisplayed() {
        return WebUI.verifyElementVisible(confirmButton, 15);
    }

    /** Confirms the order, the application shows the order success page. */
    public void confirmOrder() {
        for (int attempt = 0; attempt < 3; attempt++) {
            if (WebUI.checkElementExist(confirmButton, 5, 500)) {
                WebUI.clickElement(confirmButton);
                return;
            }
            // The application loads the confirm step with an AJAX request, the state of the page
            // is written into the log when the step does not arrive.
            LogUtils.error("The confirm step of the checkout is not displayed. Page: "
                    + WebUI.getPageSource().replaceAll("\\s+", " "));
        }
        throw new FrameworkException("The confirm step of the checkout is not displayed");
    }

    // --- helpers ---

    /** Waits for the message of the application that confirms the saved address. */
    private void waitForTheConfirmationOfTheSavedAddress() {
        WebUI.verifyElementVisible(successAlert, 15);
    }

    /**
     * Waits until the modal of the checkout is closed.
     *
     * <p>The application closes the modal of the shipping method and of the payment method after
     * it saved the chosen method, the modal covers the page while it is displayed.</p>
     *
     * <p>The application answers the AJAX request of the modal with a delay or not at all, the
     * click on the 'Continue' button is then lost while the modal stays open. The button is
     * clicked again when the modal is still open after some seconds.</p>
     *
     * @param modalOpen locator of the displayed modal
     * @param continueButton locator of the 'Continue' button of the modal
     */
    private void waitForTheModalToClose(By modalOpen, By continueButton) {
        long start = System.currentTimeMillis();
        long deadline = start + 15_000L;
        long nextRetry = start + 5_000L;
        int retries = 0;
        while (System.currentTimeMillis() < deadline) {
            if (!WebUI.checkElementExist(modalOpen, 1, 300)) {
                return;
            }
            long now = System.currentTimeMillis();
            if (now >= nextRetry && retries < 2) {
                retries++;
                nextRetry = now + 5_000L;
                LogUtils.warn("The modal of the checkout is still open after " + (now - start)
                        + " ms, the 'Continue' button is clicked again, retry: " + retries);
                clickContinueButtonAgain(continueButton);
            }
            WebUI.sleep(0.25);
        }
        Object chainState = WebUI.getJsExecutor().executeScript(
                "return (window.chain ? 'start=' + window.chain.start + ' pending=' + window.chain.data.length : 'no chain');");
        throw new FrameworkException("The modal of the checkout was not closed: " + modalOpen
                + " | chain: " + chainState
                + " | " + WebUI.getPageSource().replaceAll("\\s+", " "));
    }

    /**
     * Clicks the 'Continue' button of a modal of the checkout again.
     *
     * <p>The click is skipped when the button is not displayed, the failure of the click is
     * written into the log because the wait of the modal reports the state of the page.</p>
     *
     * @param continueButton locator of the 'Continue' button of the modal
     */
    private void clickContinueButtonAgain(By continueButton) {
        if (!WebUI.checkElementExist(continueButton, 2, 300)) {
            LogUtils.warn("The 'Continue' button of the modal is not displayed, the click is skipped");
            return;
        }
        try {
            WebUI.clickElement(continueButton);
        } catch (FrameworkException e) {
            LogUtils.error("The 'Continue' button of the modal could not be clicked again", e);
        }
    }

    /**
     * Text of the address that is chosen in the list of the addresses of the customer.
     *
     * @param addressSelect field of the list of the addresses
     * @param options entries of the list of the addresses
     * @return the text of the chosen address, an empty text when no address is chosen
     */
    private String getSelectedAddressText(By addressSelect, List<String> options) {
        int index = WebUI.getSelectedOptionIndex(addressSelect);
        if (index < 0 || index >= options.size()) {
            return "";
        }
        return options.get(index).trim();
    }

    /**
     * Selects the country of an address by its name.
     *
     * <p>The application disables the field while it loads the zones of the country. The country of
     * the session is already the chosen one, so the event is dispatched again to make the
     * application load the zones of the country.</p>
     *
     * @param countrySelect field of the country
     * @param countryName name of the country
     */
    private void selectCountry(By countrySelect, String countryName) {
        if (!WebUI.isElementEnabled(countrySelect, 10)) {
            throw new FrameworkException("The country of the address could not be selected");
        }
        WebUI.selectOptionByText(countrySelect, countryName);
        WebUI.getJsExecutor().executeScript("arguments[0].dispatchEvent(new Event('change'));",
                WebUI.getWebElement(countrySelect));
    }

    /**
     * Selects the first zone (state) of the chosen country.
     *
     * <p>The application replaces the list of the zones after the country was chosen, the method
     * waits for the options of the list and it selects a zone again as long as the selection does
     * not stay.</p>
     *
     * @param zoneSelect field of the zones
     */
    private void selectFirstZone(By zoneSelect) {
        for (int attempt = 0; attempt < 60; attempt++) {
            // The application disables the field while it loads the zones of the country, an
            // option of a disabled field cannot be selected.
            if (WebUI.getOptionTotal(zoneSelect) > 1 && WebUI.isElementEnabled(zoneSelect, 2)) {
                WebUI.selectOptionByIndex(zoneSelect, 1);
                if (WebUI.getSelectedOptionIndex(zoneSelect) == 1) {
                    return;
                }
            }
            WebUI.sleep(0.25);
        }
        throw new FrameworkException("The zone of the address could not be selected");
    }

    /** Locator of the radio button of the shipping method at the given position (1 based). */
    private By shippingMethodRadioByPosition(int position) {
        return By.xpath("(//*[@id='form-shipping-method']//input[@name='shipping_method'])["
                + position + "]");
    }

    /** Locator of the radio button of the payment method at the given position (1 based). */
    private By paymentMethodRadioByPosition(int position) {
        return By.xpath("(//*[@id='form-payment-method']//input[@name='payment_method'])["
                + position + "]");
    }

    /**
     * Locator of the message of a field of the billing address.
     *
     * @param field name of the field
     * @return locator of the message
     */
    private By paymentErrorLocator(String field) {
        return switch (field) {
            case "firstname" -> errorPaymentFirstName;
            case "lastname" -> errorPaymentLastName;
            case "address_1" -> errorPaymentAddress1;
            case "city" -> errorPaymentCity;
            case "postcode" -> errorPaymentPostcode;
            case "country" -> errorPaymentCountry;
            case "zone" -> errorPaymentZone;
            default -> throw new FrameworkException("Unknown field of the billing address: " + field);
        };
    }

    /**
     * Locator of the message of a field of the delivery address.
     *
     * @param field name of the field
     * @return locator of the message
     */
    private By shippingErrorLocator(String field) {
        return switch (field) {
            case "firstname" -> errorShippingFirstName;
            case "lastname" -> errorShippingLastName;
            case "address_1" -> errorShippingAddress1;
            case "city" -> errorShippingCity;
            case "postcode" -> errorShippingPostcode;
            case "country" -> errorShippingCountry;
            case "zone" -> errorShippingZone;
            default -> throw new FrameworkException("Unknown field of the delivery address: " + field);
        };
    }
}
