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
import com.mahendra.projects.opencart.pages.cart.CartPage;
import com.mahendra.projects.opencart.pages.home.HomePage;
import com.mahendra.projects.opencart.pages.product.ProductPage;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/*
 * TS_031 - Currencies (TC_CR_001 ... TC_CR_003).
 *
 * The scenarios select a currency in the currency switcher of the header and expect the complete
 * functionality of the application to work with the prices of that currency.
 *
 * The 'complete functionality' of the application is validated on the parts of the storefront
 * that show prices: the 'Featured' section of the Home page, the page of the product and the
 * shopping cart (the unit price of the product and the total of the cart). The value of a price
 * is compared with the price of the store in its default currency (the US Dollar) and the rate of
 * the currency, both are read from the database of the application.
 */
public class CurrenciesTest extends BaseTest {

    private final CommonPageOpenCart commonPage = new CommonPageOpenCart();
    private final HomePage homePage = new HomePage();
    private final ProductPage productPage = new ProductPage();
    private final CartPage cartPage = new CartPage();

    /** Name of the currency that the store uses by default. */
    private static final String US_DOLLAR = "US Dollar";

    /** Name of the currency of the scenario TC_CR_001. */
    private static final String EURO = "Euro";

    /** Name of the currency of the scenario TC_CR_002. */
    private static final String POUND_STERLING = "Pound Sterling";

    /** Code of the currencies in the table of the application. */
    private static final String US_DOLLAR_CODE = "USD";
    private static final String EURO_CODE = "EUR";
    private static final String POUND_STERLING_CODE = "GBP";

    /** Number of seconds to wait for the header after the selection of a currency. */
    private static final int CURRENCY_TIMEOUT = 20;

    // --- helpers ---

    /**
     * Opens the storefront and reads the price of the first product of the 'Featured' section in
     * the default currency of the store (the US Dollar).
     *
     * <p>The price in the default currency is the base of the comparison of the prices that are
     * shown after the selection of another currency.</p>
     *
     * @return price of the first product of the 'Featured' section in the US Dollar
     */
    private BigDecimal readPriceInUsDollar() {
        commonPage.openApplication();
        commonPage.selectCurrencyByName(US_DOLLAR);

        WebUI.verifyTrue(commonPage.waitForCurrencySymbol("$", CURRENCY_TIMEOUT),
                "The currency switcher of the header does not show the US Dollar after its selection");

        return parsePrice(getFeaturedPrice());
    }

    /**
     * Selects the given currency in the currency switcher of the header and validates that the
     * prices of the application show that currency.
     *
     * @param currencyName name of the currency in the currency switcher of the header
     * @param currencyCode code of the currency in the table of the application
     * @param usdPrice     price of the first product of the 'Featured' section in the US Dollar
     */
    private void validateCurrency(String currencyName, String currencyCode, BigDecimal usdPrice) {
        CurrencyDetails currency = getCurrencyDetails(currencyCode);
        String expectedPrice = currency.format(convert(usdPrice, currency));

        commonPage.selectCurrencyByName(currencyName);

        WebUI.verifyTrue(commonPage.waitForCurrencySymbol(currency.symbol(), CURRENCY_TIMEOUT),
                "The currency switcher of the header does not show the symbol '" + currency.symbol()
                        + "' of the currency '" + currencyName + "'");
        WebUI.verifyEquals(commonPage.getCurrentCurrencySymbol().trim(), currency.symbol(),
                "The header shows the wrong currency after the selection of '" + currencyName + "'");

        // The prices of the listing of the Home page show the selected currency.
        String price = getFeaturedPrice();
        WebUI.verifyEquals(price, expectedPrice,
                "The price '" + price + "' of the 'Featured' section does not show the currency '"
                        + currencyName + "'");
    }

    /**
     * Validates that the page of the product shows the prices of the selected currency.
     *
     * @param currencyName name of the currency in the currency switcher of the header
     * @param currencyCode code of the currency in the table of the application
     * @param usdPrice     price of the first product of the 'Featured' section in the US Dollar
     */
    private void validateProductPage(String currencyName, String currencyCode, BigDecimal usdPrice) {
        CurrencyDetails currency = getCurrencyDetails(currencyCode);
        String expectedPrice = currency.format(convert(usdPrice, currency));

        homePage.clickFirstFeaturedProduct();

        WebUI.verifyTrue(productPage.isDisplayed(), "The page of the product is not displayed");
        String price = productPage.getPrice().trim();
        WebUI.verifyEquals(price, expectedPrice,
                "The price '" + price + "' of the product page does not show the currency '"
                        + currencyName + "'");
    }

    /**
     * Validates that the shopping cart shows the prices of the selected currency.
     *
     * @param currencyName name of the currency in the currency switcher of the header
     * @param currencyCode code of the currency in the table of the application
     * @param usdPrice     price of the first product of the 'Featured' section in the US Dollar
     */
    private void validateShoppingCart(String currencyName, String currencyCode, BigDecimal usdPrice) {
        CurrencyDetails currency = getCurrencyDetails(currencyCode);
        String expectedPrice = currency.format(convert(usdPrice, currency));

        productPage.clickAddToCartButton();
        WebUI.verifyTrue(commonPage.isAddToCartSuccessAlertDisplayed(),
                "The success message of the 'Add to Cart' action is not displayed");

        commonPage.clickCartLink();

        WebUI.verifyTrue(cartPage.isDisplayed(), "The shopping cart page is not displayed");
        WebUI.verifyEquals(cartPage.getUnitPrice(1), expectedPrice,
                "The unit price of the product in the shopping cart does not show the currency '"
                        + currencyName + "'");
        WebUI.verifyEquals(cartPage.getTotal(), expectedPrice,
                "The total of the shopping cart does not show the currency '" + currencyName + "'");
    }

    /** Price of the first product of the 'Featured' section of the Home page. */
    private String getFeaturedPrice() {
        return homePage.getFeaturedProductPrice().trim();
    }

    /** Converts the price of the default currency of the store into the given currency. */
    private BigDecimal convert(BigDecimal usdPrice, CurrencyDetails currency) {
        return usdPrice.multiply(currency.rate()).setScale(currency.decimalPlaces(), RoundingMode.HALF_UP);
    }

    /** Reads the numeric part of a price, the symbol of the currency is not part of it. */
    private BigDecimal parsePrice(String price) {
        String number = price.replaceAll("[^0-9.]", "");
        if (number.isEmpty()) {
            throw new FrameworkException("The price '" + price + "' does not hold a numeric value.");
        }
        return new BigDecimal(number);
    }

    /**
     * Reads the details of the currency with the given code from the table of the application.
     *
     * @param currencyCode code of the currency, for example 'EUR'
     * @return the details of the currency
     */
    private CurrencyDetails getCurrencyDetails(String currencyCode) {
        String table = DatabaseHelpers.getTableName("currency");
        List<Map<String, Object>> rows = DatabaseHelpers.getRows(
                "SELECT `symbol_left`, `symbol_right`, `value`, `decimal_place` FROM " + table
                        + " WHERE `code` = ?", currencyCode);
        if (rows.isEmpty()) {
            throw new FrameworkException("The currency '" + currencyCode
                    + "' is not configured in the table '" + table + "' of the application.");
        }

        Map<String, Object> row = rows.get(0);
        return new CurrencyDetails(
                asText(row.get("symbol_left")),
                asText(row.get("symbol_right")),
                asDecimal(row.get("value")),
                ((Number) row.get("decimal_place")).intValue());
    }

    /** Text of a value of the database, an empty text for a null value. */
    private String asText(Object value) {
        return value == null ? "" : value.toString();
    }

    /** Numeric value of a column of the database. */
    private BigDecimal asDecimal(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return BigDecimal.valueOf(((Number) value).doubleValue());
    }

    /**
     * Details of a currency of the store: the symbols of the currency, the rate that converts the
     * price of the default currency of the store (the US Dollar) and the number of the decimal
     * places of the prices.
     */
    private record CurrencyDetails(String symbolLeft, String symbolRight, BigDecimal rate, int decimalPlaces) {

        /** Symbol of the currency as the header shows it. */
        String symbol() {
            return symbolLeft + symbolRight;
        }

        /** Text of a price of the currency, the application shows the symbol next to the amount. */
        String format(BigDecimal amount) {
            return symbolLeft + amount.setScale(decimalPlaces, RoundingMode.HALF_UP).toPlainString()
                    + symbolRight;
        }
    }

    // --- test cases ---

    @Test(description = "TC_CR_001 - Validate the complete functionality of the Application by "
            + "selecting 'Euro' currency")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CR_001_applicationWithEuroCurrency() {
        BigDecimal usdPrice = readPriceInUsDollar();

        validateCurrency(EURO, EURO_CODE, usdPrice);
        validateProductPage(EURO, EURO_CODE, usdPrice);
        validateShoppingCart(EURO, EURO_CODE, usdPrice);
    }

    @Test(description = "TC_CR_002 - Validate the complete functionality of the Application by "
            + "selecting 'Pound Sterling' currency")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CR_002_applicationWithPoundSterlingCurrency() {
        BigDecimal usdPrice = readPriceInUsDollar();

        validateCurrency(POUND_STERLING, POUND_STERLING_CODE, usdPrice);
        validateProductPage(POUND_STERLING, POUND_STERLING_CODE, usdPrice);
        validateShoppingCart(POUND_STERLING, POUND_STERLING_CODE, usdPrice);
    }

    @Test(description = "TC_CR_003 - Validate the complete functionality of the Application by "
            + "selecting 'US Dollar' currency")
    @FrameworkAnnotation(author = AuthorType.Mahendra, category = CategoryType.FUNCTIONALITY,
            scenarioType = {ScenarioType.POSITIVE})
    public void TC_CR_003_applicationWithUsDollarCurrency() {
        BigDecimal usdPrice = readPriceInUsDollar();

        // The US Dollar is the default currency of the store, the selection of another currency
        // and the selection of the US Dollar afterwards show that the switcher of the header
        // applies the currency to the whole application.
        validateCurrency(EURO, EURO_CODE, usdPrice);
        validateCurrency(US_DOLLAR, US_DOLLAR_CODE, usdPrice);

        validateProductPage(US_DOLLAR, US_DOLLAR_CODE, usdPrice);
        validateShoppingCart(US_DOLLAR, US_DOLLAR_CODE, usdPrice);
    }
}
