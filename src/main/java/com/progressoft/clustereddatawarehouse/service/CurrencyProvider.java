package com.progressoft.clustereddatawarehouse.service;

import java.util.Set;

public interface CurrencyProvider {

    Set<String> getAvailableCurrencyCodes();

    boolean isValidCurrencyCode(String code);
}
