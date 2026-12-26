package com.mahendra.projects.opencart.pages.account;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

/**
 * 'Your Account Has Been Created!' page of the OpenCart storefront (route=account/success).
 */
public class AccountSuccessPage {

    private static final int WAIT_SECONDS = 10;

    private final By heading = By.xpath("//div[@id='content']//h1[normalize-space(text())='Your Account Has Been Created!']");
    private final By continueButton = ObjectUtils.getByLocatorFromConfig("accountSuccess.continueButton");
    private final By message = ObjectUtils.getByLocatorFromConfig("accountSuccess.message");
    private final By registrationConfirmation = ObjectUtils.getByLocatorFromConfig("accountSuccess.registrationConfirmation");

    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    public boolean isDisplayed() {
        return WebUI.isElementVisible(heading, WAIT_SECONDS);
    }

    public void clickContinue() {
        WebUI.clickElement(continueButton);
    }

    public String getMessage() {
        return WebUI.getTextElement(message);
    }

    /**
     * The registration confirmation of the page, for example
     * 'Thank you for registering with Your Store!'.
     */
    public String getRegistrationConfirmation() {
        return WebUI.getTextElement(registrationConfirmation);
    }

    public boolean isRegistrationConfirmationDisplayed() {
        return WebUI.verifyElementVisible(registrationConfirmation);
    }
}
