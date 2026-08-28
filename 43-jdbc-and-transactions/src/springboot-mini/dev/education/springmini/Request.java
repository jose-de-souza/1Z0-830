package dev.education.springmini;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Request {
    private static final int MAX_BODY_BYTES = 65_536;
    private final HttpExchange exchange;
    private Map<String, String> pathVariables = Map.of();
    private Map<String, String> form;
    private Map<String, String> query;
    private String body;

    Request(HttpExchange exchange) {
        this.exchange = exchange;
    }

    void pathVariables(Map<String, String> values) {
        pathVariables = Map.copyOf(values);
    }

    public String pathVariable(String name) {
        return required(pathVariables, name, "path variable");
    }

    public String queryValue(String name, boolean required, String defaultValue) {
        String value = queryValues().get(name);
        if (value == null || value.isBlank()) {
            if (required && defaultValue.isEmpty()) throw new IllegalArgumentException("Missing query parameter: " + name);
            return defaultValue;
        }
        return value.strip();
    }

    public String formValue(String name, boolean required, String defaultValue) {
        String value = formValues().get(name);
        if (value == null || value.isBlank()) {
            if (required && defaultValue.isEmpty()) throw new IllegalArgumentException("Missing form field: " + name);
            return defaultValue;
        }
        return value.strip();
    }

    public String requiredFormValue(String name) {
        return formValue(name, true, "");
    }

    public String body() {
        if (body == null) body = readBody();
        return body;
    }

    private Map<String, String> formValues() {
        if (form == null) form = decode(body());
        return form;
    }

    private Map<String, String> queryValues() {
        if (query == null) query = decode(exchange.getRequestURI().getRawQuery());
        return query;
    }

    private String readBody() {
        try {
            byte[] bytes = exchange.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
            if (bytes.length > MAX_BODY_BYTES) throw new IllegalArgumentException("Request body exceeds " + MAX_BODY_BYTES + " bytes");
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Cannot read request body", exception);
        }
    }

    private static Map<String, String> decode(String encoded) {
        Map<String, String> values = new LinkedHashMap<>();
        if (encoded == null || encoded.isEmpty()) return values;
        for (String pair : encoded.split("&")) {
            String[] parts = pair.split("=", 2);
            String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length == 2 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            values.put(name, value);
        }
        return values;
    }

    private static String required(Map<String, String> values, String name, String kind) {
        String value = values.get(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing " + kind + ": " + name);
        return value;
    }
}
