package com.mahendra.projects.opencart.pages.login;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

import java.util.List;

/**
 * Login page of the OpenCart storefront (route=account/login).
 */
public class LoginPage {

    private final By form = ObjectUtils.getByLocatorFromConfig("login.form");
    private final By email = ObjectUtils.getByLocatorFromConfig("login.email");
    private final By password = ObjectUtils.getByLocatorFromConfig("login.password");
    private final By loginButton = ObjectUtils.getByLocatorFromConfig("login.loginButton");
    private final By forgottenPasswordLink = ObjectUtils.getByLocatorFromConfig("login.forgottenPasswordLink");
    private final By newCustomerContinue = ObjectUtils.getByLocatorFromConfig("login.newCustomerContinue");
    private final By errorWarning = ObjectUtils.getByLocatorFromConfig("login.errorWarning");
    private final By emailLabel = ObjectUtils.getByLocatorFromConfig("login.emailLabel");
    private final By passwordLabel = ObjectUtils.getByLocatorFromConfig("login.passwordLabel");
    private final By returningCustomerHeading = ObjectUtils.getByLocatorFromConfig("login.returningCustomerHeading");
    private final By newCustomerHeading = ObjectUtils.getByLocatorFromConfig("login.newCustomerHeading");
    private final By breadcrumb = ObjectUtils.getByLocatorFromConfig("login.breadcrumb");
    private final By breadcrumbItem = ObjectUtils.getByLocatorFromConfig("login.breadcrumbItem");
    private final By rightColumnLoginLink = ObjectUtils.getByLocatorFromConfig("login.rightColumnLoginLink");
    private final By rightColumnRegisterLink = ObjectUtils.getByLocatorFromConfig("login.rightColumnRegisterLink");
    private final By rightColumnForgottenLink = ObjectUtils.getByLocatorFromConfig("login.rightColumnForgottenLink");
    private final By registerPageLoginLink = ObjectUtils.getByLocatorFromConfig("login.registerPageLoginLink");

    // fields

    public void setEmail(String value) {
        WebUI.setText(email, value);
    }

    public void setPassword(String value) {
        WebUI.setText(password, value);
    }

    /** Clears the 'E-Mail Address' field and fills it with the given value. */
    public void fillEmail(String value) {
        WebUI.clearAndFillText(email, value);
    }

    /** Clears the 'Password' field and fills it with the given value. */
    public void fillPassword(String value) {
        WebUI.clearAndFillText(password, value);
    }

    public void clickLoginButton() {
        WebUI.clickElement(loginButton);
    }

    public void clickForgottenPasswordLink() {
        WebUI.clickElement(forgottenPasswordLink);
    }

    public void clickNewCustomerContinue() {
        WebUI.clickElement(newCustomerContinue);
    }

    public void clickRightColumnLoginLink() {
        WebUI.clickElement(rightColumnLoginLink);
    }

    public void clickRightColumnRegisterLink() {
        WebUI.clickElement(rightColumnRegisterLink);
    }

    public void clickRightColumnForgottenLink() {
        WebUI.clickElement(rightColumnForgottenLink);
    }

    public void clickRegisterPageLoginLink() {
        WebUI.clickElement(registerPageLoginLink);
    }

    // keyboard flow

    /**
     * Fills the login form with the keyboard only: Tab moves from the E-Mail field to the
     * Password field and the Login button is submitted with Enter.
     */
    public void fillWithKeyboard(String mail, String pass) {
        WebUI.clickElement(email);
        WebUI.getWebElement(email).sendKeys(mail);
        WebUI.getWebElement(email).sendKeys(Keys.TAB);
        WebUI.getWebElement(password).sendKeys(pass);
        // Tab moves to the 'Forgotten Password' link, the next Tab reaches the Login button.
        WebUI.getWebElement(password).sendKeys(Keys.TAB);
        WebUI.getWebElement(password).sendKeys(Keys.TAB);
        WebUI.getWebElement(loginButton).sendKeys(Keys.ENTER);
    }

    // messages

    public boolean isFormDisplayed() {
        return WebUI.verifyElementVisible(form);
    }

    public boolean isErrorWarningDisplayed() {
        return WebUI.verifyElementVisible(errorWarning);
    }

    public String getErrorWarning() {
        return WebUI.getTextElement(errorWarning);
    }

    public String getWarningText() {
        return readAlertText("#alert .alert-danger");
    }

    public String getPageWarningText() {
        return readAlertText("#account-login .alert-danger");
    }

    public boolean isPageWarningDisplayed() {
        return !getPageWarningText().isBlank();
    }

    /** Reads the text of the first alert of the page that matches the given selector. */
    private String readAlertText(String selector) {
        Object text = WebUI.getJsExecutor().executeScript(
                "var alert = document.querySelector('" + selector + "'); return alert ? alert.innerText : '';");
        return text == null ? "" : text.toString().trim();
    }

    public boolean isForgottenPasswordLinkPresent() {
        return WebUI.verifyElementPresent(forgottenPasswordLink);
    }

    public boolean isNewCustomerContinuePresent() {
        return WebUI.verifyElementPresent(newCustomerContinue);
    }

    public boolean isLoginButtonDisplayed() {
        return WebUI.verifyElementVisible(loginButton);
    }

    public boolean isEmailFieldDisplayed() {
        return WebUI.verifyElementVisible(email);
    }

    public boolean isPasswordFieldDisplayed() {
        return WebUI.verifyElementVisible(password);
    }

    public boolean isReturningCustomerHeadingDisplayed() {
        return WebUI.verifyElementVisible(returningCustomerHeading);
    }

    public boolean isNewCustomerHeadingDisplayed() {
        return WebUI.verifyElementVisible(newCustomerHeading);
    }

    // state
    public String getEmailPlaceholder() {
        return WebUI.getAttributeElement(email, "placeholder");
    }

    public String getPasswordPlaceholder() {
        return WebUI.getAttributeElement(password, "placeholder");
    }

    /** Type of the password input, 'password' means the text is masked. */
    public String getPasswordInputType() {
        return WebUI.getAttributeElement(password, "type");
    }

    public String getEmailLabel() {
        return WebUI.getTextElement(emailLabel);
    }

    public String getPasswordLabel() {
        return WebUI.getTextElement(passwordLabel);
    }

    public String getReturningCustomerHeading() {
        return WebUI.getTextElement(returningCustomerHeading);
    }

    public String getNewCustomerHeading() {
        return WebUI.getTextElement(newCustomerHeading);
    }

    public List<String> getBreadcrumbItems() {
        return WebUI.getListElementsText(breadcrumbItem);
    }

    public boolean isBreadcrumbDisplayed() {
        return WebUI.verifyElementVisible(breadcrumb);
    }
}