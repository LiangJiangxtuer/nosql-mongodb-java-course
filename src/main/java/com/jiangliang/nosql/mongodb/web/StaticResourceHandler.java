package com.jiangliang.nosql.mongodb.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 读取 resources/web 下的静态页面资源。
 */
class StaticResourceHandler implements HttpHandler {
    private static final Map<String, String> CONTENT_TYPES = Map.of(
        ".html", "text/html; charset=utf-8",
        ".css", "text/css; charset=utf-8",
        ".js", "application/javascript; charset=utf-8",
        ".svg", "image/svg+xml; charset=utf-8"
    );

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path == null || path.equals("/") || path.isBlank()) {
            path = "/index.html";
        }
        if (path.contains("..")) {
            send404(exchange);
            return;
        }
        String resourceName = "/web" + path;
        try (InputStream input = StaticResourceHandler.class.getResourceAsStream(resourceName)) {
            if (input == null) {
                send404(exchange);
                return;
            }
            byte[] bytes = input.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", contentType(path));
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
        } finally {
            exchange.close();
        }
    }

    private String contentType(String path) {
        return CONTENT_TYPES.entrySet().stream()
            .filter(entry -> path.endsWith(entry.getKey()))
            .map(Map.Entry::getValue)
            .findFirst()
            .orElse("application/octet-stream");
    }

    private void send404(HttpExchange exchange) throws IOException {
        byte[] bytes = "资源不存在".getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(404, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
