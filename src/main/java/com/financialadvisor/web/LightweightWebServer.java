package com.financialadvisor.web;

import com.sun.net.httpserver.HttpServer;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;

import com.financialadvisor.model.UserProfile;
import com.financialadvisor.model.AdviceResult;
import com.financialadvisor.simple.SimpleFinancialAdvisorWithGroq;

public class LightweightWebServer {
    public static void main(String[] args) throws Exception {
        int port = 9090;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        Path staticRoot = Paths.get("src/main/resources/static").toAbsolutePath().normalize();

        server.createContext("/", exchange -> {
            try {
                String path = exchange.getRequestURI().getPath();
                if (path.equals("/")) path = "/index.html";

                Path file = staticRoot.resolve(path.substring(1)).normalize();
                if (!file.startsWith(staticRoot) || !Files.exists(file)) {
                    byte[] notFound = "404 Not Found".getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(404, notFound.length);
                    try (OutputStream os = exchange.getResponseBody()) { os.write(notFound); }
                    return;
                }

                String contentType = guessContentType(file.toString());
                byte[] bytes = Files.readAllBytes(file);
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
            } catch (Exception e) {
                byte[] err = ("500 " + e.getMessage()).getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(500, err.length);
                try (OutputStream os = exchange.getResponseBody()) { os.write(err); }
            }
        });

        server.createContext("/api/advice", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            try {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                System.out.println("📨 Received request: " + body);
                
                String question = extractString(body, "question");
                int age = extractInt(body, "age");
                String country = extractString(body, "country");
                String risk = extractString(body, "riskPreference");
                String horizon = extractString(body, "horizon");

                if (country == null) country = "IN";
                if (risk == null) risk = "MODERATE";
                if (horizon == null) horizon = "LONG";
                if (question == null) question = "General financial advice";

                System.out.println("🔍 Parsed - Age: " + age + ", Country: " + country + ", Risk: " + risk + ", Horizon: " + horizon);
                System.out.println("❓ Question: " + question);

                UserProfile.RiskPreference riskPref;
                UserProfile.InvestmentHorizon invH;
                try {
                    riskPref = UserProfile.RiskPreference.valueOf(risk.toUpperCase());
                } catch (Exception ex) { riskPref = UserProfile.RiskPreference.MODERATE; }
                try {
                    invH = UserProfile.InvestmentHorizon.valueOf(horizon.toUpperCase());
                } catch (Exception ex) { invH = UserProfile.InvestmentHorizon.LONG; }

                UserProfile profile = new UserProfile("WebUser", age, country.toUpperCase(), riskPref, invH);
                
                System.out.println("🤖 Calling AI advisor...");
                AdviceResult result = SimpleFinancialAdvisorWithGroq.generateAdviceForWeb(question, profile);
                System.out.println("✅ Got result: " + result.parsedIntent());

                String json = adviceResultToJson(result);
                System.out.println("📤 Sending JSON response");
                
                byte[] resp = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.sendResponseHeaders(200, resp.length);
                try (OutputStream os = exchange.getResponseBody()) { os.write(resp); }
                
            } catch (Exception e) {
                System.out.println("❌ Error in API endpoint: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                e.printStackTrace();
                
                String errorJson = "{\"error\":\"Server error: " + e.getMessage() + "\"}";
                byte[] errorResp = errorJson.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
                exchange.sendResponseHeaders(500, errorResp.length);
                try (OutputStream os = exchange.getResponseBody()) { os.write(errorResp); }
            }
        });

        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("Lightweight server started: http://localhost:" + port);
    }

    private static String guessContentType(String file) {
        if (file.endsWith(".html")) return "text/html; charset=utf-8";
        if (file.endsWith(".css")) return "text/css; charset=utf-8";
        if (file.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (file.endsWith(".png")) return "image/png";
        if (file.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private static String extractString(String json, String key) {
        try {
            int idx = json.indexOf('"' + key + '"');
            if (idx == -1) return null;
            int colon = json.indexOf(':', idx);
            int firstQuote = json.indexOf('"', colon);
            if (firstQuote == -1) return null;
            int secondQuote = json.indexOf('"', firstQuote + 1);
            if (secondQuote == -1) return null;
            return json.substring(firstQuote + 1, secondQuote);
        } catch (Exception e) { return null; }
    }

    private static int extractInt(String json, String key) {
        try {
            int idx = json.indexOf('"' + key + '"');
            if (idx == -1) return 0;
            int colon = json.indexOf(':', idx);
            int start = colon + 1;
            while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;
            int end = start;
            while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) end++;
            return Integer.parseInt(json.substring(start, end));
        } catch (Exception e) { return 0; }
    }

    private static String adviceResultToJson(AdviceResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        sb.append("\"parsedIntent\":").append(quote(r.parsedIntent())).append(',');
        sb.append("\"advice\":[");
        for (int i = 0; i < r.advice().size(); i++) {
            sb.append(quote(r.advice().get(i)));
            if (i < r.advice().size() - 1) sb.append(',');
        }
        sb.append(']').append(',');
        sb.append("\"legalityVerdict\":{");
        sb.append("\"verdict\":").append(quote(r.legalityVerdict().verdict().toString())).append(',');
        sb.append("\"confidence\":").append(r.legalityVerdict().confidence()).append(',');
        sb.append("\"rationale\":").append(quote(r.legalityVerdict().rationale()));
        sb.append('}').append(',');
        sb.append("\"isRefusal\":").append(r.isRefusal()).append(',');
        sb.append("\"refusalMessage\":").append(r.refusalMessage() == null ? "null" : quote(r.refusalMessage()));
        sb.append('}');
        return sb.toString();
    }

    private static String quote(String s) {
        if (s == null) return "null";
        return '"' + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + '"';
    }
}
