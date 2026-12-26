package com.mahendra.utils;

import com.mahendra.exceptions.FrameworkException;

import java.lang.reflect.Method;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.mahendra.utils.DataFakerUtils.getFaker;

public class DataGenerateUtils {
    private DataGenerateUtils() {
        super();
    }

    private static final String AB = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static SecureRandom random = new SecureRandom();

    // Cache reflection untuk method generator
    private static final Map<String, Method> METHOD_CACHE = new ConcurrentHashMap<>();

    // Placeholder di dalam cell Excel: {{faker:name.firstName}} atau {{gen:randomString(10)}}
    private static final Pattern PLACEHOLDER_PATTERN =
            Pattern.compile("\\{\\{\\s*(faker|gen)\\s*:\\s*([^}]+?)\\s*}}");

    public static String randomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(AB.charAt(random.nextInt(AB.length())));
        }
        return sb.toString();
    }

    public static String randomStringHexToken(int byteLength) {
        SecureRandom secureRandom = new SecureRandom();
        byte[] token = new byte[byteLength];
        secureRandom.nextBytes(token);
        return new BigInteger(1, token).toString(16); // Hexadecimal encoding
    }

    public static String randomStringUUID() {
        String uuid = UUID.randomUUID().toString();
        return uuid;
    }

    public static int randomNumberIntFromTo(int from, int to) {
        int random_int = (int) Math.floor(Math.random() * (to - from + 1) + from);
        return random_int;
    }


    public static Object generate(String methodName, Object... args) {
        Method method = findGenerator(methodName, args.length, args);
        try {
            method.setAccessible(true);
            return method.invoke(null, args);
        } catch (ReflectiveOperationException e) {
            throw new FrameworkException("Cannot invoke generator: " + methodName, e);
        }
    }

    /**
     * Convenience: generate String version
     */
    public static String generateString(String methodName, Object... args) {
        Object value = generate(methodName, args);
        return value == null ? "" : String.valueOf(value);
    }

    /**
     * Resolve placeholder
     * Contoh input : "user_{{faker:name.username}} / {{gen:randomString(6)}}"
     * Contoh output: "user_jsmith88 / aF3kZ9"
     *
     * Prefix:
     *   faker: -> DataFakerUtils (contoh: name.firstName, internet.emailAddress)
     *   gen:   -> DataGenerateUtils (contoh: randomString(10), randomNumberIntFromTo(1,5))
     */
    public static String resolvePlaceholders(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String type = matcher.group(1).toLowerCase();
            String expression = matcher.group(2).trim();
            String replacement = "faker".equals(type)
                    ? DataFakerUtils.resolve(expression)
                    : resolveGenerator(expression);
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }


    private static String resolveGenerator(String expression) {
        String methodName = expression;
        Object[] args = new Object[0];

        int open = expression.indexOf('(');
        if (open >= 0 && expression.endsWith(")")) {
            methodName = expression.substring(0, open).trim();
            String rawArgs = expression.substring(open + 1, expression.length() - 1).trim();
            if (!rawArgs.isEmpty()) {
                String[] parts = rawArgs.split(",");
                args = new Object[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    args[i] = coerce(parts[i].trim());
                }
            }
        }
        return generateString(methodName, args);
    }

    private static Method findGenerator(String methodName, int argCount) {
        return findGenerator(methodName, argCount, null);
    }

    private static Method findGenerator(String methodName, int argCount, Object[] args) {
        String key = "gen#" + methodName + "/" + argCount + "/" + describeArgs(args);
        Method cached = METHOD_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        Method best = null;
        int bestScore = -1;
        for (Method method : DataGenerateUtils.class.getDeclaredMethods()) {
            if (!method.getName().equalsIgnoreCase(methodName)) {
                continue;
            }
            if (method.getParameterCount() != argCount) {
                continue;
            }
            int score = args == null ? 0 : compatibilityScore(method.getParameterTypes(), args);
            if (score < 0) {
                continue;
            }
            if (score > bestScore) {
                bestScore = score;
                best = method;
            }
        }
        if (best == null) {
            throw new FrameworkException("Generator not found: " + methodName + " (arg: " + argCount + ")");
        }
        METHOD_CACHE.put(key, best);
        return best;
    }


    private static int compatibilityScore(Class<?>[] paramTypes, Object[] args) {
        int score = 0;
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> paramType = paramTypes[i];
            Object arg = args[i];
            if (arg == null) {
                if (paramType.isPrimitive()) {
                    return -1;
                }
                continue;
            }
            Class<?> argType = arg.getClass();
            if (paramType.equals(argType)) {
                score += 2;
            } else if (isWidening(paramType, argType)) {
                score += 1;
            } else {
                return -1;
            }
        }
        return score;
    }

    private static boolean isWidening(Class<?> paramType, Class<?> argType) {
        if (paramType == int.class) {
            return argType == Integer.class;
        }
        if (paramType == long.class) {
            return argType == Integer.class || argType == Long.class;
        }
        if (paramType == double.class) {
            return argType == Double.class || argType == Integer.class;
        }
        if (paramType == float.class) {
            return argType == Float.class || argType == Double.class || argType == Integer.class;
        }
        if (paramType == boolean.class) {
            return argType == Boolean.class;
        }
        if (paramType == String.class) {
            return argType == String.class;
        }
        return paramType.isAssignableFrom(argType);
    }

    private static String describeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Object arg : args) {
            sb.append(arg == null ? "null" : arg.getClass().getSimpleName()).append(",");
        }
        return sb.toString();
    }

    private static Object coerce(String value) {
        if (value.isEmpty()) {
            return "";
        }
        String unquoted = value.replaceAll("^[\"']|[\"']$", "");
        try {
            if (unquoted.matches("-?\\d+")) {
                return Integer.parseInt(unquoted);
            }
            if (unquoted.matches("-?\\d*\\.\\d+")) {
                return Double.parseDouble(unquoted);
            }
        } catch (NumberFormatException ignored) {
            // fall through ke String
        }
        if ("true".equalsIgnoreCase(unquoted) || "false".equalsIgnoreCase(unquoted)) {
            return Boolean.parseBoolean(unquoted);
        }
        return unquoted;
    }
}
