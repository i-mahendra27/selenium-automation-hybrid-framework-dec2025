package com.mahendra.projects.opencart.pages.register;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

/**
 * Register Account page of the OpenCart storefront (route=account/register).
 *
 * <p>The installed build renders the mandatory fields as First Name, Last Name, E-Mail and
 * Password; "Telephone" and "Password Confirm" are not part of the form (see
 * docs/scenarios/opencart_testcases.xlsx - Register sheet, deviation notes).</p>
 */
public class RegisterPage {

    private final By form = ObjectUtils.getByLocatorFromConfig("register.form");
    private final By firstName = ObjectUtils.getByLocatorFromConfig("register.firstName");
    private final By lastName = ObjectUtils.getByLocatorFromConfig("register.lastName");
    private final By email = ObjectUtils.getByLocatorFromConfig("register.email");
    private final By password = ObjectUtils.getByLocatorFromConfig("register.password");
    private final By newsletter = ObjectUtils.getByLocatorFromConfig("register.newsletter");
    private final By customerGroup = ObjectUtils.getByLocatorFromConfig("register.customerGroup");
    private final By agree = ObjectUtils.getByLocatorFromConfig("register.agree");
    private final By continueButton = ObjectUtils.getByLocatorFromConfig("register.continueButton");
    private final By errorFirstName = ObjectUtils.getByLocatorFromConfig("register.errorFirstName");
    private final By errorLastName = ObjectUtils.getByLocatorFromConfig("register.errorLastName");
    private final By errorEmail = ObjectUtils.getByLocatorFromConfig("register.errorEmail");
    private final By errorPassword = ObjectUtils.getByLocatorFromConfig("register.errorPassword");
    private final By errorWarning = ObjectUtils.getByLocatorFromConfig("register.errorWarning");
    private final By privacyPolicyLink = ObjectUtils.getByLocatorFromConfig("register.privacyPolicyLink");
    private final By requiredField = ObjectUtils.getByLocatorFromConfig("register.requiredField");

    // fields

    public void setFirstName(String value) {
        WebUI.setText(firstName, value);
    }

    public void setLastName(String value) {
        WebUI.setText(lastName, value);
    }

    public void setEmail(String value) {
        WebUI.setText(email, value);
    }

    public void setPassword(String value) {
        WebUI.setText(password, value);
    }

    public void clearFirstName() {
        WebUI.clearText(firstName);
    }

    public void clearLastName() {
        WebUI.clearText(lastName);
    }

    public void clearEmail() {
        WebUI.clearText(email);
    }

    public void clearPassword() {
        WebUI.clearText(password);
    }

    /** Switches the Newsletter subscription on (value=1) or off (value=0). */
    public void setNewsletter(boolean subscribe) {
        if (subscribe) {
            if (!isNewsletterChecked()) {
                WebUI.clickElement(newsletter);
            }
        } else {
            if (isNewsletterChecked()) {
                WebUI.clickElement(newsletter);
            }
        }
    }

    public boolean isNewsletterChecked() {
        return WebUI.getWebElement(newsletter).isSelected();
    }

    /*Selects the customer group of the registration form*/
    public void selectCustomerGroup(String groupName) {
        WebUI.selectOptionByText(customerGroup, groupName);
    }

    public void agreePrivacyPolicy() {
        if (!isPrivacyPolicyChecked()) {
            WebUI.clickElement(agree);
        }
    }

    public boolean isPrivacyPolicyChecked() {
        return WebUI.getWebElement(agree).isSelected();
    }

    public void clickContinueButton() {
        WebUI.clickElement(continueButton);
    }

    public void clickPrivacyPolicyLink() {
        WebUI.clickElement(privacyPolicyLink);
    }

    // keyboard flow

    /** Fills the form using only keyboard keys (Tab / Space / Enter). */
    public void fillWithKeyboard(String first, String last, String mail, String pass) {
        WebUI.clickElement(firstName);
        WebUI.getWebElement(firstName).sendKeys(first);
        WebUI.getWebElement(firstName).sendKeys(Keys.TAB);
        WebUI.getWebElement(lastName).sendKeys(last);
        WebUI.getWebElement(lastName).sendKeys(Keys.TAB);
        WebUI.getWebElement(email).sendKeys(mail);
        WebUI.getWebElement(email).sendKeys(Keys.TAB);
        WebUI.getWebElement(password).sendKeys(pass);
    }

    // messages

    public String getFirstNameError() {
        return WebUI.getTextElement(errorFirstName);
    }

    public String getLastNameError() {
        return WebUI.getTextElement(errorLastName);
    }

    public String getEmailError() {
        return WebUI.getTextElement(errorEmail);
    }

    public String getPasswordError() {
        return WebUI.getTextElement(errorPassword);
    }

    public boolean isPageWarningDisplayed() {
        return WebUI.verifyElementVisible(errorWarning);
    }

    public String getPageWarning() {
        return WebUI.getTextElement(errorWarning);
    }

    // state

    public boolean isFormDisplayed() {
        return WebUI.verifyElementVisible(form);
    }

    public boolean isRequiredFieldMarked() {
        return WebUI.verifyElementPresent(requiredField);
    }

    public String getFirstNamePlaceholder() {
        return WebUI.getAttributeElement(firstName, "placeholder");
    }

    public String getLastNamePlaceholder() {
        return WebUI.getAttributeElement(lastName, "placeholder");
    }

    public String getEmailPlaceholder() {
        return WebUI.getAttributeElement(email, "placeholder");
    }

    public String getPasswordPlaceholder() {
        return WebUI.getAttributeElement(password, "placeholder");
    }

    public String getFirstNameValue() {
        return WebUI.getAttributeElement(firstName, "value");
    }

    public String getLastNameValue() {
        return WebUI.getAttributeElement(lastName, "value");
    }

    public String getEmailValue() {
        return WebUI.getAttributeElement(email, "value");
    }

    /** HTML5 validity of the E-Mail field (false when the browser rejects the value). */
    public boolean isEmailValueValid() {
        return WebUI.verifyHTML5ValidValueField(email);
    }

    /** Browser validation message of the E-Mail field. */
    public String getEmailValidationMessage() {
        return WebUI.getHTML5MessageField(email);
    }
}
