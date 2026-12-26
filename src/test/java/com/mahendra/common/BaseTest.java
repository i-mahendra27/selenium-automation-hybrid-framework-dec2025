package com.mahendra.common;

import com.mahendra.constants.FrameworkConstants;
import com.mahendra.driver.DriverManager;
import com.mahendra.driver.TargetFactory;
import com.mahendra.helpers.PropertiesHelpers;
import com.mahendra.keywords.WebUI;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ThreadGuard;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public class BaseTest {

    @Parameters("BROWSER")
    @BeforeMethod(alwaysRun = true)
    public void createDriver(@Optional("chrome") String browser) {
        WebUI.resetSoftAssert();
        WebDriver driver = ThreadGuard.protect(new TargetFactory().createInstance(browser));
        if (Boolean.valueOf(FrameworkConstants.HEADLESS) == true) {
            driver.manage().window().setSize(new Dimension(1920, 1080)); // Selenium resize
            System.out.println("Actual window size: " + driver.manage().window().getSize());
        } else {
            driver.manage().window().maximize();
        }
        DriverManager.setDriver(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void closeDriver() {
        try {
            WebUI.stopSoftAssertAll();
        } finally {
            DriverManager.quit();
        }
    }

    public WebDriver createBrowser(@Optional("chrome") String browser) {
        PropertiesHelpers.loadAllFiles();
        WebDriver driver = ThreadGuard.protect(new TargetFactory().createInstance(browser));
        if (Boolean.valueOf(FrameworkConstants.HEADLESS) == true) {
            driver.manage().window().setSize(new Dimension(1920, 1080)); // Selenium resize
            System.out.println("Actual window size: " + driver.manage().window().getSize());
        } else {
            driver.manage().window().maximize();
        }
        DriverManager.setDriver(driver);
        return DriverManager.getDriver();
    }
}
