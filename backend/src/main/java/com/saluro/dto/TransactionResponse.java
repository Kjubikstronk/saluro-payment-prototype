package com.saluro.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        String sender,
        String recipient,
        BigDecimal amount,
        String type,
        String metadata,
        Instant createdAt
) {}
