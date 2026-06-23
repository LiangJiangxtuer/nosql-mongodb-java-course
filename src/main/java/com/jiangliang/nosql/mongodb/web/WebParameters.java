package com.jiangliang.nosql.mongodb.web;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Web 层查询参数解析工具。
 */
public final class WebParameters {
    private WebParameters() {
    }

    public static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> params = new LinkedHashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return params;
        }
        for (String pair : rawQuery.split("&")) {
            if (pair.isBlank()) {
                continue;
            }
            int equalsIndex = pair.indexOf('=');
            String rawKey = equalsIndex >= 0 ? pair.substring(0, equalsIndex) : pair;
            String rawValue = equalsIndex >= 0 ? pair.substring(equalsIndex + 1) : "";
            params.put(decode(rawKey), decode(rawValue));
        }
        return params;
    }

    public static int intParam(Map<String, String> params, String key, int defaultValue, int min, int max) {
        String value = params.get(key);
        int parsed = defaultValue;
        if (value != null && !value.isBlank()) {
            try {
                parsed = Integer.parseInt(value.trim());
            } catch (NumberFormatException ignored) {
                parsed = defaultValue;
            }
        }
        return Math.min(Math.max(parsed, min), max);
    }

    public static String stringParam(Map<String, String> params, String key, String defaultValue) {
        String value = params.get(key);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
