package com.mahendra.reports;

import com.mahendra.helpers.SystemHelpers;
import com.mahendra.utils.LogUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Reads the test cases of docs/scenarios/{project}_api_testcases.xlsx, so that the report shows the same text. */
public final class ApiTestCases {

    private static final String ID = "Test Case ID";
    private static final String EXPECTED = "Expected Result (ER)";
    private static final Map<String, Map<String, Map<String, String>>> PROJECTS = new ConcurrentHashMap<>();

    private ApiTestCases() {
    }

    /** @return the values per column name, or {@code null} when the sheet does not hold the test case */
    public static Map<String, String> find(String project, String testCaseId) {
        return PROJECTS.computeIfAbsent(project, ApiTestCases::read).get(testCaseId);
    }

    /** HTML for the description of the report. Allure removes styles, so capitals and empty lines separate the parts. */
    public static String describe(Map<String, String> testCase) {
        return Stream.of("Pre-requisites", "Test Steps", "Test Data", EXPECTED, "Comments")
                .filter(column -> !testCase.getOrDefault(column, "").isBlank())
                .map(column -> (column.equals(EXPECTED) ? "Expected Result" : column).toUpperCase(Locale.ROOT)
                        + "<br>" + escape(testCase.get(column).strip()).replace("\n", "<br>"))
                .collect(Collectors.joining("<br><br>"));
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static Map<String, Map<String, String>> read(String project) {
        Map<String, Map<String, String>> testCases = new HashMap<>();
        String path = SystemHelpers.getCurrentDir() + "docs/scenarios/" + project + "_api_testcases.xlsx";
        DataFormatter formatter = new DataFormatter();
        try (InputStream in = new FileInputStream(path); Workbook workbook = WorkbookFactory.create(in)) {
            for (Sheet sheet : workbook) {
                Row header = sheet.getRow(0);
                if (header == null || !ID.equals(formatter.formatCellValue(header.getCell(0)))) {
                    continue;
                }
                for (Row row : sheet) {
                    Map<String, String> values = new HashMap<>();
                    for (Cell cell : header) {
                        values.put(formatter.formatCellValue(cell),
                                formatter.formatCellValue(row.getCell(cell.getColumnIndex())));
                    }
                    testCases.put(values.get(ID), values);
                }
            }
        } catch (IOException e) {
            LogUtils.warn("Can not read " + path + ", the report shows the descriptions of the test methods: " + e.getMessage());
        }
        return testCases;
    }
}
