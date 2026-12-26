package com.mahendra.helpers;

import com.mahendra.utils.LogUtils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.LinkedList;
import java.util.Properties;


public class PropertiesHelpers {

    private static final String REL_PROPERTIES_FILE_PATH_DEFAULT = "src/test/resources/config/config.properties";

    private static Properties properties;
    private static String linkFile;
    private static FileInputStream file;

    private static final String[] DEFAULT_FILES = {
            "src/test/resources/config/config.properties",
            "src/test/resources/config/data.properties",
            "src/test/resources/objects/opencart_locators.properties"
    };

    /** Passwords. Ignored by git, so a fresh clone does not have it yet. */
    private static final String SECRETS_FILE = "src/test/resources/config/secrets.properties";

    private PropertiesHelpers() {
        super();
    }

    private static final String REL_OBJECTS_DIR = "src/test/resources/objects";

    public static Properties loadAllFiles() {
        LinkedList<String> files = new LinkedList<>(java.util.List.of(DEFAULT_FILES));
        files.addAll(listObjectRepositoryFiles());
        if (new java.io.File(SystemHelpers.getCurrentDir() + SECRETS_FILE).isFile()) {
            files.add(SECRETS_FILE);
        } else {
            LogUtils.warn(SECRETS_FILE + " not found. Copy secrets.properties.example to secrets.properties and fill it in.");
        }
        return loadFiles(files);
    }

    /**
     * Lists every '.properties' file inside the object repository folder.
     * Keeps the locator repository split per page/scenario without manual wiring.
     */
    private static java.util.List<String> listObjectRepositoryFiles() {
        java.util.List<String> result = new java.util.ArrayList<>();
        java.io.File dir = new java.io.File(SystemHelpers.getCurrentDir() + REL_OBJECTS_DIR);
        java.io.File[] children = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".properties"));
        if (children == null) {
            return result;
        }
        java.util.Arrays.sort(children, java.util.Comparator.comparing(java.io.File::getName));
        for (java.io.File child : children) {
            String rel = REL_OBJECTS_DIR + "/" + child.getName();
            if (!java.util.List.of(DEFAULT_FILES).contains(rel)) {
                result.add(rel);
            }
        }
        return result;
    }


    public static Properties loadFiles(LinkedList<String> files) {
        Properties merged = new Properties();

        try {
            for (String f : files) {
                Properties tempProp = new Properties();
                String path = SystemHelpers.getCurrentDir() + f;

                try (InputStream in = new FileInputStream(path)) {
                    tempProp.load(in);
                }

                for (String key : tempProp.stringPropertyNames()) {
                    if (merged.containsKey(key)) {
                        LogUtils.warn("Duplicate property key '" + key + "' found in " + f
                                + ". The last loaded value wins.");
                    }
                }

                merged.putAll(tempProp);
                LogUtils.info("Loaded properties file: " + f);
            }

            properties = merged;
            linkFile = null;
            file = null;
            LogUtils.info("Loaded all properties files.");
            return properties;

        } catch (IOException e) {
            LogUtils.error("Warning!! Can not Load All file", e);
            return new Properties();
        }
    }

    public static Properties getProperties() {
        return properties;
    }

    public static void setFile(String relPropertiesFilePath) {
        Properties loaded = new Properties();
        String path = SystemHelpers.getCurrentDir() + relPropertiesFilePath;

        try (InputStream in = new FileInputStream(path)) {
            loaded.load(in);
        } catch (Exception e) {
            LogUtils.error("Cannot load properties file: " + path, e);
        }

        properties = loaded;
        linkFile = path;
        file = null;
    }

    public static void setDefaultFile() {
        setFile(REL_PROPERTIES_FILE_PATH_DEFAULT);
    }

    public static String getValue(String key) {
        if (key == null || key.isBlank()) {
            LogUtils.error("Property key must not be null or blank.");
            return null;
        }

        try {
            if (properties == null) {
                loadAllFiles();
            }
            if (properties == null) {
                return null;
            }
            return properties.getProperty(key.trim());

        } catch (Exception e) {
            LogUtils.error("Cannot read property '" + key + "'", e);
            return null;
        }
    }

    public static void setValue(String key, String keyValue) {
        if (key == null || key.isBlank()) {
            LogUtils.error("Property key must not be null or blank.");
            return;
        }

        try {
            if (properties == null) {
                setDefaultFile();
            }

            if (linkFile == null) {
                linkFile = SystemHelpers.getCurrentDir() + REL_PROPERTIES_FILE_PATH_DEFAULT;
            }

            properties.setProperty(key, keyValue);

            try (OutputStream out = new FileOutputStream(linkFile)) {
                properties.store(out, "Set value to properties file success.");
            }

            LogUtils.info("Set value to properties file success for key '" + key + "'.");

        } catch (Exception e) {
            LogUtils.error("Cannot write property '" + key + "'", e);
        }
    }
}
