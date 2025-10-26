package com.financialadvisor.model;

public record UserProfile(
    String name,
    int age,
    String country,
    RiskPreference riskPreference,
    InvestmentHorizon investmentHorizon
) {
    public enum RiskPreference {
        CONSERVATIVE, MODERATE, AGGRESSIVE
    }
    
    public enum InvestmentHorizon {
        SHORT, LONG
    }
}