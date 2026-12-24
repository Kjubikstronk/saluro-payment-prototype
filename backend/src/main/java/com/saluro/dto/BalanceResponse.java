package com.saluro.dto;

import java.math.BigDecimal;

public record BalanceResponse(Long id, String username, boolean admin, BigDecimal balance) {}
