package com.mahendra.utils;

import com.mahendra.constants.FrameworkConstants;
import com.mahendra.exceptions.FrameworkException;
import net.datafaker.Faker;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class DataFakerUtils {

    private static volatile Faker faker; //English US

    // Cache reflection: class + method + jumlah argumen -> Method
    private static final Map<String, Method> METHOD_CACHE = new ConcurrentHashMap<>();

    private DataFakerUtils() {
        super();
    }

    public static Faker getFaker() {
        if (faker == null) {
            synchronized (DataFakerUtils.class) {
                if (faker == null) {
                    faker = new Faker(new Locale(FrameworkConstants.LOCATE));
                }
            }
        }
        return faker;
    }

    public static void setFaker(Faker faker) {
        DataFakerUtils.faker = faker;
    }

    public static void setLocate(String LocateName) {
        synchronized (DataFakerUtils.class) {
            faker = new Faker(new Locale(LocateName));
        }
    }

    public static String resolve(String path) {
        Object value = resolveValue(path);
        return value == null ? "" : String.valueOf(value);
    }

    public static Object resolveValue(String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        String spec = path.trim();
        String rawArgs = null;

        int open = spec.indexOf('(');
        if (open >= 0 && spec.endsWith(")")) {
            rawArgs = spec.substring(open + 1, spec.length() - 1).trim();
            spec = spec.substring(0, open).trim();
        }

        String[] segments = spec.split("\\.");
        if (segments.length == 0) {
            throw new FrameworkException("Invalid faker path: " + path);
        }

        Object target = getFaker();
        Object result = null;

        for (int i = 0; i < segments.length; i++) {
            boolean lastSegment = (i == segments.length - 1);
            Object[] args = (lastSegment && rawArgs != null && !rawArgs.isEmpty())
                    ? parseArgs(rawArgs)
                    : new Object[0];

            Method method = findMethod(target.getClass(), segments[i], args.length, args);
            try {
                method.setAccessible(true);
                result = method.invoke(target, args);
            } catch (ReflectiveOperationException e) {
                throw new FrameworkException("Cannot invoke faker path '" + path + "'", e);
            }
            target = result;
        }
        return result;
    }

    public static boolean supports(String path) {
        try {
            resolveValue(path);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static java.util.List<String> listMethods(String provider) {
        Object providerInstance = findMethod(getFaker().getClass(), provider, 0) == null
                ? null
                : invokeNoArg(getFaker(), provider);
        if (providerInstance == null) {
            return java.util.List.of();
        }
        return java.util.Arrays.stream(providerInstance.getClass().getMethods())
                .map(Method::getName)
                .distinct()
                .sorted()
                .toList();
    }

    private static Object invokeNoArg(Object target, String methodName) {
        Method method = findMethod(target.getClass(), methodName, 0);
        if (method == null) {
            return null;
        }
        try {
            method.setAccessible(true);
            return method.invoke(target);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }


    private static Method findMethod(Class<?> type, String methodName, int argCount) {
        return findMethod(type, methodName, argCount, null);
    }

    private static Method findMethod(Class<?> type, String methodName, int argCount, Object[] args) {
        String key = type.getName() + "#" + methodName + "/" + argCount + "/" + describeArgs(args);
        Method cached = METHOD_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        Method best = null;
        int bestScore = -1;
        for (Method method : type.getMethods()) {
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
            throw new FrameworkException("Faker method not found: " + methodName
                    + " (arg: " + argCount + ") on " + type.getSimpleName()
                    + ". Available: " + availableOverloads(type, methodName));
        }
        METHOD_CACHE.put(key, best);
        return best;
    }

    /**
     * Daftar overload yang tersedia untuk method tertentu, agar pesan error informatif.
     */
    private static String availableOverloads(Class<?> type, String methodName) {
        return java.util.Arrays.stream(type.getMethods())
                .filter(m -> m.getName().equalsIgnoreCase(methodName))
                .map(m -> m.getName() + "(" + java.util.Arrays.stream(m.getParameterTypes())
                        .map(Class::getSimpleName).reduce((a, b) -> a + ", " + b).orElse("") + ")")
                .distinct()
                .sorted()
                .reduce((a, b) -> a + ", " + b)
                .orElse("(tidak ada)");
    }

    /**
     * -1 = tidak kompatibel, 0 = kompatibel via konversi, 2 = tipe persis.
     */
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

    private static Object[] parseArgs(String rawArgs) {
        if (rawArgs.isEmpty()) {
            return new Object[0];
        }
        String[] parts = rawArgs.split(",");
        Object[] args = new Object[parts.length];
        for (int i = 0; i < parts.length; i++) {
            args[i] = coerce(parts[i].trim());
        }
        return args;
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
