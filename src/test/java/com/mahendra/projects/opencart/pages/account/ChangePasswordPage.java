package com.mahendra.projects.opencart.pages.account;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

/**
 * Change Password page of the OpenCart storefront (route=account/password).
 */
public class ChangePasswordPage {

    private final By form = ObjectUtils.getByLocatorFromConfig("password.form");
    private final By newPassword = ObjectUtils.getByLocatorFromConfig("password.newPassword");
    private final By confirmPassword = ObjectUtils.getByLocatorFromConfig("password.confirmPassword");
    private final By continueButton = ObjectUtils.getByLocatorFromConfig("password.continueButton");
    private final By errorPassword = ObjectUtils.getByLocatorFromConfig("password.errorPassword");
    private final By errorConfirm = ObjectUtils.getByLocatorFromConfig("password.errorConfirm");

    public boolean isFormDisplayed() {
        return WebUI.verifyElementVisible(form);
    }

    public void setNewPassword(String value) {
        WebUI.setText(newPassword, value);
    }

    public void setConfirmPassword(String value) {
        WebUI.setText(confirmPassword, value);
    }

    public void clickContinueButton() {
        WebUI.clickElement(continueButton);
    }

    public String getPasswordError() {
        return WebUI.getTextElement(errorPassword);
    }

    public String getConfirmError() {
        return WebUI.getTextElement(errorConfirm);
    }
}
