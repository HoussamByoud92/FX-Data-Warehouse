package com.progressoft.clustereddatawarehouse.service.impl;

import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;
import com.progressoft.clustereddatawarehouse.service.CurrencyProvider;
import com.progressoft.clustereddatawarehouse.service.FxDealValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeParseException;

@Slf4j
@Service
@RequiredArgsConstructor
public class FxDealValidationServiceImpl implements FxDealValidationService {

    private final CurrencyProvider currencyProvider;

    @Override
    public void validate(FxDealCreateRequestDTO request) {
        log.debug("Validating FX deal request with ID: {}", request.id());

        validateCurrencyCode(request.fromCurrency(), "From currency");
        validateCurrencyCode(request.toCurrency(), "To currency");
        validateCurrencyPairNotSame(request.fromCurrency(), request.toCurrency());
        validateTimestamp(request.timestamp());
        validateAmount(request.amount());

        log.debug("Validation passed for deal ID: {}", request.id());
    }

    private void validateCurrencyCode(String currencyCode, String fieldName) {
        if (currencyCode == null || currencyCode.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }

        String normalized = currencyCode.trim().toUpperCase();

        if (normalized.length() != 3) {
            throw new IllegalArgumentException(
                    fieldName + " must be a 3-letter ISO 4217 code, but got: '" + currencyCode + "'");
        }

        if (!currencyProvider.isValidCurrencyCode(normalized)) {
            throw new IllegalArgumentException(
                    fieldName + " '" + currencyCode + "' is not a valid ISO 4217 currency code");
        }
    }

    private void validateCurrencyPairNotSame(String fromCurrency, String toCurrency) {
        if (fromCurrency != null && toCurrency != null
                && fromCurrency.trim().equalsIgnoreCase(toCurrency.trim())) {
            throw new IllegalArgumentException(
                    "From currency and To currency must be different, but both are: '"
                            + fromCurrency.trim().toUpperCase() + "'");
        }
    }

    private void validateTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isBlank()) {
            throw new IllegalArgumentException("Timestamp must not be blank");
        }

        try {
            Instant parsed = Instant.parse(timestamp);
            if (parsed.isAfter(Instant.now())) {
                throw new IllegalArgumentException(
                        "Deal timestamp must not be in the future: '" + timestamp + "'");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid timestamp format. Expected ISO-8601 format (e.g. '2024-01-01T10:00:00Z'), but got: '"
                            + timestamp + "'");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount must not be null");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be a positive number, but got: " + amount);
        }
    }
}
