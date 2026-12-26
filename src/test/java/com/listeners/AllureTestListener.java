package com.listeners;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.driver.DriverManager;
import com.mahendra.enums.AuthorType;
import com.mahendra.enums.CategoryType;
import com.mahendra.enums.ScenarioType;
import com.mahendra.reports.AllureManager;
import com.mahendra.reports.ApiReport;
import com.mahendra.reports.ApiTestCases;
import io.qameta.allure.listener.TestLifecycleListener;
import io.qameta.allure.model.Label;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.TestResult;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.mahendra.constants.FrameworkConstants.SCREENSHOT_FAILED_TCS;
import static com.mahendra.constants.FrameworkConstants.SCREENSHOT_PASSED_TCS;
import static com.mahendra.constants.FrameworkConstants.SCREENSHOT_SKIPPED_TCS;
import static com.mahendra.constants.FrameworkConstants.YES;


public class AllureTestListener implements TestLifecycleListener, ITestListener {

    /**
     * Metadata test (author / category / scenario type) dari {@link FrameworkAnnotation}.
     * Disimpan per thread karena Allure listener dan TestNG listener jalan di thread yang sama.
     */
    private static final ThreadLocal<FrameworkAnnotation> TEST_METADATA = new ThreadLocal<>();

    private static final Pattern API_TEST = Pattern.compile(
            "com\\.mahendra\\.projects\\.(?<project>\\w+)\\..*ApiTest\\.(?<id>TC_[A-Z]+_\\d+).*");

    private static final Set<String> GROUPING_LABELS = Set.of("parentSuite", "suite", "subSuite", "epic", "feature");

    /** Info environment di halaman Overview report. */
    @Override
    public void onStart(ITestContext context) {
        String browser = context.getCurrentXmlTest().getParameter("BROWSER");
        AllureManager.setAllureEnvironmentInformation(
                browser != null ? browser : System.getProperty("BROWSER", "chrome"));
    }

    @Override
    public void beforeTestSchedule(TestResult result) {
    }

    @Override
    public void afterTestSchedule(TestResult result) {
    }

    @Override
    public void beforeTestUpdate(TestResult result) {
    }

    @Override
    public void afterTestUpdate(TestResult result) {
    }

    @Override
    public void beforeTestStart(TestResult result) {
    }

    @Override
    public void afterTestStart(TestResult result) {
    }

    @Override
    public void beforeTestStop(TestResult result) {
        Status status = (result.getStatus() != null) ? result.getStatus() : Status.PASSED;
        String testName = (result.getName() != null) ? result.getName() : result.getFullName();

        applyTestMetadata(result);

        // Test API tidak membuka browser
        if (DriverManager.getDriver() == null) {
            return;
        }

        if (isEnabled(SCREENSHOT_PASSED_TCS) && Status.PASSED.equals(status)) {
            AllureManager.attachScreenshot(testName + "_Passed_Screenshot");
        }

        // BROKEN = error di kode (exception), FAILED = assertion gagal
        if (isEnabled(SCREENSHOT_FAILED_TCS) && (Status.FAILED.equals(status) || Status.BROKEN.equals(status))) {
            AllureManager.attachScreenshot(testName + "_Failed_Screenshot");
        }

        if (isEnabled(SCREENSHOT_SKIPPED_TCS) && Status.SKIPPED.equals(status)) {
            AllureManager.attachScreenshot(testName + "_Skipped_Screenshot");
        }

        AllureManager.attachBrowserInformation();
    }

    @Override
    public void afterTestStop(TestResult result) {
        if (DriverManager.getDriver() != null) {
            AllureManager.attachVideo();
        }
        TEST_METADATA.remove();
    }

    @Override
    public void beforeTestWrite(TestResult result) {
        applyReportGrouping(result);
        applyApiTestCase(result);
    }

    @Override
    public void afterTestWrite(TestResult result) {
    }

    /**
     * Ganti grup bawaan "Surefire suite / Surefire test" di report:
     * Suites = UI atau API, lalu modul; Behaviors = epic UI atau API, lalu feature per modul.
     * Modul diambil dari nama class test, misalnya AddToCartTest menjadi "Add To Cart".
     */
    private void applyReportGrouping(TestResult result) {
        String className = result.getLabels().stream()
                .filter(label -> "testClass".equals(label.getName()))
                .map(Label::getValue).findFirst().orElse(null);
        if (className == null) {
            return;
        }
        String simpleName = className.substring(className.lastIndexOf('.') + 1);
        String layer = simpleName.endsWith("ApiTest") ? "API" : "UI";
        String module = simpleName.replaceFirst("(Api)?Test$", "").replaceAll("(?<=[a-z])(?=[A-Z])", " ");

        List<Label> labels = new ArrayList<>(result.getLabels());
        labels.removeIf(label -> GROUPING_LABELS.contains(label.getName()));
        labels.add(new Label().setName("parentSuite").setValue(layer));
        labels.add(new Label().setName("suite").setValue(module));
        labels.add(new Label().setName("epic").setValue(layer));
        labels.add(new Label().setName("feature").setValue(module));
        result.setLabels(labels);
    }

    /**
     * Khusus test API: judul dan deskripsi diambil dari docs/scenarios/{project}_api_testcases.xlsx,
     * dan password di parameter test disembunyikan.
     */
    private void applyApiTestCase(TestResult result) {
        Matcher test = API_TEST.matcher(Objects.toString(result.getFullName()));
        if (!test.matches()) {
            return;
        }
        result.getParameters().forEach(parameter -> parameter.setValue(ApiReport.mask(parameter.getValue())));
        Map<String, String> testCase = ApiTestCases.find(test.group("project"), test.group("id"));
        if (testCase != null) {
            result.setName(test.group("id") + " - " + testCase.get("Test Case Title"));
            result.setDescriptionHtml(ApiTestCases.describe(testCase));
        }
    }

    /* ============ TestNG listener: ambil metadata dari @FrameworkAnnotation ============ */

    @Override
    public void onTestStart(ITestResult testResult) {
        TEST_METADATA.set(resolveFrameworkAnnotation(testResult));
    }

    private FrameworkAnnotation resolveFrameworkAnnotation(ITestResult testResult) {
        try {
            ITestNGMethod testNGMethod = testResult.getMethod();
            if (testNGMethod == null) {
                return null;
            }
            Method method = testNGMethod.getConstructorOrMethod().getMethod();
            if (method == null) {
                return null;
            }
            return method.getAnnotation(FrameworkAnnotation.class);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Ubah {@link FrameworkAnnotation} jadi label Allure (owner, serta tag untuk category dan scenarioType)
     * supaya metadata test muncul di Allure report.
     */
    private void applyTestMetadata(TestResult result) {
        FrameworkAnnotation annotation = TEST_METADATA.get();
        if (annotation == null) {
            return;
        }
        List<Label> labels = result.getLabels();
        if (labels == null) {
            labels = new ArrayList<>();
            result.setLabels(labels);
        }
        for (AuthorType author : annotation.author()) {
            labels.add(new Label().setName("owner").setValue(author.name()));
        }
        for (CategoryType category : annotation.category()) {
            labels.add(new Label().setName("tag").setValue(category.name()));
        }
        for (ScenarioType scenarioType : annotation.scenarioType()) {
            labels.add(new Label().setName("tag").setValue(scenarioType.name()));
        }
    }

    private boolean isEnabled(String configValue) {
        return configValue != null && YES.equalsIgnoreCase(configValue.trim());
    }
}
