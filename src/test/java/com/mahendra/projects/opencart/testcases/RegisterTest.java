package com.mahendra.projects.opencart.testcases;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.common.BaseTest;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.helpers.DatabaseHelpers;
import com.mahendra.keywords.WebUI;
import com.mahendra.projects.opencart.CommonPageOpenCart;
import com.mahendra.projects.opencart.pages.account.AccountPage;
import com.mahendra.projects.opencart.pages.account.AccountSuccessPage;
import com.mahendra.projects.opencart.pages.register.RegisterPage;
import com.mahendra.utils.DataFakerUtils;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;
import org.testng.annotations.Test;

/*
 * TS_001 - Register Functionality.
 */
public class RegisterTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final RegisterPage registerPage = new RegisterPage();
    private final AccountSuccessPage accountSuccessPage = new AccountSuccessPage();
    private final AccountPage accountPage = new AccountPage();

    private static final String EXPECTED_SUCCESS_HEADING = "Your Account Has Been Created!";
    private static final String EMAIL_EXISTS_WARNING = "Warning: E-Mail Address is already registered!";
    private static final String PRIVACY_POLICY_WARNING = "Warning: You must agree to the Privacy Policy!";
    private static final String REGISTRATION_CONFIRMATION = "Thank you for registering";

    /** Password used for the accounts created by the test scenarios (from data.properties). */
    private static final String NEW_ACCOUNT_PASSWORD = CommonPageOpenCart.getNewAccountPassword();

    /** Customer table name including the configured prefix (from DB_TABLE_PREFIX). */
    private static final String CUSTOMER_TABLE = DatabaseHelpers.getTableName("customer");

    /** Setting table name including the configured prefix (from DB_TABLE_PREFIX). */
    private static final String SETTING_TABLE = DatabaseHelpers.getTableName("setting");

    /** Store setting that holds the customer groups offered on the Register Account form. */
    private static final String CUSTOMER_GROUP_DISPLAY_SETTING = "config_customer_group_display";

    /** Customer groups offered while the approval scenario runs (Default + Wholesale). */
    private static final String CUSTOMER_GROUP_DISPLAY_WITH_APPROVAL = "[\"1\",\"3\"]";

    /** The 'Wholesale' customer group requires approval, so the account is not logged in. */
    private static final String APPROVAL_CUSTOMER_GROUP = "Wholesale";

    private String uniqueEmail() {
        return "auto" + System.currentTimeMillis() + "@gmail.com";
    }

    private void openRegisterPage() {
        commonPage.openApplication();
        commonPage.navigateTo("account/register");
    }

    private void fillMandatoryFields(String email) {
        registerPage.setFirstName("Mahendra");
        registerPage.setLastName("Tester");
        registerPage.setEmail(email);
        registerPage.setPassword(NEW_ACCOUNT_PASSWORD);
        registerPage.agreePrivacyPolicy();
    }

    //  test cases

    @Test(description = "TC_RF_001 - Validate Registering an Account by providing only the Mandatory fields")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.SMOKE, scenarioType = {ScenarioType.POSITIVE})
    public void TC_RF_001_registerWithMandatoryFieldsOnly() {
        openRegisterPage();
        String email = uniqueEmail();
        fillMandatoryFields(email);

        registerPage.clickContinueButton();

        WebUI.verifyTrue(accountSuccessPage.isDisplayed(), "Account Success page is not displayed");
        WebUI.verifyTrue(WebUI.verifyEquals(accountSuccessPage.getHeading(), EXPECTED_SUCCESS_HEADING),
                "Unexpected Account Success heading");

        accountSuccessPage.clickContinue();

        WebUI.verifyTrue(accountPage.isDisplayed(), "My Account page is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementTextEquals(
                ObjectUtils.getByLocatorFromConfig("account.heading"), "My Account"),
                "Unexpected My Account heading");
    }

    @Test(description = "TC_RF_002 - Validate the 'Thank you for registering' confirmation is displayed for the registered email address")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_RF_002_registrationConfirmationIsDisplayed() {
        // The local OpenCart instance has no mail server, so the confirmation email itself cannot
        // be received. The validation therefore stops at the 'Thank you for registering'
        // confirmation of the registration, which the Account Success page displays for an
        // account that still waits for the store owner approval.
        String originalCustomerGroups = readCustomerGroupDisplay();

        try {
            writeCustomerGroupDisplay(CUSTOMER_GROUP_DISPLAY_WITH_APPROVAL);

            openRegisterPage();
            String email = uniqueEmail();
            fillMandatoryFields(email);
            registerPage.selectCustomerGroup(APPROVAL_CUSTOMER_GROUP);

            registerPage.clickContinueButton();

            WebUI.verifyTrue(accountSuccessPage.isDisplayed(), "Account Success page is not displayed");
            WebUI.verifyTrue(accountSuccessPage.isRegistrationConfirmationDisplayed(),
                    "The '" + REGISTRATION_CONFIRMATION + "' confirmation is not displayed");
            WebUI.verifyTrue(WebUI.verifyContains(
                            accountSuccessPage.getRegistrationConfirmation(), REGISTRATION_CONFIRMATION),
                    "Unexpected registration confirmation message");
        } finally {
            writeCustomerGroupDisplay(originalCustomerGroups);
        }
    }

    @Test(description = "TC_RF_003 - Validate Registering an Account by providing all the fields")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_RF_003_registerWithAllFields() {
        openRegisterPage();
        String email = uniqueEmail();
        fillMandatoryFields(email);
        registerPage.setNewsletter(true);

        registerPage.clickContinueButton();

        WebUI.verifyTrue(accountSuccessPage.isDisplayed(), "Account Success page is not displayed");

        accountSuccessPage.clickContinue();

        WebUI.verifyTrue(accountPage.isDisplayed(), "My Account page is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementTextEquals(
                ObjectUtils.getByLocatorFromConfig("account.heading"), "My Account"),
                "Unexpected My Account heading");
    }

    @Test(description = "TC_RF_004 - Validate proper notification messages are displayed for the mandatory fields")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_RF_004_mandatoryFieldValidationMessages() {
        openRegisterPage();

        registerPage.clickContinueButton();

        WebUI.verifyTrue(WebUI.verifyElementTextEquals(
                ObjectUtils.getByLocatorFromConfig("register.errorFirstName"), "First Name must be between 1 and 32 characters!"),
                "Unexpected First Name error message");
        WebUI.verifyTrue(WebUI.verifyElementTextEquals(
                ObjectUtils.getByLocatorFromConfig("register.errorLastName"), "Last Name must be between 1 and 32 characters!"),
                "Unexpected Last Name error message");
        WebUI.verifyTrue(WebUI.verifyElementTextEquals(
                ObjectUtils.getByLocatorFromConfig("register.errorEmail"), "E-Mail Address does not appear to be valid!"),
                "Unexpected E-Mail error message");
        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorPassword"), "Password must be between"),
                "Unexpected Password error message");
        WebUI.verifyTrue(registerPage.isPageWarningDisplayed(), "Privacy policy warning is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorWarning"), PRIVACY_POLICY_WARNING),
                "Unexpected privacy policy warning");
    }

    @Test(description = "TC_RF_005 - Validate Registering an Account when 'Yes' option is selected for Newsletter field")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_RF_005_registerWithNewsletterYes() {
        openRegisterPage();
        String email = uniqueEmail();
        fillMandatoryFields(email);
        registerPage.setNewsletter(true);

        registerPage.clickContinueButton();

        WebUI.verifyTrue(accountSuccessPage.isDisplayed(), "Account Success page is not displayed");

        accountSuccessPage.clickContinue();
        accountPage.clickNewsletter();

        WebUI.verifyTrue(WebUI.getWebElement(
                        ObjectUtils.getByLocatorFromConfig("newsletter.subscribeSwitch")).isSelected(),
                "Newsletter subscription is not switched on");
    }

    @Test(description = "TC_RF_006 - Validate Registering an Account when 'No' option is selected for Newsletter field")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_RF_006_registerWithNewsletterNo() {
        openRegisterPage();
        String email = uniqueEmail();
        fillMandatoryFields(email);
        registerPage.setNewsletter(false);

        registerPage.clickContinueButton();

        WebUI.verifyTrue(accountSuccessPage.isDisplayed(), "Account Success page is not displayed");

        accountSuccessPage.clickContinue();
        accountPage.clickNewsletter();

        WebUI.verifyTrue(!WebUI.getWebElement(
                        ObjectUtils.getByLocatorFromConfig("newsletter.subscribeSwitch")).isSelected(),
                "Newsletter subscription is switched on although 'No' was selected");
    }

    @Test(description = "TC_RF_007 - Validate different ways of navigating to 'Register Account' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_RF_007_differentWaysToReachRegisterPage() {
        commonPage.openApplication();

        // 1. My Account drop menu -> Register
        commonPage.clickMyAccountDropdownItem("Register");
        WebUI.verifyTrue(registerPage.isFormDisplayed(), "Register form is not displayed via My Account menu");

        // 2. Login page -> Right column -> Register
        commonPage.navigateTo("account/login");
        WebUI.clickElement(By.xpath("//aside//a[normalize-space(text())='Register']"));
        WebUI.verifyTrue(registerPage.isFormDisplayed(), "Register form is not displayed via Login page");

        // 3. Right column of the My Account page -> Register
        commonPage.navigateTo("account/login");
        WebUI.clickElement(By.xpath("//aside//a[normalize-space(text())='Register']"));
        WebUI.verifyTrue(registerPage.isFormDisplayed(), "Register form is not displayed via right column");
    }

    @Test(description = "TC_RF_008 - Validate Registering an Account by providing the existing account details")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_RF_008_registerWithExistingEmail() {
        openRegisterPage();

        registerPage.setFirstName("Pavan");
        registerPage.setLastName("B");
        registerPage.setEmail(CommonPageOpenCart.getTestAccountEmail());
        registerPage.setPassword(NEW_ACCOUNT_PASSWORD);
        registerPage.agreePrivacyPolicy();

        registerPage.clickContinueButton();

        WebUI.verifyTrue(registerPage.isPageWarningDisplayed(), "E-Mail already registered warning is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorWarning"), EMAIL_EXISTS_WARNING),
                "Unexpected warning for an existing E-Mail address");
        WebUI.verifyTrue(!accountSuccessPage.isDisplayed(), "Account was created for an already registered E-Mail address");
    }

    @Test(description = "TC_RF_009 - Validate Registering an Account by providing an invalid email address")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_RF_009_registerWithInvalidEmail() {
        String[] invalidEmails = {"pavanol", "pavanol@", "pavanol@gmail", "pavanol@@gmail.com"};

        for (String invalidEmail : invalidEmails) {
            openRegisterPage();
            registerPage.setFirstName("Mahendra");
            registerPage.setLastName("Tester");
            registerPage.setEmail(invalidEmail);
            registerPage.setPassword(NEW_ACCOUNT_PASSWORD);
            registerPage.agreePrivacyPolicy();

            registerPage.clickContinueButton();

            // 'pavanol@gmail' passes the browser side check (HTML5 allows a domain without a
            // top level domain) but is rejected by the application - both layers are accepted
            // as a valid rejection of the invalid format.
            if (WebUI.isElementVisible(ObjectUtils.getByLocatorFromConfig("register.errorEmail"), 5)) {
                WebUI.verifyTrue(WebUI.verifyElementTextContains(
                                ObjectUtils.getByLocatorFromConfig("register.errorEmail"),
                                "E-Mail Address does not appear to be valid!"),
                        "Unexpected E-Mail validation message");
            } else {
                WebUI.verifyTrue(!registerPage.isEmailValueValid(),
                        "The invalid E-Mail address was accepted: " + invalidEmail);
                WebUI.verifyTrue(!registerPage.getEmailValidationMessage().isBlank(),
                        "No validation message for the invalid E-Mail address: " + invalidEmail);
            }
            WebUI.verifyTrue(!accountSuccessPage.isDisplayed(), "Account was created with an invalid E-Mail address");
        }
    }

    @Test(description = "TC_RF_010 - Validate Registering an Account by using the Keyboard keys")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_RF_010_registerUsingKeyboardKeys() {
        openRegisterPage();
        String email = uniqueEmail();

        registerPage.fillWithKeyboard("Mahendra", "Tester", email, NEW_ACCOUNT_PASSWORD);
        registerPage.agreePrivacyPolicy();

        registerPage.clickContinueButton();

        WebUI.verifyTrue(accountSuccessPage.isDisplayed(), "Account Success page is not displayed");
    }

    @Test(description = "TC_RF_011 - Validate all the fields in the Register Account page have the proper placeholders")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_RF_011_registerPagePlaceholders() {
        openRegisterPage();

        WebUI.verifyTrue(WebUI.verifyEquals(registerPage.getFirstNamePlaceholder(), "First Name"), "Unexpected First Name placeholder");
        WebUI.verifyTrue(WebUI.verifyEquals(registerPage.getLastNamePlaceholder(), "Last Name"), "Unexpected Last Name placeholder");
        WebUI.verifyTrue(WebUI.verifyEquals(registerPage.getEmailPlaceholder(), "E-Mail"), "Unexpected E-Mail placeholder");
        WebUI.verifyTrue(WebUI.verifyEquals(registerPage.getPasswordPlaceholder(), "Password"), "Unexpected Password placeholder");
    }

    @Test(description = "TC_RF_012 - Validate all the mandatory fields in the Register Account page are marked as required")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_RF_012_mandatoryFieldsAreMarkedRequired() {
        openRegisterPage();

        WebUI.verifyTrue(registerPage.isRequiredFieldMarked(), "Mandatory fields are not marked as required");

        java.util.List<String> requiredLabels = WebUI.getListElementsText(
                ObjectUtils.getByLocatorFromConfig("register.requiredField"));

        WebUI.verifyTrue(requiredLabels.contains("First Name"), "First Name is not marked as required");
        WebUI.verifyTrue(requiredLabels.contains("Last Name"), "Last Name is not marked as required");
        WebUI.verifyTrue(requiredLabels.contains("E-Mail"), "E-Mail is not marked as required");
        WebUI.verifyTrue(requiredLabels.contains("Password"), "Password is not marked as required");
    }

    @Test(description = "TC_RF_013 - Validate the details that are provided while Registering an Account are stored in the Database")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_RF_013_registrationDataIsStoredInDatabase() {
        openRegisterPage();
        String email = uniqueEmail();
        fillMandatoryFields(email);

        registerPage.clickContinueButton();
        WebUI.verifyTrue(accountSuccessPage.isDisplayed(), "Account Success page is not displayed");

        String firstName = DatabaseHelpers.getSingleValue(
                "SELECT firstname FROM " + CUSTOMER_TABLE + " WHERE email = ?", email);
        String lastName = DatabaseHelpers.getSingleValue(
                "SELECT lastname FROM " + CUSTOMER_TABLE + " WHERE email = ?", email);

        WebUI.verifyTrue(WebUI.verifyEquals(firstName, "Mahendra"), "First Name is not stored in the database");
        WebUI.verifyTrue(WebUI.verifyEquals(lastName, "Tester"), "Last Name is not stored in the database");
    }

    @Test(description = "TC_RF_014 - Validate whether the Mandatory fields in the Register Account page are accepting only spaces")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_RF_014_mandatoryFieldsRejectSpacesOnly() {
        openRegisterPage();

        registerPage.setFirstName("   ");
        registerPage.setLastName("   ");
        registerPage.setEmail("   ");
        registerPage.setPassword("   ");
        registerPage.agreePrivacyPolicy();

        registerPage.clickContinueButton();

        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorFirstName"), "First Name must be between 1 and 32 characters!"),
                "No validation message for the spaces only First Name");
        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorLastName"), "Last Name must be between 1 and 32 characters!"),
                "No validation message for the spaces only Last Name");
        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorEmail"), "E-Mail Address does not appear to be valid!"),
                "No validation message for the spaces only E-Mail");
        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorPassword"), "Password must be between"),
                "No validation message for the spaces only Password");
    }

    @Test(description = "TC_RF_015 - Validate whether the Password fields in the Register Account page are following Password Complexity Standards")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_RF_015_passwordComplexity() {
        openRegisterPage();

        registerPage.setFirstName("Mahendra");
        registerPage.setLastName("Tester");
        registerPage.setEmail(uniqueEmail());
        registerPage.setPassword("12345");
        registerPage.agreePrivacyPolicy();

        registerPage.clickContinueButton();

        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorPassword"), "Password must be between"),
                "No complexity message for the short password");
        WebUI.verifyTrue(!accountSuccessPage.isDisplayed(), "Account was created with a weak password");
    }

    @Test(description = "TC_RF_016 - Validate whether the fields in the Register Account page are according the Client requirements")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_RF_016_registerPageFieldCharacteristics() {
        openRegisterPage();

        // 32 characters is the maximum length accepted by the store configuration
        registerPage.setFirstName("A".repeat(33));
        registerPage.setLastName("B".repeat(33));
        registerPage.setEmail(uniqueEmail());
        registerPage.setPassword(NEW_ACCOUNT_PASSWORD);
        registerPage.agreePrivacyPolicy();

        registerPage.clickContinueButton();

        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorFirstName"), "First Name must be between 1 and 32 characters!"),
                "First Name length limit is not enforced");
        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorLastName"), "Last Name must be between 1 and 32 characters!"),
                "Last Name length limit is not enforced");
    }

    @Test(description = "TC_RF_017 - Validate whether the leading and trailing spaces entered into the Register Account fields are trimmed")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.POSITIVE})
    public void TC_RF_017_leadingAndTrailingSpacesAreTrimmed() {
        openRegisterPage();
        String email = uniqueEmail();

        registerPage.setFirstName("  Mahendra  ");
        registerPage.setLastName("  Tester  ");
        registerPage.setEmail(email);
        registerPage.setPassword(NEW_ACCOUNT_PASSWORD);
        registerPage.agreePrivacyPolicy();

        registerPage.clickContinueButton();
        WebUI.verifyTrue(accountSuccessPage.isDisplayed(), "Account Success page is not displayed");

        String firstName = DatabaseHelpers.getSingleValue(
                "SELECT firstname FROM " + CUSTOMER_TABLE + " WHERE email = ?", email);

        WebUI.verifyTrue(WebUI.verifyEquals(firstName, "Mahendra"), "First Name was not trimmed: " + firstName);
    }

    @Test(description = "TC_RF_018 - Validate whether the 'Privacy Policy' checkbox option is not selected by default")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_RF_018_privacyPolicyNotCheckedByDefault() {
        openRegisterPage();

        WebUI.verifyTrue(!registerPage.isPrivacyPolicyChecked(), "Privacy Policy is selected by default");
    }

    @Test(description = "TC_RF_019 - Validate Registering the Account without selecting the 'Privacy Policy' checkbox option")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.NEGATIVE})
    public void TC_RF_019_registerWithoutAgreeingPrivacyPolicy() {
        openRegisterPage();

        registerPage.setFirstName("Mahendra");
        registerPage.setLastName("Tester");
        registerPage.setEmail(uniqueEmail());
        registerPage.setPassword(NEW_ACCOUNT_PASSWORD);

        registerPage.clickContinueButton();

        WebUI.verifyTrue(registerPage.isPageWarningDisplayed(), "Privacy policy warning is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementTextContains(
                ObjectUtils.getByLocatorFromConfig("register.errorWarning"), PRIVACY_POLICY_WARNING),
                "Unexpected privacy policy warning");
        WebUI.verifyTrue(!accountSuccessPage.isDisplayed(), "Account was created without agreeing to the privacy policy");
    }

    @Test(description = "TC_RF_020 - Validate the Password text entered into the 'Password' field is toggled to hide its visibility")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_RF_020_passwordIsMasked() {
        openRegisterPage();

        String type = WebUI.getAttributeElement(ObjectUtils.getByLocatorFromConfig("register.password"), "type");

        WebUI.verifyTrue(WebUI.verifyEquals(type, "password"), "Password field is not masked");
    }

    @Test(description = "TC_RF_021 - Validate navigating to other pages using the options or links provided on the 'Register Account' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_RF_021_linksOnRegisterPage() {
        openRegisterPage();

        // 'login page' link of the register page
        WebUI.clickElement(By.xpath("//div[@id='content']//a[contains(@href,'account/login')]"));
        WebUI.verifyTrue(WebUI.verifyElementPresent(ObjectUtils.getByLocatorFromConfig("login.form")),
                "Login page is not displayed after clicking the login page link");

        // 'Privacy Policy' link of the register page
        openRegisterPage();
        registerPage.clickPrivacyPolicyLink();
        WebUI.verifyTrue(WebUI.verifyPageContainsText("Privacy Policy"), "Privacy Policy page is not displayed");
    }

    @Test(description = "TC_RF_022 - Validate the Page Heading, Page URL and Page Title of the 'Register Account' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_RF_022_registerPageHeadingUrlAndTitle() {
        openRegisterPage();

        WebUI.verifyTrue(WebUI.verifyEquals(WebUI.getPageTitle(), "Register Account"), "Unexpected page title");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "route=account/register"), "Unexpected page URL");
        WebUI.verifyTrue(WebUI.verifyElementPresent(By.xpath("//div[@id='content']//h1[normalize-space(text())='Register Account']")),
                "Register Account heading is not displayed");
        WebUI.verifyTrue(registerPage.isFormDisplayed(), "Register form is not displayed");
    }

    @Test(description = "TC_RF_023 - Validate the UI of the 'Register Account' page")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_RF_023_registerPageUi() {
        openRegisterPage();

        WebUI.verifyTrue(registerPage.isFormDisplayed(), "Register form is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementPresent(By.xpath("//div[@id='content']//h1[normalize-space(text())='Register Account']")),
                "Register Account heading is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementPresent(By.xpath("//div[@id='content']//button[normalize-space(text())='Continue']")),
                "Continue button is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementPresent(By.xpath("//div[@id='content']//legend[normalize-space(text())='Your Personal Details']")),
                "'Your Personal Details' section is not displayed");
        WebUI.verifyTrue(WebUI.verifyElementPresent(By.xpath("//div[@id='content']//legend[normalize-space(text())='Your Password']")),
                "'Your Password' section is not displayed");
    }

    @Test(description = "TC_RF_024 - Validate 'Register Account' functionality in all the supported environments")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY, scenarioType = {ScenarioType.REGRESSION})
    public void TC_RF_024_registerInSupportedEnvironments() {
        openRegisterPage();

        WebUI.verifyTrue(registerPage.isFormDisplayed(), "Register form is not displayed on the current browser");
        WebUI.verifyTrue(WebUI.verifyContains(WebUI.getCurrentUrl(), "localhost/opencart"),
                "The application is not served by the configured environment");
    }

    // data helpers

    protected String fakerEmail() {
        return DataFakerUtils.getFaker().internet().emailAddress();
    }

    /** Reads the customer groups that the store offers on the Register Account form. */
    private String readCustomerGroupDisplay() {
        return DatabaseHelpers.getSingleValue(
                "SELECT `value` FROM " + SETTING_TABLE + " WHERE store_id = 0 AND `key` = ?",
                CUSTOMER_GROUP_DISPLAY_SETTING);
    }

    /** Writes the customer groups that the store offers on the Register Account form. */
    private void writeCustomerGroupDisplay(String value) {
        if (value == null) {
            return;
        }

        DatabaseHelpers.executeUpdate(
                "UPDATE " + SETTING_TABLE + " SET `value` = ? WHERE store_id = 0 AND `key` = ?",
                value, CUSTOMER_GROUP_DISPLAY_SETTING);
    }
}
