package com.mahendra.utils;

import com.mahendra.exceptions.FrameworkException;
import com.mahendra.helpers.PropertiesHelpers;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class ObjectUtils {

    private static final String BY = "by";
    private static final String H = "h";
    private static final String LOCATOR = "locator";
    private static final String FOUND_BY = "foundBy";


    private static final String LOCATOR_SEPARATOR = "&&";

    private static final Map<String, Function<String, By>> LOCATOR_TYPES = Map.ofEntries(
            Map.entry("id", By::id),
            Map.entry("name", By::name),
            Map.entry("xpath", By::xpath),
            Map.entry("cssselector", By::cssSelector),
            Map.entry("css selector", By::cssSelector),
            Map.entry("css", By::cssSelector),
            Map.entry("classname", By::className),
            Map.entry("class name", By::className),
            Map.entry("class", By::className),
            Map.entry("tagname", By::tagName),
            Map.entry("tag name", By::tagName),
            Map.entry("tag", By::tagName),
            Map.entry("linktext", By::linkText),
            Map.entry("link text", By::linkText),
            Map.entry("link", By::linkText),
            Map.entry("partiallinktext", By::partialLinkText),
            Map.entry("partial link text", By::partialLinkText),
            Map.entry("partial", By::partialLinkText)
    );


    public static By getByFromWebElement(WebElement element) {
        if (element == null) {
            throw new FrameworkException("Cannot resolve the locator from a null WebElement!");
        }

        if (element instanceof Proxy) {
            Object proxyOrigin = getField(element, H);
            Object locator = getField(proxyOrigin, LOCATOR);
            return getByLocator(locator);
        }

        String foundByString = getFoundBy(element);
        String foundByPattern = "(?<=\\-> ).*";

        Pattern pattern = Pattern.compile(foundByPattern);
        Matcher matcher = pattern.matcher(foundByString);

        if (matcher.find()) {
            String locatorDefinition = matcher.group(0);
            return getByLocatorFromString(locatorDefinition);
        }

        throw new FrameworkException(
                "Failed to get locator from RemoteWebElement. foundBy was: " + foundByString);
    }

    public static By getByLocatorFromConfig(String elementName) {
        String locator = PropertiesHelpers.getValue(elementName);
        String[] parts = parseLocator(locator, elementName);

        LogUtils.info("Retrieving object of type '" + parts[0] + "' and locator '" + parts[1]
                + "' from the object repository");

        return buildBy(parts[0], parts[1], elementName);
    }

    public static String getXpathValue(String elementName) {
        String locator = PropertiesHelpers.getValue(elementName);
        String[] parts = parseLocator(locator, elementName);

        if (!"xpath".equals(parts[0])) {
            throw new FrameworkException("The locator type of '" + elementName
                    + "' is not XPATH => " + parts[0]);
        }

        LogUtils.info("Retrieving Xpath with value '" + parts[1] + "' from the object repository");
        return parts[1];
    }

    /**
     * Builds a dynamic xpath from a template using {@code %s} placeholders.
     *
     * <p>Unlike {@link String#format(String, Object...)} the template is scanned only once and the
     * supplied values are never re-interpreted. A literal {@code %} inside the template (for
     * example {@code //a[contains(text(),'50%')]}) is kept as is, and a value containing {@code %}
     * is inserted verbatim.</p>
     *
     * @param xpath template containing {@code %s} placeholders
     * @param value values to substitute, in order of appearance
     * @return the resolved xpath
     */
    public static String getXpathDynamic(String xpath, Object... value) {
        if (xpath == null || xpath.isBlank()) {
            throw new FrameworkException("Parameter passing error. The 'xpath' parameter is null or blank.");
        }
        if (value == null || value.length == 0) {
            throw new FrameworkException("Parameter passing error. No value supplied for the xpath template.");
        }

        StringBuilder result = new StringBuilder(xpath.length() + 32);
        int argIndex = 0;
        int index = 0;

        while (index < xpath.length()) {
            char current = xpath.charAt(index);

            if (current == '%' && index + 1 < xpath.length()) {
                char next = xpath.charAt(index + 1);

                if (next == 's' || next == 'S') {
                    if (argIndex >= value.length) {
                        throw new FrameworkException("Parameter passing error. The xpath template '"
                                + xpath + "' needs more values than the " + value.length
                                + " value(s) supplied.");
                    }
                    result.append(String.valueOf(value[argIndex++]));
                    index += 2;
                    continue;
                }

                if (next == '%') {
                    result.append('%');
                    index += 2;
                    continue;
                }
            }

            result.append(current);
            index++;
        }

        if (argIndex < value.length) {
            throw new FrameworkException("Parameter passing error. " + (value.length - argIndex)
                    + " value(s) supplied but the xpath template '" + xpath + "' uses fewer placeholders.");
        }

        return result.toString();
    }

    /**
     * Builds a dynamic xpath from a template using indexed placeholders ({@code {{0}}}, {@code {{1}}}).
     *
     * <p>The template is scanned only once, so a value that itself contains a placeholder token is
     * inserted verbatim and never replaced again.</p>
     *
     * @param xpath template containing {@code {{n}}} placeholders
     * @param value values to substitute, in placeholder order
     * @return the resolved xpath
     */
    public static String getXpathDynamicSafe(String xpath, Object... value) {
        if (xpath == null || xpath.isBlank()) {
            throw new FrameworkException("Parameter passing error. The 'xpath' parameter is null or blank.");
        }
        if (value == null || value.length == 0) {
            throw new FrameworkException("Parameter passing error. No value supplied for the xpath template.");
        }

        StringBuilder result = new StringBuilder(xpath.length() + 32);
        int index = 0;

        while (index < xpath.length()) {
            int tokenStart = xpath.indexOf("{{", index);
            if (tokenStart < 0) {
                result.append(xpath, index, xpath.length());
                break;
            }

            int tokenEnd = xpath.indexOf("}}", tokenStart + 2);
            if (tokenEnd < 0) {
                result.append(xpath, index, xpath.length());
                break;
            }

            result.append(xpath, index, tokenStart);

            String token = xpath.substring(tokenStart + 2, tokenEnd);
            int placeholderIndex;
            try {
                placeholderIndex = Integer.parseInt(token.trim());
            } catch (NumberFormatException e) {
                throw new FrameworkException("Parameter passing error. '" + token
                        + "' is not a valid placeholder index in the xpath template '" + xpath + "'.");
            }

            if (placeholderIndex < 0 || placeholderIndex >= value.length) {
                throw new FrameworkException("Parameter passing error. The xpath template '" + xpath
                        + "' references placeholder {{" + placeholderIndex + "}} but only "
                        + value.length + " value(s) were supplied.");
            }

            result.append(String.valueOf(value[placeholderIndex]));
            index = tokenEnd + 2;
        }

        return result.toString();
    }

    private static String[] parseLocator(String raw, String source) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new FrameworkException("The Locator " + source
                    + " does not exist in the object repository!");
        }

        String[] parts = raw.split(LOCATOR_SEPARATOR, 2);
        if (parts.length != 2) {
            throw new FrameworkException(String.format(
                    "Locator definition does not had 2 elements for %s locator => %s", source, raw));
        }

        return new String[]{parts[0].trim().toLowerCase(), parts[1].trim()};
    }

    private static By buildBy(String type, String value, String source) {
        Function<String, By> factory = LOCATOR_TYPES.get(type);
        if (factory == null) {
            throw new FrameworkException("Unknown locator type '" + type + "' for " + source);
        }
        return factory.apply(value);
    }

    public static By getByLocatorFromString(String locatorToString) {
        if (locatorToString == null || locatorToString.trim().isEmpty()) {
            throw new FrameworkException("Cannot define locator from an empty definition!");
        }

        String[] locatorSplit = locatorToString.split(": ", 2);
        if (locatorSplit.length != 2) {
            throw new FrameworkException(String.format(
                    "Locator definition does not had 2 elements for %s locator", locatorToString));
        }

        String locatorType = locatorSplit[0].trim().toLowerCase();
        String locatorValue = locatorSplit[1].trim();

        return buildBy(locatorType, locatorValue, locatorToString);
    }

    private static Object getField(Object element, String fieldName) {
        try {
            Object value = FieldUtils.readField(element, fieldName, true);
            if (value == null) {
                throw new FrameworkException("Field '" + fieldName + "' is null on "
                        + element.getClass().getName());
            }
            return value;
        } catch (IllegalAccessException e) {
            throw new FrameworkException("Cannot read field '" + fieldName + "'", e);
        }
    }

    private static String getFoundBy(Object element) {
        try {
            Object foundBy = FieldUtils.readField(element, FOUND_BY, true);
            if (foundBy == null) {
                throw new FrameworkException("Element does not carry a 'foundBy' information. "
                        + "The element may not have been resolved through a By locator.");
            }
            return (String) foundBy;
        } catch (IllegalAccessException e) {
            throw new FrameworkException("Cannot read field '" + FOUND_BY + "'", e);
        }
    }

    private static By getByLocator(Object element) {
        try {
            Object by = FieldUtils.readField(element, BY, true);
            if (by == null) {
                throw new FrameworkException("Field '" + BY + "' is null on "
                        + element.getClass().getName());
            }
            return (By) by;
        } catch (IllegalAccessException e) {
            throw new FrameworkException("Cannot read field '" + BY + "'", e);
        }
    }
}
