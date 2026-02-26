package com.progressoft.clustereddatawarehouse.service.impl;

import com.progressoft.clustereddatawarehouse.service.CurrencyProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Currency;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class SimpleCurrencyProvider implements CurrencyProvider {

    private final Set<String> currencyCodes;

    public SimpleCurrencyProvider() {
        this.currencyCodes = Currency.getAvailableCurrencies()
                .stream()
                .map(Currency::getCurrencyCode)
                .collect(Collectors.toUnmodifiableSet());
        log.info("Loaded {} ISO 4217 currency codes", currencyCodes.size());
    }

    @Override
    public Set<String> getAvailableCurrencyCodes() {
        return currencyCodes;
    }

    @Override
    public boolean isValidCurrencyCode(String code) {
        if (code == null || code.isBlank()) {
            return false;
        }
        return currencyCodes.contains(code.trim().toUpperCase());
    }
}
