package com.mahendra.utils;

import com.mahendra.exceptions.FrameworkException;
import com.mahendra.exceptions.InvalidPathForFilesException;

import java.awt.Desktop;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import static com.mahendra.constants.FrameworkConstants.OPEN_REPORTS_AFTER_EXECUTION;
import static com.mahendra.constants.FrameworkConstants.YES;

public class ReportUtils {
    private ReportUtils() {

    }

    /**
     * Buka file report (contoh: hasil Allure report) di browser default.
     */
    public static void openReports(String linkReport) {
        if (OPEN_REPORTS_AFTER_EXECUTION.trim().equalsIgnoreCase(YES)) {
            try {
                Desktop.getDesktop().browse(new File(linkReport).toURI());
            } catch (FileNotFoundException fileNotFoundException) {
                throw new InvalidPathForFilesException("Report file you are trying to reach is not found", fileNotFoundException.fillInStackTrace());
            } catch (IOException ioException) {
                throw new FrameworkException("Report file you are trying to reach got IOException while reading the file", ioException.fillInStackTrace());
            }
        }
    }
}
