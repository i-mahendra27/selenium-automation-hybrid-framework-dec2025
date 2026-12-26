package com.mahendra.projects.opencart.pages.search;

import com.mahendra.exceptions.FrameworkException;
import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

import java.util.List;

/**
 * Search page of the OpenCart storefront (route=product/search).
 *
 * <p>The page holds the advanced search form of the application: the 'Search Criteria' text box
 * with the 'Search in product descriptions' option, the 'Category' drop down with the 'Search in
 * subcategories' option and the 'Search' button. The results of the search are shown below the
 * form, they are represented by {@link SearchResultPage}.</p>
 *
 * <p>Deviation of the installed build: the options of the 'Category' drop down are indented with
 * non breaking spaces, so they are matched by their trimmed text and not by the raw option
 * text.</p>
 */
public class SearchPage {

    private final By heading = ObjectUtils.getByLocatorFromConfig("search.heading");
    private final By criteriaInput = ObjectUtils.getByLocatorFromConfig("search.criteriaInput");
    private final By descriptionCheckbox = ObjectUtils.getByLocatorFromConfig("search.descriptionCheckbox");
    private final By categorySelect = ObjectUtils.getByLocatorFromConfig("search.categorySelect");
    private final By categoryOption = ObjectUtils.getByLocatorFromConfig("search.categoryOption");
    private final By subCategoryCheckbox = ObjectUtils.getByLocatorFromConfig("search.subCategoryCheckbox");
    private final By searchButton = ObjectUtils.getByLocatorFromConfig("search.searchButton");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(heading, 10);
    }

    /** Heading of the page, it holds the searched keyword when the page shows results. */
    public String getHeading() {
        return WebUI.getTextElement(heading);
    }

    /** Placeholder of the 'Search Criteria' text box field. */
    public String getCriteriaPlaceholder() {
        return WebUI.getAttributeElement(criteriaInput, "placeholder");
    }

    /** Enters the given text into the 'Search Criteria' text box field. */
    public void setSearchCriteria(String keyword) {
        WebUI.setText(criteriaInput, keyword);
    }

    /** Text of the 'Search Criteria' text box field. */
    public String getSearchCriteria() {
        return WebUI.getAttributeElement(criteriaInput, "value");
    }

    /** Confirms the search with the ENTER key of the 'Search Criteria' text box field. */
    public void confirmSearchWithKeyboard() {
        WebUI.sendKeys(criteriaInput, Keys.ENTER);
    }

    /** Checks the 'Search in product descriptions' option. */
    public void checkDescriptionSearch() {
        WebUI.clickElement(descriptionCheckbox);
    }

    /** True when the 'Search in product descriptions' option is checked. */
    public boolean isDescriptionSearchChecked() {
        return isCheckboxChecked("input-description");
    }

    /** Checks the 'Search in subcategories' option. */
    public void checkSubCategorySearch() {
        WebUI.clickElement(subCategoryCheckbox);
    }

    /** True when the 'Search in subcategories' option is checked. */
    public boolean isSubCategorySearchChecked() {
        return isCheckboxChecked("input-sub-category");
    }

    /**
     * Selects the category of the given name in the 'Category' drop down field.
     *
     * @param categoryName name of the category, for example 'Mac' or 'PC'
     */
    public void selectCategory(String categoryName) {
        int index = getCategoryIndex(categoryName);
        WebUI.selectOptionByIndex(categorySelect, index);
    }

    /** Clicks the 'Search' button of the search form. */
    public void clickSearchButton() {
        WebUI.clickElement(searchButton);
    }

    /**
     * Presses TAB until the element with the given id holds the keyboard focus.
     *
     * <p>The TAB key is sent to the 'Search Criteria' text box field, the focus of the browser
     * moves to the next element of the form with every press of the key.</p>
     *
     * @param elementId id of the element that should get the focus
     * @param maxTabs maximum number of TAB presses
     * @return true when the element holds the focus
     */
    public boolean focusElementWithKeyboard(String elementId, int maxTabs) {
        for (int tab = 0; tab <= maxTabs; tab++) {
            if (elementId.equals(getFocusedElementId())) {
                return true;
            }
            WebUI.sendKeys(criteriaInput, Keys.TAB);
        }
        return elementId.equals(getFocusedElementId());
    }

    /** Checks the 'Search in product descriptions' option with the keyboard. */
    public void checkDescriptionSearchWithKeyboard() {
        WebUI.sendKeys(descriptionCheckbox, Keys.SPACE);
    }

    /** Id of the element that holds the keyboard focus. */
    private String getFocusedElementId() {
        Object id = WebUI.getJsExecutor().executeScript("return document.activeElement.id;");
        return id == null ? "" : id.toString();
    }

    /**
     * True when the check box with the given id is checked.
     *
     * @param elementId id of the check box
     * @return true when the check box is checked
     */
    private boolean isCheckboxChecked(String elementId) {
        Object checked = WebUI.getJsExecutor().executeScript(
                "return document.getElementById(arguments[0]).checked;", elementId);
        return Boolean.TRUE.equals(checked);
    }

    /**
     * Position of the category with the given name in the 'Category' drop down field.
     *
     * @param categoryName name of the category
     * @return position of the option, 0 based
     */
    private int getCategoryIndex(String categoryName) {
        List<String> options = WebUI.getListElementsText(categoryOption);
        for (int index = 0; index < options.size(); index++) {
            if (normalize(options.get(index)).equalsIgnoreCase(categoryName.trim())) {
                return index;
            }
        }
        throw new FrameworkException("The category '" + categoryName
                + "' is not one of the options of the 'Category' drop down field");
    }

    /** Removes the non breaking spaces of the given text and trims it. */
    private String normalize(String text) {
        if (text == null) {
            return "";
        }
        int start = 0;
        int end = text.length();
        while (start < end && isBlank(text.charAt(start))) {
            start++;
        }
        while (end > start && isBlank(text.charAt(end - 1))) {
            end--;
        }
        return text.substring(start, end);
    }

    /** True when the given character is a space, a whitespace or a non breaking space. */
    private boolean isBlank(char character) {
        return Character.isWhitespace(character) || Character.getType(character) == Character.SPACE_SEPARATOR;
    }
}
