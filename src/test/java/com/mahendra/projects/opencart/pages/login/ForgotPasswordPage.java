package com.mahendra.projects.opencart.pages.login;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

/**
 * Forgot Password page of the OpenCart storefront (route=account/forgotten).
 */
public class ForgotPasswordPage {

    private final By form = ObjectUtils.getByLocatorFromConfig("login.forgottenForm");
    private final By heading = ObjectUtils.getByLocatorFromConfig("login.forgottenHeading");
    private final By email = ObjectUtils.getByLocatorFromConfig("login.email");

    public boolean isFormDisplayed() {
        return WebUI.verifyElementVisible(form);
    }

    public boolean isHeadingDisplayed() {
        return WebUI.verifyElementVisible(heading);
    }

    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    public void setEmail(String value) {
        WebUI.setText(email, value);
    }
}
