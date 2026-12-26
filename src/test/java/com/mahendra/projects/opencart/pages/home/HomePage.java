package com.mahendra.projects.opencart.pages.home;

import com.mahendra.keywords.WebUI;
import com.mahendra.utils.ObjectUtils;
import org.openqa.selenium.By;

import java.util.List;

/**
 * Home page of the OpenCart storefront (route=common/home).
 *
 * <p>The page holds the hero banner carousel, the 'Featured' section with the products of the
 * store and the partner (brand) carousel above the footer.</p>
 *
 * <p>Deviation of the installed build: the sliders of this build are Bootstrap carousels and not
 * Swiper sliders. The pagination bullets are the 'carousel-indicators' buttons of the carousel and
 * the mouse drag of the images is not supported by the Bootstrap carousel (it reacts on touch
 * devices only).</p>
 */
public class HomePage {

    private final By container = ObjectUtils.getByLocatorFromConfig("home.container");
    private final By heroCarousel = ObjectUtils.getByLocatorFromConfig("home.heroCarousel");
    private final By heroSlide = ObjectUtils.getByLocatorFromConfig("home.heroSlide");
    private final By heroSlideImage = ObjectUtils.getByLocatorFromConfig("home.heroSlideImage");
    private final By heroActiveImage = ObjectUtils.getByLocatorFromConfig("home.heroActiveImage");
    private final By heroIndicator = ObjectUtils.getByLocatorFromConfig("home.heroIndicator");
    private final By heroPrevButton = ObjectUtils.getByLocatorFromConfig("home.heroPrevButton");
    private final By heroNextButton = ObjectUtils.getByLocatorFromConfig("home.heroNextButton");
    private final By featuredHeading = ObjectUtils.getByLocatorFromConfig("home.featuredHeading");
    private final By featuredProduct = ObjectUtils.getByLocatorFromConfig("home.featuredProduct");
    private final By featuredProductName = ObjectUtils.getByLocatorFromConfig("home.featuredProductName");
    private final By featuredProductPrice = ObjectUtils.getByLocatorFromConfig("home.featuredProductPrice");
    private final By featuredProductLink = ObjectUtils.getByLocatorFromConfig("home.featuredProductLink");
    private final By featuredAddToCartButton = ObjectUtils.getByLocatorFromConfig("home.featuredAddToCartButton");
    private final By featuredListingAddToCartButton = ObjectUtils.getByLocatorFromConfig("listing.addToCartButton");
    private final By featuredWishListButton = ObjectUtils.getByLocatorFromConfig("home.featuredWishListButton");
    private final By partnerCarousel = ObjectUtils.getByLocatorFromConfig("home.partnerCarousel");
    private final By partnerSlide = ObjectUtils.getByLocatorFromConfig("home.partnerSlide");
    private final By partnerSlideImage = ObjectUtils.getByLocatorFromConfig("home.partnerSlideImage");
    private final By partnerActiveImage = ObjectUtils.getByLocatorFromConfig("home.partnerActiveImage");
    private final By partnerIndicator = ObjectUtils.getByLocatorFromConfig("home.partnerIndicator");
    private final By partnerPrevButton = ObjectUtils.getByLocatorFromConfig("home.partnerPrevButton");
    private final By partnerNextButton = ObjectUtils.getByLocatorFromConfig("home.partnerNextButton");

    public boolean isDisplayed() {
        return WebUI.verifyElementVisible(container);
    }

    // --- Hero banner carousel ---

    public boolean isHeroCarouselDisplayed() {
        return WebUI.verifyElementVisible(heroCarousel);
    }

    public int getHeroSlideCount() {
        return WebUI.getWebElements(heroSlide).size();
    }

    /** Alternative text of the image of the slide that is currently displayed. */
    public String getActiveHeroImageAlt() {
        return WebUI.getAttributeElement(heroActiveImage, "alt");
    }

    public int getHeroIndicatorCount() {
        return WebUI.getWebElements(heroIndicator).size();
    }

    /** True when the pagination bullet of the given position is the active one. */
    public boolean isHeroIndicatorActive(int position) {
        return WebUI.getAttributeElement(heroIndicatorByPosition(position), "class").contains("active");
    }

    public void clickHeroNextButton() {
        hoverHeroCarousel();
        WebUI.clickElement(heroNextButton);
    }

    public void clickHeroPrevButton() {
        hoverHeroCarousel();
        WebUI.clickElement(heroPrevButton);
    }

    /** Clicks the pagination bullet of the given position (1 based). */
    public void clickHeroIndicator(int position) {
        WebUI.clickElement(heroIndicatorByPosition(position));
    }

    // --- Featured section ---

    public boolean isFeaturedHeadingDisplayed() {
        return WebUI.verifyElementVisible(featuredHeading);
    }

    public int getFeaturedProductCount() {
        return WebUI.getWebElements(featuredProduct).size();
    }

    public List<String> getFeaturedProductNames() {
        return WebUI.getListElementsText(featuredProductName);
    }

    public String getFeaturedProductPrice() {
        return WebUI.getTextElement(featuredProductPrice);
    }

    public boolean isFeaturedAddToCartButtonDisplayed() {
        return WebUI.verifyElementVisible(featuredAddToCartButton);
    }

    /** Opens the page of the first product of the Featured section. */
    public void clickFirstFeaturedProduct() {
        WebUI.clickElement(featuredProductLink);
    }

    /** True when the 'Add to Wish List' option of the products of the Featured section is displayed. */
    public boolean isFeaturedWishListButtonDisplayed() {
        return WebUI.verifyElementVisible(featuredWishListButton);
    }

    /** Name of the product of the Featured section at the given position (1 based). */
    public String getFeaturedProductName(int position) {
        return WebUI.getTextElement(featuredProductNameByPosition(position));
    }

    /** Adds the product of the Featured section at the given position (1 based) to the wish list. */
    public void clickFeaturedWishListButton(int position) {
        WebUI.clickElement(featuredWishListButtonByPosition(position));
    }

    /**
     * Adds the product of the Featured section at the given position (1 based) to the shopping cart.
     *
     * <p>The option is located with its 'formaction', the 'title' attribute of the option is moved
     * to the 'aria-label' attribute by the tool tip of the theme as soon as the option is hovered.
     * </p>
     */
    public void clickFeaturedAddToCartButton(int position) {
        WebUI.clickElement(featuredAddToCartButtonByPosition(position));
    }

    // --- Partner carousel ---

    public boolean isPartnerCarouselDisplayed() {
        return WebUI.verifyElementVisible(partnerCarousel);
    }

    public int getPartnerSlideCount() {
        return WebUI.getWebElements(partnerSlide).size();
    }

    /** Alternative text of the image of the partner slide that is currently displayed. */
    public String getActivePartnerImageAlt() {
        return WebUI.getAttributeElement(partnerActiveImage, "alt");
    }

    public int getPartnerIndicatorCount() {
        return WebUI.getWebElements(partnerIndicator).size();
    }

    /** True when the pagination bullet of the given position is the active one. */
    public boolean isPartnerIndicatorActive(int position) {
        return WebUI.getAttributeElement(partnerIndicatorByPosition(position), "class").contains("active");
    }

    public void clickPartnerNextButton() {
        hoverPartnerCarousel();
        WebUI.clickElement(partnerNextButton);
    }

    public void clickPartnerPrevButton() {
        hoverPartnerCarousel();
        WebUI.clickElement(partnerPrevButton);
    }

    /**
     * Moves the mouse over the hero carousel.
     *
     * <p>The '<' and the '>' option of the carousel are only shown while the mouse is over the
     * carousel, they stay invisible (opacity 0) otherwise.</p>
     */
    public void hoverHeroCarousel() {
        WebUI.mouseHover(heroCarousel);
    }

    /** Moves the mouse over the partner carousel. */
    public void hoverPartnerCarousel() {
        WebUI.mouseHover(partnerCarousel);
    }

    /** Clicks the pagination bullet of the given position (1 based). */
    public void clickPartnerIndicator(int position) {
        WebUI.clickElement(partnerIndicatorByPosition(position));
    }

    // --- Slider helpers ---

    /** Alternative text of the image of the hero slide at the given position (1 based). */
    public String getHeroSlideAlt(int position) {
        return WebUI.getAttributeElement(heroSlideByPosition(position), "alt");
    }

    /** Alternative text of the image of the partner slide at the given position (1 based). */
    public String getPartnerSlideAlt(int position) {
        return WebUI.getAttributeElement(partnerSlideByPosition(position), "alt");
    }

    /**
     * Waits until the hero carousel shows another slide than the given one.
     *
     * @param previousAlt alternative text of the image of the slide that is displayed now
     * @param timeoutSeconds number of seconds to wait
     * @return true when another slide is displayed
     */
    public boolean waitForActiveHeroImageToChange(String previousAlt, int timeoutSeconds) {
        for (int attempt = 0; attempt < timeoutSeconds * 2; attempt++) {
            if (!getActiveHeroImageAlt().equals(previousAlt)) {
                return true;
            }
            WebUI.sleep(0.5);
        }
        return false;
    }

    /**
     * Waits until the partner carousel shows another slide than the given one.
     *
     * @param previousAlt alternative text of the image of the slide that is displayed now
     * @param timeoutSeconds number of seconds to wait
     * @return true when another slide is displayed
     */
    public boolean waitForActivePartnerImageToChange(String previousAlt, int timeoutSeconds) {
        for (int attempt = 0; attempt < timeoutSeconds * 2; attempt++) {
            if (!getActivePartnerImageAlt().equals(previousAlt)) {
                return true;
            }
            WebUI.sleep(0.5);
        }
        return false;
    }

    /** Waits until the pagination bullet of the hero carousel is the active one. */
    public boolean waitForHeroIndicatorActive(int position, int timeoutSeconds) {
        for (int attempt = 0; attempt < timeoutSeconds * 2; attempt++) {
            if (isHeroIndicatorActive(position)) {
                return true;
            }
            WebUI.sleep(0.5);
        }
        return false;
    }

    /** Waits until the pagination bullet of the partner carousel is the active one. */
    public boolean waitForPartnerIndicatorActive(int position, int timeoutSeconds) {
        for (int attempt = 0; attempt < timeoutSeconds * 2; attempt++) {
            if (isPartnerIndicatorActive(position)) {
                return true;
            }
            WebUI.sleep(0.5);
        }
        return false;
    }

    /** Drags the hero image with the mouse over the given horizontal offset. */
    public boolean dragHeroImage(int offsetX) {
        return WebUI.dragAndDropToOffset(heroSlideImage, offsetX, 0);
    }
    /** Drags the image of the partner carousel with the mouse over the given horizontal offset. */
    public boolean dragPartnerImage(int offsetX) {
        return WebUI.dragAndDropToOffset(partnerSlideImage, offsetX, 0);
    }

    // --- Dynamic locators ---

    /** Slide of the hero carousel at the given position (1 based). */
    private By heroSlideByPosition(int position) {
        return By.cssSelector("#carousel-banner-0 .carousel-item:nth-of-type(" + position + ") img");
    }

    /** Slide of the partner carousel at the given position (1 based). */
    private By partnerSlideByPosition(int position) {
        return By.cssSelector("#carousel-banner-1 .carousel-item:nth-of-type(" + position + ") img");
    }

    // --- Dynamic locators ---

    /** Pagination bullet of the hero carousel at the given position (1 based). */
    private By heroIndicatorByPosition(int position) {
        return By.cssSelector("#carousel-banner-0 .carousel-indicators button:nth-of-type(" + position + ")");
    }

    /** Pagination bullet of the partner carousel at the given position (1 based). */
    private By partnerIndicatorByPosition(int position) {
        return By.cssSelector("#carousel-banner-1 .carousel-indicators button:nth-of-type(" + position + ")");
    }

    // --- Dynamic locators of the Featured section ---

    private By featuredProductNameByPosition(int position) {
        return By.xpath("(//h3[normalize-space(text())='Featured']/following-sibling::div[1]//h4/a)[" + position + "]");
    }

    private By featuredWishListButtonByPosition(int position) {
        return By.xpath("(//h3[normalize-space(text())='Featured']/following-sibling::div[1]"
                + "//button[contains(@formaction,'account/wishlist.add')])[" + position + "]");
    }

    /** 'Add to Cart' option of the product of the Featured section at the given position (1 based). */
    private By featuredAddToCartButtonByPosition(int position) {
        return By.xpath("(//h3[normalize-space(text())='Featured']/following-sibling::div[1]"
                + "//button[contains(@formaction,'checkout/cart.add')])[" + position + "]");
    }
}
