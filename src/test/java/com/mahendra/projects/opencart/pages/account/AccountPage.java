package com.mahendra.projects.opencart.pages.account;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

import java.util.List;

/**
 * My Account dashboard of the OpenCart storefront (route=account/account).
 */
public class AccountPage {

    private final By heading = By.xpath("//div[@id='content']//h1[normalize-space(text())='My Account']");
    private final By editAccountLink = ObjectUtils.getByLocatorFromConfig("account.editAccountLink");
    private final By changePasswordLink = ObjectUtils.getByLocatorFromConfig("account.changePasswordLink");
    private final By paymentMethodsLink = ObjectUtils.getByLocatorFromConfig("account.paymentMethodsLink");
    private final By addressBookLink = ObjectUtils.getByLocatorFromConfig("account.addressBookLink");
    private final By wishListLink = ObjectUtils.getByLocatorFromConfig("account.wishListLink");
    private final By orderHistoryLink = ObjectUtils.getByLocatorFromConfig("account.orderHistoryLink");
    private final By subscriptionsLink = ObjectUtils.getByLocatorFromConfig("account.subscriptionsLink");
    private final By downloadsLink = ObjectUtils.getByLocatorFromConfig("account.downloadsLink");
    private final By rewardPointsLink = ObjectUtils.getByLocatorFromConfig("account.rewardPointsLink");
    private final By returnsLink = ObjectUtils.getByLocatorFromConfig("account.returnsLink");
    private final By transactionsLink = ObjectUtils.getByLocatorFromConfig("account.transactionsLink");
    private final By affiliateLink = ObjectUtils.getByLocatorFromConfig("account.affiliateLink");
    private final By newsletterLink = ObjectUtils.getByLocatorFromConfig("account.newsletterLink");
    private final By sideMenu = ObjectUtils.getByLocatorFromConfig("account.sideMenu");
    private final By breadcrumb = ObjectUtils.getByLocatorFromConfig("account.breadcrumb");
    private final By breadcrumbItem = ObjectUtils.getByLocatorFromConfig("account.breadcrumbItem");
    private final By dashboardLink = ObjectUtils.getByLocatorFromConfig("account.dashboardLink");
    private final By sectionHeading = ObjectUtils.getByLocatorFromConfig("account.sectionHeading");

    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    public boolean isDisplayed() {
        return WebUI.isElementVisible(heading, 20);
    }

    public void clickEditAccount() {
        WebUI.clickElement(editAccountLink);
    }

    public void clickChangePassword() {
        WebUI.clickElement(changePasswordLink);
    }

    public void clickPaymentMethods() {
        WebUI.clickElement(paymentMethodsLink);
    }

    public void clickAddressBook() {
        WebUI.clickElement(addressBookLink);
    }

    public void clickWishList() {
        WebUI.clickElement(wishListLink);
    }

    public void clickOrderHistory() {
        WebUI.clickElement(orderHistoryLink);
    }

    public void clickDownloads() {
        WebUI.clickElement(downloadsLink);
    }

    public void clickRewardPoints() {
        WebUI.clickElement(rewardPointsLink);
    }

    public void clickReturns() {
        WebUI.clickElement(returnsLink);
    }

    public void clickTransactions() {
        WebUI.clickElement(transactionsLink);
    }

    public void clickAffiliate() {
        WebUI.clickElement(affiliateLink);
    }

    public void clickNewsletter() {
        WebUI.clickElement(newsletterLink);
    }

    public boolean isSideMenuLinkPresent(String linkText) {
        return WebUI.verifyElementTextContains(sideMenu, linkText);
    }

    /** Texts of the options of the Right Column of the page. */
    public List<String> getRightColumnLinkTexts() {
        return WebUI.getListElementsText(sideMenu);
    }

    /** True when the Right Column of the page offers an option with the given text. */
    public boolean isRightColumnLinkPresent(String linkText) {
        return getRightColumnLinkTexts().stream()
                .anyMatch(text -> text.trim().equalsIgnoreCase(linkText.trim()));
    }

    /** True when the page shows a breadcrumb. */
    public boolean isBreadcrumbDisplayed() {
        return WebUI.verifyElementVisible(breadcrumb);
    }

    /** Texts of the entries of the breadcrumb, the entry of the home icon holds no text. */
    public List<String> getBreadcrumbItems() {
        return WebUI.getListElementsText(breadcrumbItem);
    }

    /** Texts of the links of the dashboard, the links of every section of the page. */
    public List<String> getDashboardLinkTexts() {
        return WebUI.getListElementsText(dashboardLink);
    }

    /** True when the dashboard offers a link with the given text. */
    public boolean isDashboardLinkPresent(String linkText) {
        return getDashboardLinkTexts().stream()
                .anyMatch(text -> text.trim().equalsIgnoreCase(linkText.trim()));
    }

    /** Texts of the headings of the sections of the dashboard ('My Orders', 'Newsletter', ...). */
    public List<String> getSectionHeadings() {
        return WebUI.getListElementsText(sectionHeading);
    }
}
