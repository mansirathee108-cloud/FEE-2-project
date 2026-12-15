package com.oakridge.util;

import java.lang.reflect.Field;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonUtil {
    private static final Pattern STRING_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern INT_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(-?\\d+)");
    private static final Pattern BOOLEAN_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(true|false)");

    public static String toJson(Object obj) {
        if (obj == null) return "null";
        if (obj instanceof String) return "\"" + escape((String) obj) + "\"";
        if (obj instanceof Number || obj instanceof Boolean) return obj.toString();
        if (obj instanceof List) {
            List<?> list = (List<?>) obj;
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(toJson(list.get(i)));
            }
            sb.append("]");
            return sb.toString();
        }
        if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) sb.append(",");
                first = false;
                sb.append("\"").append(escape(entry.getKey().toString())).append("\":");
                sb.append(toJson(entry.getValue()));
            }
            sb.append("}");
            return sb.toString();
        }
        if (obj.getClass().isArray()) {
            StringBuilder sb = new StringBuilder("[");
            int len = java.lang.reflect.Array.getLength(obj);
            for (int i = 0; i < len; i++) {
                if (i > 0) sb.append(",");
                sb.append(toJson(java.lang.reflect.Array.get(obj, i)));
            }
            sb.append("]");
            return sb.toString();
        }
        StringBuilder sb = new StringBuilder("{");
        Field[] fields = obj.getClass().getDeclaredFields();
        boolean first = true;
        for (Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(obj);
                if (value != null) {
                    if (!first) sb.append(",");
                    first = false;
                    sb.append("\"").append(field.getName()).append("\":");
                    sb.append(toJson(value));
                }
            } catch (IllegalAccessException ignored) {}
        }
        sb.append("}");
        return sb.toString();
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            T obj = clazz.getDeclaredConstructor().newInstance();
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                Class<?> type = field.getType();
                if (type == String.class) {
                    String val = extractString(json, fieldName);
                    if (val != null) field.set(obj, val);
                } else if (type == int.class || type == Integer.class) {
                    int val = extractInt(json, fieldName);
                    field.set(obj, val);
                } else if (type == long.class || type == Long.class) {
                    long val = extractLong(json, fieldName);
                    field.set(obj, val);
                } else if (type == boolean.class || type == Boolean.class) {
                    boolean val = extractBoolean(json, fieldName);
                    field.set(obj, val);
                }
            }
            return obj;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse JSON", e);
        }
    }

    public static String extractString(String json, String key) {
        Matcher m = STRING_PATTERN.matcher(json);
        while (m.find()) {
            if (m.group(1).equals(key)) {
                return m.group(2);
            }
        }
        return null;
    }

    public static int extractInt(String json, String key) {
        Matcher m = INT_PATTERN.matcher(json);
        while (m.find()) {
            if (m.group(1).equals(key)) {
                return Integer.parseInt(m.group(2));
            }
        }
        return 0;
    }

    public static long extractLong(String json, String key) {
        Matcher m = INT_PATTERN.matcher(json);
        while (m.find()) {
            if (m.group(1).equals(key)) {
                return Long.parseLong(m.group(2));
            }
        }
        return 0L;
    }

    public static boolean extractBoolean(String json, String key) {
        Matcher m = BOOLEAN_PATTERN.matcher(json);
        while (m.find()) {
            if (m.group(1).equals(key)) {
                return Boolean.parseBoolean(m.group(2));
            }
        }
        return false;
    }

    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}