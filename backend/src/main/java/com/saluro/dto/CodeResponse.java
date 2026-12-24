package com.saluro.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CodeResponse(
        Long id,
        String code,
        String type,
        BigDecimal originalAmount,
        BigDecimal remainingAmount,
        Instant createdAt,
        Instant lastUsedAt
) {}

