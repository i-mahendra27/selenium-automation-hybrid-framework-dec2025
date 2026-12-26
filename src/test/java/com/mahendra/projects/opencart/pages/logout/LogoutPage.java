package com.mahendra.projects.opencart.pages.logout;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

import java.util.List;

/**
 * Account Logout page of the OpenCart storefront (route=account/logout).
 *
 * <p>The page is shown after the customer was logged out, it offers the 'Continue' button that
 * leads to the Home page.</p>
 */
public class LogoutPage {

    private final By heading = ObjectUtils.getByLocatorFromConfig("logout.heading");
    private final By message = ObjectUtils.getByLocatorFromConfig("logout.message");
    private final By continueButton = ObjectUtils.getByLocatorFromConfig("logout.continueButton");
    private final By breadcrumb = ObjectUtils.getByLocatorFromConfig("logout.breadcrumb");
    private final By breadcrumbItem = ObjectUtils.getByLocatorFromConfig("logout.breadcrumbItem");

    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    public boolean isDisplayed() {
        return WebUI.isElementVisible(heading, 20);
    }

    /** Text of the confirmation that the customer was logged off. */
    public String getMessage() {
        return WebUI.getTextElement(message);
    }

    public boolean isMessageDisplayed() {
        return WebUI.verifyElementVisible(message);
    }

    public void clickContinueButton() {
        WebUI.clickElement(continueButton);
    }

    public boolean isContinueButtonDisplayed() {
        return WebUI.verifyElementVisible(continueButton);
    }

    public String getContinueButtonText() {
        return WebUI.getTextElement(continueButton);
    }

    public List<String> getBreadcrumbItems() {
        return WebUI.getListElementsText(breadcrumbItem);
    }

    public boolean isBreadcrumbDisplayed() {
        return WebUI.verifyElementVisible(breadcrumb);
    }
}
