package com.progressoft.clustereddatawarehouse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record FxDealCreateRequestDTO(

        @NotBlank(message = "Deal ID must not be blank") String id,

        @NotBlank(message = "From currency (ordering currency) must not be blank") String fromCurrency,

        @NotBlank(message = "To currency must not be blank") String toCurrency,

        @NotBlank(message = "Timestamp must not be blank") String timestamp,

        @NotNull(message = "Amount must not be null") @Positive(message = "Amount must be a positive number") BigDecimal amount) {
}
