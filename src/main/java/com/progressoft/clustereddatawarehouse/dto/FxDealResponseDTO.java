package com.progressoft.clustereddatawarehouse.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record FxDealResponseDTO(
        String id,
        String fromCurrency,
        String toCurrency,
        Instant timestamp,
        BigDecimal amount) {
}
