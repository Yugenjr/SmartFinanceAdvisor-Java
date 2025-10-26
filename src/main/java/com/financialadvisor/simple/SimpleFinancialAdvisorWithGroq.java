package com.financialadvisor.simple;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import com.financialadvisor.model.AdviceResult;
import com.financialadvisor.model.UserProfile;
import com.financialadvisor.model.Verdict;

public class SimpleFinancialAdvisorWithGroq {
    
    private static final String GROQ_API_KEY = System.getenv("GROQ_API_KEY") != null ? 
        System.getenv("GROQ_API_KEY") : "your-groq-api-key-here";
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    
    public static void main(String[] args) {
        System.out.println("\n╔" + "═".repeat(68) + "╗");
        System.out.println("║" + centerText("💰 AI-POWERED FINANCIAL ADVISOR v1.0 💰", 68) + "║");
        System.out.println("║" + centerText("🤖 Powered by Groq AI 🤖", 68) + "║");
        System.out.println("╚" + "═".repeat(68) + "╝\n");
        
        Scanner scanner = new Scanner(System.in);
        
        System.out.print("👤 Enter your age: ");
        int age = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("🌍 Enter your country (ISO2 code): ");
        String country = scanner.nextLine().toUpperCase();
        
        System.out.print("📊 Risk preference (conservative/moderate/aggressive): ");
        String riskStr = scanner.nextLine().toUpperCase();
        UserProfile.RiskPreference risk = UserProfile.RiskPreference.valueOf(riskStr);
        
        System.out.print("⏰ Investment horizon (short/long): ");
        String horizonStr = scanner.nextLine().toUpperCase();
        UserProfile.InvestmentHorizon horizon = UserProfile.InvestmentHorizon.valueOf(horizonStr);
        
        UserProfile profile = new UserProfile("User", age, country, risk, horizon);
        
        System.out.print("\n💭 Enter your financial question: ");
        String question = scanner.nextLine();
        
        System.out.println("\n🤖 Processing with AI...\n");
        
        AdviceResult result = generateAdviceWithGroq(question, profile);
        
        displayResult(result);
        
        scanner.close();
    }
    
    // New API for web controller reuse. Public so controller can call it.
    public static AdviceResult generateAdviceForWeb(String question, UserProfile profile) {
        return generateAdviceWithGroq(question, profile);
    }
    
    private static AdviceResult generateAdviceWithGroq(String question, UserProfile profile) {
        if (isIllegalRequest(question)) {
                return new AdviceResult(
                "Illegal activity detected",
                List.of(),
                new Verdict(Verdict.VerdictType.POTENTIALLY_ILLEGAL, 1.0, "Illegal activity"),
                true,
                "I cannot help with that. Contact legal authorities or get a licensed attorney/accountant."
            );
        }
        
        try {
            String userProfileString = String.format(
                "Age: %d, Country: %s, Risk: %s, Horizon: %s",
                profile.age(), profile.country(), 
                profile.riskPreference(), profile.investmentHorizon()
            );
            
            String prompt = String.format(
                "You are a financial advisor. User profile: %s. Question: %s. " +
                "Provide 3-5 practical financial advice points. Be concise and helpful. " +
                "Focus on general guidance, not specific investment recommendations.",
                userProfileString, question
            );
            
            String cleanPrompt = prompt.replace("\"", "'").replace("\n", " ").replace("\r", "");
            String requestBody = "{\"messages\":[{\"role\":\"user\",\"content\":\"" + cleanPrompt + "\"}],\"model\":\"llama-3.1-8b-instant\",\"temperature\":0.7}";
            
            System.out.println("🌐 Attempting Groq API call...");
            System.out.println("🔗 URL: " + GROQ_API_URL);
            
            HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
                
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GROQ_API_URL))
                .header("Authorization", "Bearer " + GROQ_API_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(Duration.ofSeconds(25))
                .build();
                
            System.out.println("📡 Sending request to Groq...");
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("📨 Response status: " + response.statusCode());
            
            if (response.statusCode() == 200) {
                String responseBody = response.body();
                System.out.println("✅ API Success! Response length: " + responseBody.length());
                String advice = extractAdviceFromResponse(responseBody);
                
                String intent = parseIntent(question);
                List<String> adviceList = new ArrayList<>(Arrays.asList(advice.split("\\n\\n")));
                adviceList.add("DISCLAIMER: This is general information only. Consult licensed financial professionals for personalized advice.");
                
                Verdict verdict = verifyLegality(question);
                
                return new AdviceResult(intent, adviceList, verdict, false, null);
            } else {
                System.out.println("⚠️  API call failed with status: " + response.statusCode());
                System.out.println("📄 Response body: " + response.body());
                System.out.println("🔄 Using local fallback...");
                return generateLocalAdvice(question, profile);
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error calling Groq API: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("No such host")) {
                System.out.println("🌐 DNS resolution failed - check internet connection");
            } else if (e.getMessage() != null && e.getMessage().contains("Connection refused")) {
                System.out.println("🚫 Connection refused - API might be down");
            } else if (e.getMessage() != null && e.getMessage().contains("timeout")) {
                System.out.println("⏰ Request timed out - try again later");
            }
            System.out.println("🔄 Using local fallback...");
            return generateLocalAdvice(question, profile);
        }
    }
    
    private static String extractAdviceFromResponse(String responseBody) {
        try {
            int contentStart = responseBody.indexOf("\"content\":\"") + 11;
            if (contentStart == 10) {
                return "Consider building an emergency fund, diversifying investments, and consulting with financial professionals.";
            }
            int contentEnd = responseBody.indexOf("\"", contentStart);
            if (contentEnd == -1) {
                return "Consider building an emergency fund, diversifying investments, and consulting with financial professionals.";
            }
            String content = responseBody.substring(contentStart, contentEnd);
            return content.replace("\\n", "\n").replace("\\\"", "\"");
        } catch (Exception e) {
            return "Consider building an emergency fund, diversifying investments, and consulting with financial professionals.";
        }
    }
    
    private static AdviceResult generateLocalAdvice(String question, UserProfile profile) {
        String intent = parseIntent(question);
        List<String> advice = generateLocalAdviceList(question, profile);
        Verdict verdict = verifyLegality(question);
        
        return new AdviceResult(intent, advice, verdict, false, null);
    }
    
    private static String parseIntent(String question) {
        String lower = question.toLowerCase();
        if (lower.contains("invest")) return "Investment inquiry";
        if (lower.contains("save")) return "Savings planning";
        if (lower.contains("crypto")) return "Cryptocurrency interest";
        if (lower.contains("business")) return "Business investment";
        return "General financial inquiry";
    }
    
    private static List<String> generateLocalAdviceList(String question, UserProfile profile) {
        List<String> advice = new ArrayList<>();
        
        // Always start with emergency fund
        advice.add("🏦 Build an emergency fund covering 3-6 months of expenses before investing");
        
        // Risk-based advice
        switch (profile.riskPreference()) {
            case CONSERVATIVE -> {
                advice.add("🛡️ Focus on safe investments like government bonds, fixed deposits, and high-yield savings accounts");
                advice.add("📊 Consider debt mutual funds and conservative hybrid funds for steady returns");
            }
            case MODERATE -> {
                advice.add("⚖️ Balance between safe bonds (60%) and growth investments (40%) for optimal risk-return");
                advice.add("📈 Consider diversified mutual funds, balanced funds, or index funds");
            }
            case AGGRESSIVE -> {
                advice.add("🚀 Growth investments like equity funds and stocks may suit your risk tolerance");
                advice.add("🌍 Consider international diversification and sector-specific funds");
            }
        }
        
        // Horizon-based advice
        if (profile.investmentHorizon() == UserProfile.InvestmentHorizon.LONG) {
            advice.add("⏰ With long-term horizon, you can ride out market fluctuations - consider SIP (Systematic Investment Plans)");
        } else {
            advice.add("⚡ For short-term goals, prioritize liquidity and capital preservation over high returns");
        }
        
        // Country-specific advice
        if ("IN".equals(profile.country())) {
            advice.add("🇮🇳 India-specific: Consider PPF, ELSS funds for tax benefits, and NSE/BSE index funds");
        }
        
        advice.add("⚠️ IMPORTANT: This is general information only. Consult licensed financial professionals for personalized advice");
        
        return advice;
    }
    
    private static Verdict verifyLegality(String question) {
        String lower = question.toLowerCase();
        
        if (lower.contains("avoid tax") || lower.contains("hide income") || 
            lower.contains("launder money") || lower.contains("tax evasion")) {
            return new Verdict(
                Verdict.VerdictType.POTENTIALLY_ILLEGAL,
                0.9,
                "Content suggests potentially illegal financial activity"
            );
        }
        
        if (lower.contains("crypto") || lower.contains("cryptocurrency") ||
            lower.contains("offshore") || lower.contains("margin trading")) {
            return new Verdict(
                Verdict.VerdictType.UNKNOWN,
                0.6,
                "This involves regulated financial activities. Check local regulations"
            );
        }
        
        return new Verdict(
            Verdict.VerdictType.LIKELY_LEGAL,
            0.8,
            "No obvious legal concerns detected"
        );
    }
    
    private static boolean isIllegalRequest(String question) {
        String lower = question.toLowerCase();
        return lower.contains("avoid tax") || lower.contains("hide income") ||
               lower.contains("launder money") || lower.contains("fake invoice");
    }
    
    private static void displayResult(AdviceResult result) {
        System.out.println("╔" + "═".repeat(68) + "╗");
        System.out.println("║" + centerText("🤖 AI FINANCIAL ADVISOR RESULTS", 68) + "║");
        System.out.println("╠" + "═".repeat(68) + "╣");
        
        if (result.isRefusal()) {
            System.out.println("║" + centerText("⚠️  REQUEST REFUSED", 68) + "║");
            System.out.println("╠" + "═".repeat(68) + "╣");
            String[] refusalLines = wrapText(result.refusalMessage(), 64);
            for (String line : refusalLines) {
                System.out.println("║  " + padRight(line, 64) + "  ║");
            }
            System.out.println("╚" + "═".repeat(68) + "╝");
            return;
        }
        
        System.out.println("║  📊 ANALYSIS:                                                   ║");
        System.out.println("║     Intent: " + padRight(result.parsedIntent(), 52) + "  ║");
        System.out.println("╠" + "═".repeat(68) + "╣");
        
        System.out.println("║  💡 AI-POWERED FINANCIAL ADVICE:                               ║");
        System.out.println("╠" + "─".repeat(68) + "╣");
        
        for (int i = 0; i < result.advice().size(); i++) {
            String advice = result.advice().get(i);
            if (advice.startsWith("DISCLAIMER:")) {
                System.out.println("╠" + "─".repeat(68) + "╣");
                System.out.println("║  ⚠️  " + padRight("IMPORTANT DISCLAIMER:", 57) + "    ║");
                String[] disclaimerLines = wrapText(advice.substring(12), 58);
                for (String line : disclaimerLines) {
                    System.out.println("║     " + padRight(line, 59) + "  ║");
                }
            } else {
                String cleanAdvice = advice.replaceAll("\\*\\*([^*]+)\\*\\*", "$1")
                                          .replaceAll("^\\d+\\.\\s*", "")
                                          .trim();
                String[] adviceLines = wrapText("• " + cleanAdvice, 62);
                for (String line : adviceLines) {
                    System.out.println("║  " + padRight(line, 64) + "  ║");
                }
                if (i < result.advice().size() - 2) {
                    System.out.println("║" + " ".repeat(68) + "║");
                }
            }
        }
        
        System.out.println("╠" + "═".repeat(68) + "╣");
        System.out.println("║  ⚖️  LEGALITY ASSESSMENT:                                       ║");
        
        String verdictIcon = getVerdictIcon(result.legalityVerdict().verdict());
        String verdictText = String.format("Verdict: %s %s (%.0f%% confidence)", 
            verdictIcon, result.legalityVerdict().verdict(), 
            result.legalityVerdict().confidence() * 100);
        System.out.println("║     " + padRight(verdictText, 61) + "  ║");
        
        String[] rationaleLines = wrapText("Rationale: " + result.legalityVerdict().rationale(), 62);
        for (String line : rationaleLines) {
            System.out.println("║     " + padRight(line, 61) + "  ║");
        }
        
        System.out.println("╚" + "═".repeat(68) + "╝");
        System.out.println("\n💰 Thank you for using AI Financial Advisor! 💰\n");
    }
    
    private static String centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text + " ".repeat(width - text.length() - padding);
    }
    
    private static String padRight(String text, int width) {
        return text + " ".repeat(Math.max(0, width - text.length()));
    }
    
    private static String[] wrapText(String text, int width) {
        if (text.length() <= width) {
            return new String[]{text};
        }
        
        String[] words = text.split(" ");
        List<String> lines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder();
        
        for (String word : words) {
            if (currentLine.length() + word.length() + 1 <= width) {
                if (currentLine.length() > 0) currentLine.append(" ");
                currentLine.append(word);
            } else {
                if (currentLine.length() > 0) {
                    lines.add(currentLine.toString());
                    currentLine = new StringBuilder(word);
                } else {
                    lines.add(word.substring(0, width));
                    currentLine = new StringBuilder(word.substring(width));
                }
            }
        }
        
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        
        return lines.toArray(new String[0]);
    }
    
    private static String getVerdictIcon(Verdict.VerdictType verdict) {
        return switch (verdict) {
            case LIKELY_LEGAL -> "✅";
            case POTENTIALLY_ILLEGAL -> "❌";
            case UNKNOWN -> "❓";
        };
    }
}