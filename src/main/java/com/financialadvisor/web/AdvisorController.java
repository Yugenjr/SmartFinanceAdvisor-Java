package com.financialadvisor.web;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.financialadvisor.model.AdviceResult;
import com.financialadvisor.model.UserProfile;
import com.financialadvisor.model.Verdict;
import com.financialadvisor.simple.SimpleFinancialAdvisorWithGroq;

@RestController
@RequestMapping("/api/advice")
public class AdvisorController {

    public static class AdviceRequest {
        public int age;
        public String country;
        public String riskPreference;
        public String horizon;
        public String question;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public AdviceResult getAdvice(@RequestBody AdviceRequest req) {
        UserProfile.RiskPreference risk = UserProfile.RiskPreference.valueOf(req.riskPreference.toUpperCase());
        UserProfile.InvestmentHorizon horizon = UserProfile.InvestmentHorizon.valueOf(req.horizon.toUpperCase());
        UserProfile profile = new UserProfile("WebUser", req.age, req.country.toUpperCase(), risk, horizon);

        // Reuse existing logic
        return SimpleFinancialAdvisorWithGroq.generateAdviceForWeb(req.question, profile);
    }
}
