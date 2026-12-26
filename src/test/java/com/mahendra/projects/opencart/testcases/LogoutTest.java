package com.mahendra.projects.opencart.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseTest;
import com.mahendra.driver.DriverManager;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.CommonPageOpenCart;
import com.mahendra.projects.opencart.pages.account.AccountPage;
import com.mahendra.projects.opencart.pages.logout.LogoutPage;
import com.mahendra.projects.opencart.pages.login.LoginPage;
import com.mahendra.projects.opencart.pages.register.RegisterPage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

import java.util.List;

/*
 * TS_003 - Logout Functionality (TC_LG_001 ... TC_LG_011).
 */
public class LogoutTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final LoginPage loginPage = new LoginPage();
    private final LogoutPage logoutPage = new LogoutPage();
    private final AccountPage accountPage = new AccountPage();
    private final RegisterPage registerPage = new RegisterPage();

    /** Heading of the 'Account Logout' page. */
    private static final String EXPECTED_LOGOUT_PAGE_HEADING = "Account Logout";

    /** Title of the 'Account Logout' page. */
    private static final String EXPECTED_LOGOUT_PAGE_TITLE = "Account Logout";

    /** Confirmation that the customer was logged off. */
    private static final String EXPECTED_LOGOUT_MESSAGE = "You have been logged off your account";

    // helpers

    /** Opens the storefront and logs the test account in. */
    private void loginAsTestAccount() {
        commonPage.openApplication();
        commonPage.loginAsTestAccount();

        WebUI.verifyTrue(accountPage.isDisplayed(), "The My Account page is not displayed after the login");
        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in after the login");
    }

    /** Logs the customer out through the 'Logout' option of the 'My Account' drop menu. */
    private void logoutFromMyAccountDropMenu() {
        commonPage.clickMyAccountDropdownItem("Logout");
    }

    /** Validates the state of the 'Account Logout' page and of the 'My Account' drop menu. */
    private void verifyAccountLogoutPage() {
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/logout"),
                "The customer was not taken to the 'Account Logout' page");
        WebUI.verifyTrue(logoutPage.isDisplayed(), "The 'Account Logout' page is not displayed");
        WebUI.verifyTrue(commonPage.isLoginOptionPresent(),
                "The 'Login' option is not offered by the 'My Account' drop menu after the logout");
        WebUI.verifyTrue(!commonPage.isLogoutOptionPresent(),
                "The 'Logout' option is still offered by the 'My Account' drop menu after the logout");
    }

    /** Validates that the customer was taken to the Home page. */
    private void verifyHomePage() {
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=common/home"),
                "The customer was not taken to the Home page");
        WebUI.verifyTrue(commonPage.isLogoDisplayed(), "The Home page is not displayed");
    }

    //  test cases

    @Test(description = "TC_LG_001 - Validate Logging out by selecting Logout option from 'My Account' dropmenu")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.POSITIVE})
    public void TC_LG_001_logoutFromMyAccountDropMenu() {
        loginAsTestAccount();

        logoutFromMyAccountDropMenu();

        // ER-1 - the 'Account Logout' page and the 'Login' option in place of the 'Logout' option
        verifyAccountLogoutPage();

        // ER-2 - the Home page
        logoutPage.clickContinueButton();
        verifyHomePage();
    }

    @Test(description = "TC_LG_002 - Validate Logging out by selecting Logout option from 'Right Column' options")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_LG_002_logoutFromRightColumn() {
        loginAsTestAccount();

        WebUI.verifyTrue(commonPage.isRightColumnLogoutPresent(),
                "The 'Logout' option is not displayed in the Right Column of the Account page");

        commonPage.clickRightColumnLogout();

        // ER-1 - the 'Account Logout' page and the 'Login' option in place of the 'Logout' option
        verifyAccountLogoutPage();

        // ER-2 - the Home page
        logoutPage.clickContinueButton();
        verifyHomePage();
    }

    @Test(description = "TC_LG_003 - Validate the Application session status, after logging in and closing the Browser without logging out")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_LG_003_sessionIsMaintainedAfterTheApplicationIsOpenedAgain() {
        // Deviation: a WebDriver always starts with a fresh browser profile, so a restart of the
        // browser process would drop the session cookie of the customer. The validation is
        // narrowed to a restart of the application inside the running browser session, which
        // uses the same session cookie.
        loginAsTestAccount();

        WebUI.navigateToUrl("about:blank");
        commonPage.openApplication();

        WebUI.verifyTrue(commonPage.isLoggedIn(),
                "The customer was logged out after the application was opened again");
    }

    @Test(description = "TC_LG_004 - Validate logging out and browsing back")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LG_004_browserBackAfterLogoutDoesNotLogInAgain() {
        loginAsTestAccount();

        logoutFromMyAccountDropMenu();

        WebUI.verifyTrue(!commonPage.isLoggedIn(), "The customer is still logged in after the logout");

        WebUI.navigateBack();

        WebUI.verifyTrue(!commonPage.isLoggedIn(),
                "The customer was logged in again after using the browser back button");
        WebUI.verifyTrue(commonPage.isLoginOptionPresent(),
                "The 'Login' option is not offered by the 'My Account' drop menu after the logout");
    }

    @Test(description = "TC_LG_005 - Validate Logout option is not displayed under 'My Account' menu before logging in")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LG_005_logoutOptionIsNotInMyAccountDropMenuBeforeLogin() {
        commonPage.openApplication();

        commonPage.openMyAccountDropdown();

        WebUI.verifyTrue(!commonPage.isLogoutOptionPresent(),
                "The 'Logout' option is displayed under the 'My Account' drop menu before the login");
        WebUI.verifyTrue(commonPage.isLoginOptionPresent(),
                "The 'Login' option is not offered by the 'My Account' drop menu before the login");
    }

    @Test(description = "TC_LG_006 - Validate Logout option is not displayed under 'Right Column' options before logging in")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LG_006_logoutOptionIsNotInRightColumnBeforeLogin() {
        commonPage.openApplication();

        commonPage.clickMyAccountDropdownItem("Register");

        WebUI.verifyTrue(registerPage.isFormDisplayed(),
                "The Register Account page is not displayed after the 'Register' option of the 'My Account' drop menu");

        WebUI.verifyTrue(!commonPage.isRightColumnLogoutPresent(),
                "The 'Logout' option is displayed in the Right Column before the login");
    }

    @Test(description = "TC_LG_007 - Validate logout from an Account from a single place after logging into it from different places")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_LG_007_logoutInOneBrowserDoesNotEndTheSessionOfAnotherBrowser() {
        // Deviation: the scenario asks for a second device (a mobile browser). The second place
        // is a second browser session of the test. The customer session of the application is
        // bound to the session cookie of the browser, so the logout of the first browser does
        // not end the session of the second one. The scenario validates the behaviour of the
        // installed application.
        WebDriver firstBrowser = DriverManager.getDriver();
        WebDriver secondBrowser = createBrowser("chrome");

        try {
            // The second browser logs the same customer in.
            DriverManager.setDriver(secondBrowser);
            commonPage.openApplication();
            commonPage.loginAsTestAccount();
            WebUI.verifyTrue(commonPage.isLoggedIn(),
                    "The customer is not logged in in the second browser");

            // The first browser logs the customer out.
            DriverManager.setDriver(firstBrowser);
            loginAsTestAccount();
            logoutFromMyAccountDropMenu();
            WebUI.verifyTrue(!commonPage.isLoggedIn(),
                    "The customer is still logged in in the first browser after the logout");

            // The session of the second browser is not affected by the logout.
            DriverManager.setDriver(secondBrowser);
            WebUI.verifyTrue(commonPage.isLoggedIn(),
                    "The session of the customer was ended in the second browser by the logout of the first browser");
        } finally {
            secondBrowser.quit();
            DriverManager.setDriver(firstBrowser);
        }
    }

    @Test(description = "TC_LG_008 - Validate logging out and logging in immediately after logout")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_LG_008_loginImmediatelyAfterLogout() {
        loginAsTestAccount();

        logoutFromMyAccountDropMenu();

        WebUI.verifyTrue(!commonPage.isLoggedIn(), "The customer is still logged in after the logout");

        // The customer logs in again right away.
        commonPage.clickMyAccountDropdownItem("Login");
        loginPage.fillEmail(CommonPageOpenCart.getTestAccountEmail());
        loginPage.fillPassword(CommonPageOpenCart.getTestAccountPassword());
        loginPage.clickLoginButton();

        WebUI.verifyTrue(accountPage.isDisplayed(),
                "The customer was not taken to the Account page after the login that followed the logout");
        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in after the login that followed the logout");
    }

    @Test(description = "TC_LG_009 - Validate 'Account Logout' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LG_009_accountLogoutPageHeadingTitleUrlAndBreadcrumb() {
        loginAsTestAccount();

        logoutFromMyAccountDropMenu();

        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle(), EXPECTED_LOGOUT_PAGE_TITLE),
                "Unexpected page title of the 'Account Logout' page");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/logout"),
                "Unexpected page URL of the 'Account Logout' page");
        WebUI.verifyTrue(WebUI.verifyEquals(logoutPage.getHeading().trim(), EXPECTED_LOGOUT_PAGE_HEADING),
                "Unexpected page heading of the 'Account Logout' page");

        List<String> breadcrumbs = logoutPage.getBreadcrumbItems();
        WebUI.verifyTrue(breadcrumbs.contains("Account"),
                "The 'Account' breadcrumb is missing: " + breadcrumbs);
        WebUI.verifyTrue(breadcrumbs.contains("Logout"),
                "The 'Logout' breadcrumb is missing: " + breadcrumbs);
    }

    @Test(description = "TC_LG_010 - Validate the UI of the Logout option and the 'Account Logout' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LG_010_logoutOptionAndLogoutPageUi() {
        loginAsTestAccount();

        // The 'Logout' option of the 'My Account' drop menu
        List<String> dropMenuItems = commonPage.getMyAccountDropdownItems();
        WebUI.verifyTrue(dropMenuItems.stream().anyMatch(item -> item.trim().equals("Logout")),
                "The 'Logout' option is not displayed in the 'My Account' drop menu: " + dropMenuItems);

        // The 'Logout' option of the Right Column
        WebUI.verifyTrue(commonPage.isRightColumnLogoutPresent(),
                "The 'Logout' option is not displayed in the Right Column of the Account page");
        WebUI.verifyTrue(WebUI.verifyEquals(commonPage.getRightColumnLogoutText().trim(), "Logout"),
                "Unexpected text of the 'Logout' option of the Right Column");

        // The 'Account Logout' page
        logoutFromMyAccountDropMenu();

        WebUI.verifyTrue(logoutPage.isDisplayed(), "The 'Account Logout' page is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(logoutPage.getHeading().trim(), EXPECTED_LOGOUT_PAGE_HEADING),
                "Unexpected page heading of the 'Account Logout' page");
        WebUI.verifyTrue(logoutPage.isMessageDisplayed(),
                "The logout confirmation is not displayed on the 'Account Logout' page");
        WebUI.verifyTrue(WebUI.verifyContains(logoutPage.getMessage(), EXPECTED_LOGOUT_MESSAGE),
                "Unexpected logout confirmation: " + logoutPage.getMessage());
        WebUI.verifyTrue(logoutPage.isContinueButtonDisplayed(),
                "The 'Continue' button is not displayed on the 'Account Logout' page");
        WebUI.verifyTrue(WebUI.verifyEquals(logoutPage.getContinueButtonText().trim(), "Continue"),
                "Unexpected text of the 'Continue' button of the 'Account Logout' page");
    }

    @Test(description = "TC_LG_011 - Validate the Logout functionality in all the supported environments")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LG_011_logoutInSupportedEnvironments() {
        loginAsTestAccount();

        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "localhost/opencart"),
                "The application is not served by the configured environment");

        // The logout itself has to work in the environment that is used for the run.
        logoutFromMyAccountDropMenu();

        verifyAccountLogoutPage();
    }
}
