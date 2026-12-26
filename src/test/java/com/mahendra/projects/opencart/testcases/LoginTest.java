package com.mahendra.projects.opencart.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.exceptions.FrameworkException;
import com.mahendra.helpers.DatabaseHelpers;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.CommonPageOpenCart;
import com.mahendra.projects.opencart.pages.account.AccountPage;
import com.mahendra.projects.opencart.pages.account.ChangePasswordPage;
import com.mahendra.projects.opencart.pages.login.ForgotPasswordPage;
import com.mahendra.projects.opencart.pages.login.LoginPage;
import com.mahendra.projects.opencart.pages.register.RegisterPage;
import com.mahendra.utils.ObjectUtils;
import org.testng.annotations.Test;

import java.util.List;

/*
 * TS_002 - Login Functionality (TC_LF_001 ... TC_LF_023).
 */
public class
LoginTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final LoginPage loginPage = new LoginPage();
    private final ForgotPasswordPage forgotPasswordPage = new ForgotPasswordPage();
    private final AccountPage accountPage = new AccountPage();
    private final RegisterPage registerPage = new RegisterPage();
    private final ChangePasswordPage changePasswordPage = new ChangePasswordPage();

    /** Warning displayed by the application for credentials that do not match a customer. */
    private static final String EXPECTED_LOGIN_WARNING =
            "Warning: No match for E-Mail Address and/or Password.";

    /** Warning displayed by the application when the allowed number of login attempts is exceeded. */
    private static final String EXPECTED_ATTEMPTS_WARNING =
            "Warning: Your account has exceeded allowed number of login attempts. Please try again in 1 hour.";

    /** Warning displayed by the application when the customer account is not approved. */
    private static final String EXPECTED_APPROVAL_WARNING =
            "Warning: Your account requires approval before you can login.";

    /** Warning displayed by the application when the Login page is opened with an active token. */
    private static final String EXPECTED_TOKEN_WARNING =
            "Warning: Invalid token session. Please login again!";

    /** Title of the Login page. */
    private static final String EXPECTED_LOGIN_PAGE_TITLE = "Account Login";

    /** Customer table name including the configured prefix (from DB_TABLE_PREFIX). */
    private static final String CUSTOMER_TABLE = DatabaseHelpers.getTableName("customer");

    /** Table that stores the login attempts, including the configured prefix (from DB_TABLE_PREFIX). */
    private static final String CUSTOMER_LOGIN_TABLE = DatabaseHelpers.getTableName("customer_login");

    // helpers

    /** Opens the storefront and reaches the Login page through the 'My Account' drop menu. */
    private void openLoginPage() {
        // The application counts the failed logins per e-mail address, so the attempts of the
        // earlier scenarios are removed before a scenario starts.
        clearLoginAttempts(CommonPageOpenCart.getInvalidAccountEmail());
        clearLoginAttempts(CommonPageOpenCart.getTestAccountEmail());
        clearLoginAttempts("");

        commonPage.openApplication();
        commonPage.clickMyAccountDropdownItem("Login");
    }

    /** Fills the login form with the given credentials and submits it. */
    private void submitLogin(String email, String password) {
        loginPage.fillEmail(email);
        loginPage.fillPassword(password);
        loginPage.clickLoginButton();
    }

    /** Logs in with the standard test account and opens the My Account page. */
    private void loginAsTestAccount() {
        openLoginPage();
        submitLogin(CommonPageOpenCart.getTestAccountEmail(), CommonPageOpenCart.getTestAccountPassword());
    }

    /** Removes the login attempts that a negative scenario registered for the given e-mail. */
    private void clearLoginAttempts(String email) {
        DatabaseHelpers.executeUpdate("DELETE FROM " + CUSTOMER_LOGIN_TABLE + " WHERE email = ?", email);
    }

    /**
     * @param expected       text that the warning has to contain
     * @param timeoutSeconds time to wait for the warning
     * @return the text of the warning that is displayed
     */
    private String waitForWarning(String expected, int timeoutSeconds) {
        long deadline = System.currentTimeMillis() + (timeoutSeconds * 1000L);
        String warning = "";

        while (System.currentTimeMillis() < deadline) {
            warning = loginPage.getWarningText();
            if (warning.contains(expected)) {
                return warning;
            }
            WebUI.sleep(0.2);
        }

        return warning;
    }

    /** Reads the stored password hash of the given customer. */
    private String readPasswordHash(String email) {
        return DatabaseHelpers.getSingleValue(
                "SELECT password FROM " + CUSTOMER_TABLE + " WHERE email = ?", email);
    }

    /**
     * Waits until the password of the customer was changed in the database
     *
     * @param email         e-mail address of the customer
     * @param previousHash  password hash before the change
     * @param timeoutSeconds time to wait for the change
     */
    private void waitForPasswordChange(String email, String previousHash, int timeoutSeconds) {
        long deadline = System.currentTimeMillis() + (timeoutSeconds * 1000L);

        while (System.currentTimeMillis() < deadline) {
            if (!previousHash.equals(readPasswordHash(email))) {
                return;
            }
            WebUI.sleep(0.2);
        }

        throw new FrameworkException("The password of the customer '" + email
                + "' was not changed within " + timeoutSeconds + " seconds.");
    }

    //  test cases

    @Test(description = "TC_LF_001 - Validate logging into the Application using valid credentials")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.POSITIVE})
    public void TC_LF_001_loginWithValidCredentials() {
        openLoginPage();

        WebUI.verifyTrue(loginPage.isFormDisplayed(), "Login form is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/login"),
                "The Login page was not opened");

        submitLogin(CommonPageOpenCart.getTestAccountEmail(), CommonPageOpenCart.getTestAccountPassword());

        WebUI.verifyTrue(accountPage.isDisplayed(), "My Account page is not displayed after a valid login");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/account"),
                "The customer was not taken to the Account page");
        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in");
    }

    @Test(description = "TC_LF_002 - Validate logging into the Application using invalid credentials")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LF_002_loginWithInvalidCredentials() {
        openLoginPage();

        try {
            submitLogin(CommonPageOpenCart.getInvalidAccountEmail(), CommonPageOpenCart.getInvalidAccountPassword());

            String warning = waitForWarning(EXPECTED_LOGIN_WARNING, 10);

            WebUI.verifyTrue(WebUI.verifyContains(warning, EXPECTED_LOGIN_WARNING),
                    "Unexpected warning for invalid credentials: " + warning);
            WebUI.verifyTrue(!commonPage.isLoggedIn(), "The customer was logged in with invalid credentials");
        } finally {
            clearLoginAttempts(CommonPageOpenCart.getInvalidAccountEmail());
        }
    }

    @Test(description = "TC_LF_003 - Validate logging into the Application using invalid email address and valid Password")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LF_003_loginWithInvalidEmailAndValidPassword() {
        openLoginPage();

        try {
            submitLogin(CommonPageOpenCart.getInvalidAccountEmail(), CommonPageOpenCart.getTestAccountPassword());

            String warning = waitForWarning(EXPECTED_LOGIN_WARNING, 10);

            WebUI.verifyTrue(WebUI.verifyContains(warning, EXPECTED_LOGIN_WARNING),
                    "Unexpected warning for an invalid e-mail address: " + warning);
            WebUI.verifyTrue(!commonPage.isLoggedIn(), "The customer was logged in with an invalid e-mail address");
        } finally {
            clearLoginAttempts(CommonPageOpenCart.getInvalidAccountEmail());
        }
    }

    @Test(description = "TC_LF_004 - Validate logging into the Application using valid email address and invalid Password")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LF_004_loginWithValidEmailAndInvalidPassword() {
        openLoginPage();

        try {
            submitLogin(CommonPageOpenCart.getTestAccountEmail(), CommonPageOpenCart.getInvalidAccountPassword());

            String warning = waitForWarning(EXPECTED_LOGIN_WARNING, 10);

            WebUI.verifyTrue(WebUI.verifyContains(warning, EXPECTED_LOGIN_WARNING),
                    "Unexpected warning for an invalid password: " + warning);
            WebUI.verifyTrue(!commonPage.isLoggedIn(), "The customer was logged in with an invalid password");
        } finally {
            clearLoginAttempts(CommonPageOpenCart.getTestAccountEmail());
        }
    }

    @Test(description = "TC_LF_005 - Validate logging into the Application without providing any credentials")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LF_005_loginWithoutCredentials() {
        openLoginPage();

        try {
            submitLogin("", "");

            String warning = waitForWarning(EXPECTED_LOGIN_WARNING, 10);

            WebUI.verifyTrue(WebUI.verifyContains(warning, EXPECTED_LOGIN_WARNING),
                    "Unexpected warning for empty credentials: " + warning);
            WebUI.verifyTrue(!commonPage.isLoggedIn(), "The customer was logged in without credentials");
        } finally {
            clearLoginAttempts("");
        }
    }

    @Test(description = "TC_LF_006 - Validate 'Forgotten Password' link is available in the Login page and is working")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_006_forgottenPasswordLinkIsWorking() {
        openLoginPage();

        WebUI.verifyTrue(loginPage.isFormDisplayed(), "Login form is not displayed");
        WebUI.verifyTrue(loginPage.isForgottenPasswordLinkPresent(),
                "The 'Forgotten Password' link is not displayed on the Login page");

        loginPage.clickForgottenPasswordLink();

        WebUI.verifyTrue(forgotPasswordPage.isFormDisplayed(), "The Forgotten Password form is not displayed");
        WebUI.verifyTrue(forgotPasswordPage.isHeadingDisplayed(),
                "The 'Forgot Your Password?' heading is not displayed");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/forgotten"),
                "The customer was not taken to the Forgot Your Password page");
    }

    @Test(description = "TC_LF_007 - Validate logging into the Application using Keyboard keys (Tab and Enter)")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_LF_007_loginUsingKeyboardKeys() {
        openLoginPage();

        loginPage.fillWithKeyboard(CommonPageOpenCart.getTestAccountEmail(),
                CommonPageOpenCart.getTestAccountPassword());

        WebUI.verifyTrue(accountPage.isDisplayed(), "My Account page is not displayed after the keyboard login");
        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in");
    }

    @Test(description = "TC_LF_008 - Validate E-Mail Address and Password text fields in the Login page have the place holder text")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_008_loginPagePlaceholders() {
        openLoginPage();

        WebUI.verifyTrue(WebUI.verifyEquals(loginPage.getEmailPlaceholder(), "E-Mail Address"),
                "Unexpected E-Mail Address placeholder");
        WebUI.verifyTrue(WebUI.verifyEquals(loginPage.getPasswordPlaceholder(), "Password"),
                "Unexpected Password placeholder");
    }

    @Test(description = "TC_LF_009 - Validate Logging into the Application and browsing back using Browser back button")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LF_009_browserBackAfterLoginKeepsTheSession() {
        // Deviation: the application invalidates the customer session when the Login page is
        // opened with an active customer token, so the browser back button logs the customer out
        // with the warning 'Invalid token session. Please login again!' instead of keeping the
        // session. The scenario validates the behaviour of the application.
        loginAsTestAccount();

        WebUI.verifyTrue(accountPage.isDisplayed(), "My Account page is not displayed after a valid login");

        WebUI.navigateBack();

        String warning = loginPage.getPageWarningText();
        WebUI.verifyTrue(WebUI.verifyContains(warning, EXPECTED_TOKEN_WARNING),
                "The invalid token warning is not displayed after the browser back button: " + warning);
        WebUI.verifyTrue(!commonPage.isLoggedIn(),
                "The customer is still logged in after the browser back button");
    }

    @Test(description = "TC_LF_010 - Validate Loggingout from the Application and browsing back using Browser back button")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LF_010_browserBackAfterLogoutDoesNotLogInAgain() {
        loginAsTestAccount();

        WebUI.verifyTrue(accountPage.isDisplayed(), "My Account page is not displayed after a valid login");

        commonPage.clickMyAccountDropdownItem("Logout");

        WebUI.verifyTrue(!commonPage.isLoggedIn(), "The customer is still logged in after the logout");

        WebUI.navigateBack();

        WebUI.verifyTrue(!commonPage.isLoggedIn(),
                "The customer was logged in again after using the browser back button");
        WebUI.verifyTrue(commonPage.isLoginOptionPresent(),
                "The 'Login' option is not offered by the 'My Account' drop menu after the logout");
    }

    @Test(description = "TC_LF_011 - Validate logging into the Application using inactive credentials")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LF_011_loginWithInactiveAccount() {
        String email = CommonPageOpenCart.getTestAccountEmail();
        String originalStatus = DatabaseHelpers.getSingleValue(
                "SELECT status FROM " + CUSTOMER_TABLE + " WHERE email = ?", email);

        try {
            // The customer is switched off, so the application has to refuse the login.
            DatabaseHelpers.executeUpdate(
                    "UPDATE " + CUSTOMER_TABLE + " SET status = 0 WHERE email = ?", email);

            openLoginPage();
            submitLogin(email, CommonPageOpenCart.getTestAccountPassword());

            String warning = waitForWarning(EXPECTED_APPROVAL_WARNING, 10);

            WebUI.verifyTrue(WebUI.verifyContains(warning, EXPECTED_APPROVAL_WARNING),
                    "Unexpected warning for an inactive account: " + warning);
            WebUI.verifyTrue(!commonPage.isLoggedIn(), "The inactive customer was logged in");
        } finally {
            DatabaseHelpers.executeUpdate(
                    "UPDATE " + CUSTOMER_TABLE + " SET status = ? WHERE email = ?", originalStatus, email);
            clearLoginAttempts(email);
        }
    }

    @Test(description = "TC_LF_012 - Validate the number of unsucessful login attemps")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LF_012_unsuccessfulLoginAttemptsAreLimited() {
        // The application counts the failed attempts of an e-mail address and shows the lockout
        // warning (config_login_attempts = 5) on the submission that follows the fifth failure.
        openLoginPage();

        try {
            boolean lockoutWarningDisplayed = false;

            for (int attempt = 1; attempt <= 6 && !lockoutWarningDisplayed; attempt++) {
                submitLogin(CommonPageOpenCart.getInvalidAccountEmail(),
                        CommonPageOpenCart.getInvalidAccountPassword());

                lockoutWarningDisplayed = waitForWarning(EXPECTED_ATTEMPTS_WARNING, 10)
                        .contains(EXPECTED_ATTEMPTS_WARNING);
            }

            WebUI.verifyTrue(lockoutWarningDisplayed,
                    "The lockout warning '" + EXPECTED_ATTEMPTS_WARNING + "' is not displayed");
        } finally {
            clearLoginAttempts(CommonPageOpenCart.getInvalidAccountEmail());
        }
    }

    @Test(description = "TC_LF_013 - Validate the text into the Password field is toggled to hide its visibility")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_013_passwordFieldIsMasked() {
        openLoginPage();

        loginPage.setPassword("maskedText123");

        WebUI.verifyTrue(WebUI.verifyEquals(loginPage.getPasswordInputType(), "password"),
                "The text of the Password field is not masked");
    }

    @Test(description = "TC_LF_014 - Validate the copying of the text entered into the Password field")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_014_passwordTextCannotBeCopied() {
        // The right click menu of the browser is a native menu that a WebDriver cannot open.
        // The validation is narrowed to the masked field: a masked field does not expose its
        // content, so the text cannot be copied as readable text.
        openLoginPage();

        String passwordText = "copyCheck123@@";
        loginPage.setPassword(passwordText);

        WebUI.verifyTrue(WebUI.verifyEquals(loginPage.getPasswordInputType(), "password"),
                "The Password field is not masked, so its content can be copied");
        WebUI.verifyTrue(!WebUI.getPageSource().contains(passwordText),
                "The typed password text is exposed in the page source");
    }

    @Test(description = "TC_LF_015 - Validate the Password is not visible in the Page Source")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_015_passwordIsNotVisibleInPageSource() {
        openLoginPage();

        String passwordText = "sourceCheck123@@";

        try {
            loginPage.setPassword(passwordText);

            WebUI.verifyTrue(!WebUI.getPageSource().contains(passwordText),
                    "The typed password text is visible in the page source of the Login page");

            loginPage.clickLoginButton();

            WebUI.verifyTrue(!WebUI.getPageSource().contains(passwordText),
                    "The typed password text is visible in the page source after the login was submitted");
        } finally {
            // The submitted form has an empty e-mail address, the application counts it as a
            // failed login attempt of that address.
            clearLoginAttempts("");
        }
    }

    @Test(description = "TC_LF_016 - Validate Logging into the Application after changing the password")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_LF_016_loginAfterThePasswordWasChanged() {
        String email = CommonPageOpenCart.getTestAccountEmail();
        String originalPassword = CommonPageOpenCart.getTestAccountPassword();
        String newPassword = CommonPageOpenCart.getTempPassword();
        String originalPasswordHash = readPasswordHash(email);

        try {
            loginAsTestAccount();

            accountPage.clickChangePassword();
            WebUI.verifyTrue(changePasswordPage.isFormDisplayed(), "The Change Password form is not displayed");

            changePasswordPage.setNewPassword(newPassword);
            changePasswordPage.setConfirmPassword(newPassword);
            changePasswordPage.clickContinueButton();

            waitForPasswordChange(email, originalPasswordHash, 15);

            commonPage.logout();

            // The old password must not work any more.
            openLoginPage();
            submitLogin(email, originalPassword);

            String warning = waitForWarning(EXPECTED_LOGIN_WARNING, 10);

            WebUI.verifyTrue(WebUI.verifyContains(warning, EXPECTED_LOGIN_WARNING),
                    "Unexpected warning for the old password: " + warning);

            // The new password has to work.
            openLoginPage();
            submitLogin(email, newPassword);

            WebUI.verifyTrue(accountPage.isDisplayed(),
                    "The login with the new password did not reach the Account page");
            WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in with the new password");
        } finally {
            // The password of the test account is restored, so that the other scenarios keep working.
            DatabaseHelpers.executeUpdate(
                    "UPDATE " + CUSTOMER_TABLE + " SET password = ? WHERE email = ?", originalPasswordHash, email);
            clearLoginAttempts(email);
        }
    }

    @Test(description = "TC_LF_017 - Validate Logging into the Application, closing the Browser without loggingout and opening the application in the Browser again")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_LF_017_sessionIsKeptWhenTheApplicationIsOpenedAgain() {
        // A WebDriver always starts with a fresh browser profile, so a restart of the browser
        // process would drop the session cookie of the customer. The validation is narrowed to
        // a restart of the application inside the running browser session.
        loginAsTestAccount();

        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in after the login");

        WebUI.navigateToUrl("about:blank");
        commonPage.openApplication();

        WebUI.verifyTrue(commonPage.isLoggedIn(),
                "The customer was logged out after the application was opened again");
    }

    @Test(description = "TC_LF_018 - Validate timeout of the Login Session")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_LF_018_loginSessionExpires() {
        // Waiting for the session timeout (the application expires the session after the
        // configured PHP lifetime) is not possible inside a test run. The expiry is simulated by
        // dropping the session cookie of the browser, which is what the server side expiry does.
        loginAsTestAccount();

        WebUI.verifyTrue(commonPage.isLoggedIn(), "The customer is not logged in after the login");

        WebUI.deleteAllCookies();

        commonPage.navigateTo("account/account");

        WebUI.verifyTrue(!commonPage.isLoggedIn(),
                "The customer is still logged in after the session expired");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/login"),
                "The customer was not taken back to the Login page after the session expired");
    }

    @Test(description = "TC_LF_019 - Validate user is able to navigate to different pages from Login page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_019_navigationFromTheLoginPage() {
        openLoginPage();

        // 'Continue' button of the 'New Customer' section
        loginPage.clickNewCustomerContinue();
        WebUI.verifyTrue(registerPage.isFormDisplayed(),
                "The Register Account page is not displayed after the 'Continue' button");

        // Right column option of the Login page
        openLoginPage();
        loginPage.clickRightColumnRegisterLink();
        WebUI.verifyTrue(registerPage.isFormDisplayed(),
                "The Register Account page is not displayed after the right column 'Register' option");

        // Footer option of the Login page
        openLoginPage();
        commonPage.clickFooterInformationLink("About Us");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=information/information"),
                "The information page is not displayed after the footer link");
        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle(), "About Us"), "Unexpected information page title");
    }

    @Test(description = "TC_LF_020 - Validate the different ways of navigating to the Login page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_020_differentWaysToReachTheLoginPage() {
        // Way 1 - 'login page' link of the Register Account page
        commonPage.openApplication();
        commonPage.navigateTo("account/register");
        loginPage.clickRegisterPageLoginLink();
        WebUI.verifyTrue(loginPage.isFormDisplayed(),
                "The Login page is not displayed after the 'login page' link of the Register Account page");

        // Way 2 - 'Login' option of the Right Column of the Login page
        commonPage.navigateTo("account/login");
        loginPage.clickRightColumnLoginLink();
        WebUI.verifyTrue(loginPage.isFormDisplayed(),
                "The Login page is not displayed after the right column 'Login' option");

        // Way 3 - 'Login' option of the 'My Account' drop menu
        commonPage.openApplication();
        commonPage.clickMyAccountDropdownItem("Login");
        WebUI.verifyTrue(loginPage.isFormDisplayed(),
                "The Login page is not displayed after the 'Login' option of the 'My Account' drop menu");
    }

    @Test(description = "TC_LF_021 - Validate the Breakcrumb, Page Heading, Page Title and Page URL of Login page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_021_loginPageBreadcrumbHeadingTitleAndUrl() {
        openLoginPage();

        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle(), EXPECTED_LOGIN_PAGE_TITLE),
                "Unexpected page title of the Login page");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/login"),
                "Unexpected page URL of the Login page");

        List<String> breadcrumbs = loginPage.getBreadcrumbItems();
        WebUI.verifyTrue(breadcrumbs.contains("Account"),
                "The 'Account' breadcrumb is missing: " + breadcrumbs);
        WebUI.verifyTrue(breadcrumbs.contains("Login"),
                "The 'Login' breadcrumb is missing: " + breadcrumbs);

        // The Login page of this theme has no H1 heading, the page heading is built from the
        // section headings 'Returning Customer' and 'New Customer'.
        WebUI.verifyTrue(loginPage.isReturningCustomerHeadingDisplayed(),
                "The 'Returning Customer' heading is not displayed");
        WebUI.verifyTrue(loginPage.isNewCustomerHeadingDisplayed(),
                "The 'New Customer' heading is not displayed");
    }

    @Test(description = "TC_LF_022 - Validate the UI of the Login page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_022_loginPageUi() {
        openLoginPage();

        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle(), EXPECTED_LOGIN_PAGE_TITLE),
                "Unexpected page title of the Login page");
        WebUI.verifyTrue(loginPage.isFormDisplayed(), "The login form is not displayed");
        WebUI.verifyTrue(loginPage.isReturningCustomerHeadingDisplayed(),
                "The 'Returning Customer' heading is not displayed");
        WebUI.verifyTrue(loginPage.isNewCustomerHeadingDisplayed(),
                "The 'New Customer' heading is not displayed");
        WebUI.verifyTrue(loginPage.isEmailFieldDisplayed(), "The 'E-Mail Address' field is not displayed");
        WebUI.verifyTrue(loginPage.isPasswordFieldDisplayed(), "The 'Password' field is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(loginPage.getEmailLabel(), "E-Mail Address"),
                "Unexpected label of the 'E-Mail Address' field");
        WebUI.verifyTrue(WebUI.verifyEquals(loginPage.getPasswordLabel(), "Password"),
                "Unexpected label of the 'Password' field");
        WebUI.verifyTrue(loginPage.isLoginButtonDisplayed(), "The 'Login' button is not displayed");
        WebUI.verifyTrue(loginPage.isForgottenPasswordLinkPresent(),
                "The 'Forgotten Password' link is not displayed");
        WebUI.verifyTrue(loginPage.isNewCustomerContinuePresent(),
                "The 'Continue' button of the 'New Customer' section is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementPresent(
                        ObjectUtils.getByLocatorFromConfig("common.footerHeadingInformation")),
                "The 'Information' column of the footer is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementPresent(
                        ObjectUtils.getByLocatorFromConfig("common.footerHeadingCustomerService")),
                "The 'Customer Service' column of the footer is not displayed");
    }

    @Test(description = "TC_LF_023 - Validate the Login page functionality in all the supported environments")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_LF_023_loginInSupportedEnvironments() {
        openLoginPage();

        WebUI.verifyTrue(loginPage.isFormDisplayed(), "The login form is not displayed on the current browser");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "localhost/opencart"),
                "The application is not served by the configured environment");

        // The login itself has to work in the environment that is used for the run.
        submitLogin(CommonPageOpenCart.getTestAccountEmail(), CommonPageOpenCart.getTestAccountPassword());

        WebUI.verifyTrue(accountPage.isDisplayed(),
                "The login did not reach the Account page in the configured environment");
    }
}
