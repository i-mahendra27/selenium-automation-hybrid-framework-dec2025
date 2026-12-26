package com.mahendra.reports;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import io.restassured.filter.Filter;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.hamcrest.Matcher;
import org.hamcrest.StringDescription;

import java.io.ByteArrayInputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/** Turns the requests and assertions of the API tests into readable Allure steps, without passwords and tokens. */
public final class ApiReport {

    private static final int MAX_LENGTH = 120;
    /** Readable names of the paths that are not a field. */
    private static final Map<String, String> NAMES = Map.of("", "response body", "size()", "number of fields");

    private ApiReport() {
    }

    /** One step per request, with the JSON bodies attached. The assertions on its response become steps too. */
    public static Filter filter() {
        return (request, responseSpec, context) -> {
            URI uri = URI.create(request.getURI());
            String name = request.getMethod() + " " + uri.getPath() + (uri.getQuery() == null ? "" : "?" + uri.getQuery());
            return Allure.step(name, step -> {
                step.parameter("URL", request.getURI());
                if (request.getBody() != null) {
                    attach("Request - " + name, request.getBody().toString());
                }
                Response response = context.next(request, responseSpec);
                step.parameter("Status", response.statusLine());
                step.parameter("Time", response.time() + " ms");
                attach("Response - " + name, response.asString());
                return withSteps(Response.class, response, response);
            });
        };
    }

    /** Runs an assertion as a step that shows the expected and the actual value. */
    public static void verify(String name, Object expected, Object actual, Runnable assertion) {
        Allure.step(shorten(mask("Verify " + name)), step -> {
            step.parameter("Expected", format(expected));
            step.parameter("Actual", format(actual));
            try {
                assertion.run();
            } catch (AssertionError error) {
                // The message can hold the complete body, so the original error is not kept as the cause
                AssertionError masked = new AssertionError(mask(error.getMessage()));
                masked.setStackTrace(error.getStackTrace());
                throw masked;
            }
        });
    }

    /** Hides the values of the password and token fields, in JSON as well as in Java text such as {password=abc}. */
    public static String mask(String text) {
        return text == null ? null : text
                .replaceAll("(?i)(\"(?:password|token)\"\\s*:\\s*)(?:\"(?:\\\\.|[^\"\\\\])*\"|[^\\s,}\\]]+)", "$1\"***\"")
                .replaceAll("(?i)\\b(password|token)=[^,}\\])]*", "$1=***");
    }

    private static void attach(String name, String body) {
        String text;
        String type = "application/json";
        try {
            text = new JsonPath(body).prettify();
        } catch (RuntimeException notJson) {
            text = body.isEmpty() ? "(empty body)" : body;
            type = "text/plain";
        }
        Allure.getLifecycle().addAttachment(name, type,
                new ByteArrayInputStream(mask(text).getBytes(StandardCharsets.UTF_8)),
                AttachmentOptions.withFileExtension(type.endsWith("json") ? "json" : "txt"));
    }

    /**
     * Wraps the response so that statusCode(...) and body(...) report a step. The body(...) variants with a list of
     * arguments still run their assertion, but do not report a step.
     */
    private static <T> T withSteps(Class<T> type, T target, Response response) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            Supplier<Object> call = () -> invoke(target, method, args);
            Object result;
            if (type != ValidatableResponse.class || args == null) {
                result = call.get();
            } else if (method.getName().equals("statusCode")) {
                String expected = args[0] instanceof Matcher<?> matcher ? describe(matcher) : args[0].toString();
                verify("status code is " + expected, expected, response.statusCode(), call::get);
                result = target;
            } else if (method.getName().equals("body") && args[0] instanceof Matcher<?> matcher) {
                verifyBody("response body", matcher, response.asString(), call);
                result = target;
            } else if (method.getName().equals("body") && args[0] instanceof String path && args[1] instanceof Matcher<?> matcher) {
                verifyBody(NAMES.getOrDefault(path, path), matcher, valueAt(response, path), call);
                result = target;
            } else {
                result = call.get();
            }
            return result instanceof ValidatableResponse validatable
                    ? withSteps(ValidatableResponse.class, validatable, response) : result;
        }));
    }

    private static void verifyBody(String field, Matcher<?> matcher, Object actual, Supplier<Object> call) {
        if (matcher.getClass().getSimpleName().equals("JsonSchemaValidator")) {
            verify("response body matches the JSON schema", "matches the schema",
                    matcher.matches(actual) ? "matches the schema" : "does not match the schema", call::get);
            return;
        }
        String expected = describe(matcher);
        String name = expected.startsWith("every item is ")
                ? "every " + field + expected.substring("every item".length())
                : field + (expected.matches("\\d+ items|the items .*") ? " holds " : " is ") + expected;
        verify(name, expected.replaceAll("^\"([^\"]*)\"$", "$1"), actual, call::get);
    }

    private static Object invoke(Object target, Method method, Object[] args) {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Error error) {
                throw error;
            }
            if (e.getCause() instanceof RuntimeException exception) {
                throw exception;
            }
            throw new IllegalStateException(e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object valueAt(Response response, String path) {
        try {
            return response.jsonPath().get(path);
        } catch (RuntimeException e) {
            return "not available: " + response.asString();
        }
    }

    /** Hamcrest writes numbers as {@code <5>} and has technical names for collections and types. */
    private static String describe(Matcher<?> matcher) {
        return StringDescription.toString(matcher)
                .replaceAll("<([^<>]*)>", "$1")
                .replaceAll("^a collection with size (\\d+)$", "$1 items")
                .replaceAll("^iterable with items ", "the items ")
                .replace("java.lang.", "");
    }

    private static String format(Object value) {
        if (value instanceof Collection<?> items
                && items.stream().allMatch(item -> item instanceof Map || item instanceof List)) {
            return items.size() + " items";
        }
        String text = Objects.toString(value);
        return text.isEmpty() ? "(empty)" : shorten(mask(text));
    }

    private static String shorten(String text) {
        return text.length() <= MAX_LENGTH ? text : text.substring(0, MAX_LENGTH) + "...";
    }
}
