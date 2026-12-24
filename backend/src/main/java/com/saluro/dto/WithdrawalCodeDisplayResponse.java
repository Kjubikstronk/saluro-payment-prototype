package com.saluro.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record WithdrawalCodeDisplayResponse(
        String code,
        BigDecimal amount,
        Instant createdAt,
        String message
) {}

