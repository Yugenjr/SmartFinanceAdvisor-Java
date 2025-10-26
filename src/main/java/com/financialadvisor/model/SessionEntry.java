package com.financialadvisor.model;

import java.time.LocalDateTime;

public record SessionEntry(
    String question,
    AdviceResult result,
    LocalDateTime timestamp
) {}