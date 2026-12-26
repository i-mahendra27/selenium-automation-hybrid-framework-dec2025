package com.listeners;

import com.mahendra.annotations.FrameworkAnnotation;
import com.mahendra.enums.CategoryType;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;
import org.testng.annotations.Ignore;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Stream;

/**
 * Registers {@link Retry} as the retry analyzer for every test, turns the categories of
 * {@link FrameworkAnnotation} into TestNG groups ({@code -Dgroups=SMOKE}) and preserves the
 * {@code @Ignore} semantics that TestNG's default annotation transformer provides.
 *
 * <p>This class is wired into TestNG through
 * {@code META-INF/services/org.testng.ITestNGListener}, because {@code IAnnotationTransformer}
 * is only picked up by TestNG when it is registered as a listener.
 */
public class AnnotationTransformer implements IAnnotationTransformer {

    /** Fully qualified name of TestNG's internal "no retry" placeholder. */
    private static final String DISABLED_RETRY_ANALYZER =
            "org.testng.internal.annotations.DisabledRetryAnalyzer";

    @Override
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        applyRetryAnalyzer(annotation);
        applyIgnore(annotation, testClass, testMethod);
        applyCategoryGroups(annotation, testMethod);
    }

    /**
     * Adds every category of {@link FrameworkAnnotation} to the groups the test already declares.
     */
    private void applyCategoryGroups(ITestAnnotation annotation, Method testMethod) {
        FrameworkAnnotation metadata = (testMethod == null) ? null : testMethod.getAnnotation(FrameworkAnnotation.class);
        if (metadata == null) {
            return;
        }
        annotation.setGroups(Stream.concat(
                Arrays.stream(annotation.getGroups()),
                Arrays.stream(metadata.category()).map(CategoryType::name)).distinct().toArray(String[]::new));
    }

    /**
     * Attaches {@link Retry} unless the test already declares its own retry analyzer.
     */
    private void applyRetryAnalyzer(ITestAnnotation annotation) {
        Class<?> retryAnalyzer = annotation.getRetryAnalyzerClass();
        if (retryAnalyzer == null || DISABLED_RETRY_ANALYZER.equals(retryAnalyzer.getName())) {
            annotation.setRetryAnalyzer(Retry.class);
        }
    }

    /**
     * Re-implements TestNG's default behaviour for {@code @Ignore} on a method, a class and a
     * package, which would otherwise be lost when this transformer replaces the default one.
     */
    private void applyIgnore(ITestAnnotation annotation, Class testClass, Method testMethod) {
        if (!annotation.getEnabled()) {
            return;
        }
        if (testMethod != null) {
            applyIgnore(annotation, testMethod.getAnnotation(Ignore.class));
        }
        Class<?> owningClass = (testMethod != null) ? testMethod.getDeclaringClass() : testClass;
        applyIgnore(annotation, owningClass);
        if (testClass != null && !testClass.equals(owningClass)) {
            applyIgnore(annotation, testClass);
        }
        applyIgnoreToPackage(annotation, owningClass);
    }

    private void applyIgnore(ITestAnnotation annotation, Class<?> annotatedClass) {
        if (annotatedClass == null) {
            return;
        }
        applyIgnore(annotation, annotatedClass.getAnnotation(Ignore.class));
    }

    @SuppressWarnings("removal")
    private void applyIgnoreToPackage(ITestAnnotation annotation, Class<?> annotatedClass) {
        if (annotatedClass == null) {
            return;
        }
        String packageName = annotatedClass.getPackageName();
        while (!packageName.isEmpty()) {
            Package pkg = Package.getPackage(packageName);
            if (pkg != null) {
                applyIgnore(annotation, pkg.getAnnotation(Ignore.class));
            }
            int lastDot = packageName.lastIndexOf('.');
            packageName = lastDot < 0 ? "" : packageName.substring(0, lastDot);
        }
    }

    private void applyIgnore(ITestAnnotation annotation, Ignore ignore) {
        if (ignore == null) {
            return;
        }
        annotation.setEnabled(false);
        if (ignore.value().isEmpty()) {
            return;
        }
        String description = annotation.getDescription();
        annotation.setDescription(ignore.value() + (description == null || description.isEmpty() ? "" : ": " + description));
    }
}
