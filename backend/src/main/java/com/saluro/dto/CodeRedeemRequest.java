package com.saluro.dto;

import jakarta.validation.constraints.NotBlank;

public record CodeRedeemRequest(@NotBlank String code) {}

