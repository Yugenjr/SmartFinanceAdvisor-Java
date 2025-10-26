package com.financialadvisor.model;

public record Verdict(
    VerdictType verdict,
    double confidence,
    String rationale
) {
    public enum VerdictType {
        LIKELY_LEGAL, POTENTIALLY_ILLEGAL, UNKNOWN
    }
}