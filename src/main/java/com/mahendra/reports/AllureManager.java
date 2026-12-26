package com.mahendra.reports;

import com.github.automatedowl.tools.AllureEnvironmentWriter;
import com.google.common.collect.ImmutableMap;
import com.mahendra.constants.FrameworkConstants;
import com.mahendra.driver.DriverManager;
import com.mahendra.helpers.FileHelpers;
import com.mahendra.utils.BrowserInfoUtils;
import com.mahendra.utils.LogUtils;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static com.mahendra.constants.FrameworkConstants.EXPORT_VIDEO_PATH;
import static org.openqa.selenium.OutputType.BYTES;

public class AllureManager {
    private AllureManager() {
    }

    public static void setAllureEnvironmentInformation(String browser) {
        AllureEnvironmentWriter.allureEnvironmentWriter(
                ImmutableMap.<String, String>builder().
                        put("UI Base URL", FrameworkConstants.URL_OPENCART).
                        put("API Base URL", FrameworkConstants.URL_FAKESTORE_API).
                        put("Browser", browser).
                        put("Java Version", System.getProperty("java.version")).
                        put("OS", BrowserInfoUtils.getOSInfo()).
                        put("Target Execution", FrameworkConstants.TARGET).
                        put("Global Timeout", String.valueOf(FrameworkConstants.WAIT_DEFAULT)).
                        put("Page Load Timeout", String.valueOf(FrameworkConstants.WAIT_PAGE_LOADED)).
                        put("Headless Mode", FrameworkConstants.HEADLESS).
                        put("Remote URL", FrameworkConstants.REMOTE_URL).
                        put("Remote Port", FrameworkConstants.REMOTE_PORT).
                        build());

        System.out.println("Allure Reports is installed.");

    }

    @Attachment(value = "Failed test Screenshot", type = "image/png")
    public static byte[] takeScreenshotToAttachOnAllureReport() {
        try {
            return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(BYTES);
        } catch (Exception ex) {
            ex.getMessage();
        }
        return new byte[0];
    }

    @Attachment(value = "Step Screenshot", type = "image/png")
    public static byte[] takeScreenshotStep() {
        try {
            return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(BYTES);
        } catch (Exception ex) {
            ex.getMessage();
        }
        return new byte[0];
    }

    @Attachment(value = "Browser Information", type = "text/plain")
    public static String addBrowserInformationOnAllureReport() {
        return BrowserInfoUtils.getOSInfo();
    }


    //Text attachments for Allure
    @Attachment(value = "{0}", type = "text/plain")
    public static String saveTextLog(String message) {
        return message;
    }

    //HTML attachments for Allure
    @Attachment(value = "{0}", type = "text/html")
    public static String attachHtml(String html) {
        return html;
    }

    /* ============ Allure 3 attachment helpers ============ */

    /**
     * Ambil screenshot driver saat ini lalu attach ke Allure report.
     * Pakai Allure 3 API: Allure.attachment(name, type, inputStream, options).
     * Aman dipanggil dari dalam lifecycle Allure (context test masih hidup).
     */
    public static void attachScreenshot(String attachmentName) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            LogUtils.warn("Driver is null, can not attach screenshot to Allure report");
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(BYTES);
            Allure.getLifecycle().addAttachment(attachmentName, "image/png",
                    new ByteArrayInputStream(screenshot), AttachmentOptions.withFileExtension("png"));
        } catch (Exception ex) {
            LogUtils.error("Can not attach screenshot to Allure report: " + ex.getMessage());
        }
    }

    /**
     * Attach informasi OS + browser ke Allure report sebagai text attachment.
     */
    public static void attachBrowserInformation() {
        String browser;
        try {
            browser = BrowserInfoUtils.getBrowserInfo();
        } catch (Exception ex) {
            browser = "unknown";
        }
        String content = "OS: " + BrowserInfoUtils.getOSInfo()
                + System.lineSeparator()
                + "Browser: " + browser
                + System.lineSeparator()
                + "Java: " + System.getProperty("java.version");

        Allure.getLifecycle().addAttachment("Browser Information", "text/plain",
                new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)),
                AttachmentOptions.withFileExtension("txt"));
    }

    /**
     * Attach video record (file terbaru di folder video) ke Allure report.
     * Dipanggil SETELAH screen recorder berhenti, supaya file video sudah final.
     */
    public static void attachVideo() {
        if (!FrameworkConstants.YES.equalsIgnoreCase(FrameworkConstants.VIDEO_RECORD)) {
            return;
        }
        File video = FileHelpers.getFileLastModified(EXPORT_VIDEO_PATH);
        if (video == null) {
            LogUtils.warn("Video record not found, can not attach video in Allure report");
            return;
        }
        String extension = video.getName().contains(".") ? video.getName().substring(video.getName().lastIndexOf('.') + 1) : "avi";
        String mimeType = extension.equalsIgnoreCase("mp4") ? "video/mp4" : "video/avi";
        try (FileInputStream fis = new FileInputStream(video)) {
            Allure.getLifecycle().addAttachment("Video record", mimeType, fis,
                    AttachmentOptions.withFileExtension(extension));
        } catch (IOException e) {
            LogUtils.error("Can not attach video in Allure report: " + e.getMessage());
        }
    }

    /* ============ Allure 3 step helpers ============ */

    /**
     * Catat satu step di Allure report (dipakai menggantikan log Extent lama).
     */
    public static void step(String message) {
        Allure.step(message);
    }

    public static void pass(String message) {
        Allure.step("[PASS] " + message);
    }

    public static void fail(String message) {
        Allure.step("[FAIL] " + message);
    }

    public static void warning(String message) {
        Allure.step("[WARN] " + message);
    }

    public static void info(String message) {
        Allure.step("[INFO] " + message);
    }

    public static void addAttachmentVideoAVI() {
        attachVideo();
    }

    public static void addAttachmentVideoMP4() {
        attachVideo();
    }
}
