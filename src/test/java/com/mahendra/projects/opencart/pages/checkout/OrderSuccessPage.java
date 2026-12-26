package com.mahendra.projects.opencart.pages.checkout;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

/**
 * Order success page of the OpenCart storefront (route=checkout/success).
 *
 * <p>The page confirms that the order was placed and offers the 'Continue' button that leads to
 * the Home page.</p>
 */
public class OrderSuccessPage {

    private final By container = ObjectUtils.getByLocatorFromConfig("orderSuccess.container");
    private final By heading = ObjectUtils.getByLocatorFromConfig("orderSuccess.heading");
    private final By message = ObjectUtils.getByLocatorFromConfig("orderSuccess.message");
    private final By continueButton = ObjectUtils.getByLocatorFromConfig("orderSuccess.continueButton");
    private final By myAccountLink = ObjectUtils.getByLocatorFromConfig("orderSuccess.myAccountLink");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(container, 10);
    }

    /**
     * Waits until the application leads to the order success page.
     *
     * <p>The application shows the page after the confirmation of the order, the confirmation is
     * sent by the application itself, so the page is not shown at the moment of the click.</p>
     *
     * @param timeoutSeconds number of seconds to wait
     * @return true when the order success page is displayed
     */
    public boolean waitUntilDisplayed(int timeoutSeconds) {
        try {
            return WebUI.waitForElementVisible(container, timeoutSeconds) != null;
        } catch (Exception e) {
            return false;
        }
    }

    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    public String getMessage() {
        return WebUI.getTextElement(message);
    }

    public boolean isContinueButtonDisplayed() {
        return WebUI.verifyElementVisible(continueButton);
    }

    /** Clicks the 'Continue' button of the order success page, it leads to the Home page. */
    public void clickContinueButton() {
        WebUI.clickElement(continueButton);
    }

    /**
     * True when the page shows the 'my account' link.
     *
     * <p>The link is only shown when the order was placed by a logged in customer, the order of a
     * guest does not lead to the customer pages.</p>
     */
    public boolean isMyAccountLinkDisplayed() {
        return WebUI.verifyElementVisible(myAccountLink);
    }

    /** Clicks the 'my account' link of the page, it leads to the My Account page. */
    public void clickMyAccountLink() {
        WebUI.clickElement(myAccountLink);
    }
}
