package com.financialadvisor.model;

import java.util.List;

public record AdviceResult(
    String parsedIntent,
    List<String> advice,
    Verdict legalityVerdict,
    boolean isRefusal,
    String refusalMessage
) {}