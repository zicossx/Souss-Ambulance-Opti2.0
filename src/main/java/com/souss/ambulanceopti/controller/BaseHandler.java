package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.exception.AppException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public abstract class BaseHandler implements HttpHandler {

    @Override
    public final void handle(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange);

        // Préflight CORS
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        try {
            handleInternal(exchange);
        } catch (AppException e) {
            int code = e.getStatusCode() > 0 ? e.getStatusCode() : 400;
            writeJson(exchange, code, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        } catch (IllegalArgumentException e) {
            int code = looksLikeNotFound(e) ? 404 : 400;
            writeJson(exchange, code, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        } catch (IllegalStateException e) {
            writeJson(exchange, 400, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        } catch (SQLException e) {
            e.printStackTrace();
            writeJson(exchange, 500, "{\"error\":\"Database error\"}");
        } catch (Exception e) {
            writeJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        } finally {
            exchange.close();
        }
    }

    protected abstract void handleInternal(HttpExchange exchange) throws Exception;

    protected static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    protected static void writeJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    protected static void addCorsHeaders(HttpExchange exchange) {
        // Ajuste origin si tu veux être strict.
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,Authorization");
        exchange.getResponseHeaders().set("Access-Control-Max-Age", "86400");
    }

    private static boolean looksLikeNotFound(IllegalArgumentException e) {
        String msg = e.getMessage();
        if (msg == null) return false;
        String lower = msg.toLowerCase();
        return lower.contains("introuvable") || lower.contains("not found");
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
