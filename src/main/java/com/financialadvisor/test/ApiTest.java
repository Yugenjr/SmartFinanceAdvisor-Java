package com.financialadvisor.test;

import com.financialadvisor.model.AdviceResult;
import com.financialadvisor.model.UserProfile;
import com.financialadvisor.simple.SimpleFinancialAdvisorWithGroq;

public class ApiTest {
    public static void main(String[] args) {
        System.out.println("🧪 Testing API Response vs Fallback...\n");
        
        // Create a test profile
        UserProfile testProfile = new UserProfile(
            "TestUser", 
            25, 
            "US", 
            UserProfile.RiskPreference.MODERATE, 
            UserProfile.InvestmentHorizon.LONG
        );
        
        String testQuestion = "Should I invest in index funds?";
        
        System.out.println("📊 Test Profile:");
        System.out.println("   Age: " + testProfile.age());
        System.out.println("   Country: " + testProfile.country());
        System.out.println("   Risk: " + testProfile.riskPreference());
        System.out.println("   Horizon: " + testProfile.investmentHorizon());
        System.out.println("   Question: " + testQuestion);
        System.out.println("\n🔄 Calling API...\n");
        
        long startTime = System.currentTimeMillis();
        AdviceResult result = SimpleFinancialAdvisorWithGroq.generateAdviceForWeb(testQuestion, testProfile);
        long endTime = System.currentTimeMillis();
        
        System.out.println("⏱️  Response Time: " + (endTime - startTime) + "ms");
        System.out.println("\n📋 Result Analysis:");
        System.out.println("   Intent: " + result.parsedIntent());
        System.out.println("   Advice Count: " + result.advice().size());
        System.out.println("   Is Refusal: " + result.isRefusal());
        System.out.println("   Verdict: " + result.legalityVerdict().verdict());
        System.out.println("   Confidence: " + (result.legalityVerdict().confidence() * 100) + "%");
        
        System.out.println("\n💡 First Advice Point:");
        if (!result.advice().isEmpty()) {
            String firstAdvice = result.advice().get(0);
            System.out.println("   " + firstAdvice.substring(0, Math.min(100, firstAdvice.length())) + "...");
            
            // Check if it looks like AI-generated content
            boolean likelyAI = firstAdvice.length() > 50 && 
                              (firstAdvice.contains("financial") || 
                               firstAdvice.contains("investment") ||
                               firstAdvice.contains("portfolio") ||
                               firstAdvice.contains("diversif"));
                               
            boolean likelyLocal = firstAdvice.contains("emergency fund") && 
                                 firstAdvice.contains("3-6 months");
            
            System.out.println("\n🤖 API Status Analysis:");
            if (likelyLocal) {
                System.out.println("   ❌ LIKELY USING FALLBACK - Contains local advice patterns");
                System.out.println("   🔧 API may be down or rate limited");
            } else if (likelyAI) {
                System.out.println("   ✅ LIKELY USING GROQ API - Content appears AI-generated");
                System.out.println("   🚀 API is responding successfully");
            } else {
                System.out.println("   ❓ UNCERTAIN - Unable to determine source");
            }
        }
        
        System.out.println("\n📝 Full Advice List:");
        for (int i = 0; i < result.advice().size(); i++) {
            System.out.println("   " + (i+1) + ". " + result.advice().get(i));
        }
    }
}