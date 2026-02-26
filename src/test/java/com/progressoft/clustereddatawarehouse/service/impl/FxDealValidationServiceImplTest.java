package com.progressoft.clustereddatawarehouse.service.impl;

import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;
import com.progressoft.clustereddatawarehouse.service.CurrencyProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FxDealValidationServiceImpl Tests")
class FxDealValidationServiceImplTest {

        @Mock
        private CurrencyProvider currencyProvider;

        @InjectMocks
        private FxDealValidationServiceImpl validationService;

        private FxDealCreateRequestDTO validRequest() {
                return new FxDealCreateRequestDTO(
                                "DR100",
                                "USD",
                                "EUR",
                                "2024-06-15T12:00:00Z",
                                new BigDecimal("5000.00"));
        }

        @Nested
        @DisplayName("Validation - Success")
        class ValidationSuccess {

                @Test
                @DisplayName("GIVEN a fully valid request WHEN validate is called THEN no exception is thrown")
                void givenValidRequest_whenValidated_thenNoExceptionThrown() {
                        FxDealCreateRequestDTO request = validRequest();
                        when(currencyProvider.isValidCurrencyCode("USD")).thenReturn(true);
                        when(currencyProvider.isValidCurrencyCode("EUR")).thenReturn(true);

                        assertThatCode(() -> validationService.validate(request))
                                        .doesNotThrowAnyException();
                }
        }

        @Nested
        @DisplayName("Validation - Currency Codes")
        class CurrencyValidation {

                @Test
                @DisplayName("GIVEN an invalid from-currency code WHEN validate is called THEN IllegalArgumentException is thrown")
                void givenInvalidFromCurrency_whenValidated_thenThrowsIllegalArgumentException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR200", "XYZ", "EUR", "2024-06-15T12:00:00Z", new BigDecimal("1000.00"));
                        when(currencyProvider.isValidCurrencyCode("XYZ")).thenReturn(false);

                        assertThatThrownBy(() -> validationService.validate(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("not a valid ISO 4217");
                }

                @Test
                @DisplayName("GIVEN an invalid to-currency code WHEN validate is called THEN IllegalArgumentException is thrown")
                void givenInvalidToCurrency_whenValidated_thenThrowsIllegalArgumentException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR201", "USD", "ABC", "2024-06-15T12:00:00Z", new BigDecimal("1000.00"));
                        when(currencyProvider.isValidCurrencyCode("USD")).thenReturn(true);
                        when(currencyProvider.isValidCurrencyCode("ABC")).thenReturn(false);

                        assertThatThrownBy(() -> validationService.validate(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("not a valid ISO 4217");
                }

                @Test
                @DisplayName("GIVEN same from and to currency WHEN validate is called THEN IllegalArgumentException is thrown")
                void givenSameCurrencies_whenValidated_thenThrowsIllegalArgumentException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR202", "USD", "USD", "2024-06-15T12:00:00Z", new BigDecimal("1000.00"));
                        when(currencyProvider.isValidCurrencyCode("USD")).thenReturn(true);

                        assertThatThrownBy(() -> validationService.validate(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("must be different");
                }

                @Test
                @DisplayName("GIVEN a currency code with wrong length WHEN validate is called THEN IllegalArgumentException is thrown")
                void givenCurrencyCodeWrongLength_whenValidated_thenThrowsIllegalArgumentException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR203", "US", "EUR", "2024-06-15T12:00:00Z", new BigDecimal("1000.00"));

                        assertThatThrownBy(() -> validationService.validate(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("3-letter ISO 4217");
                }
        }

        @Nested
        @DisplayName("Validation - Timestamp")
        class TimestampValidation {

                @Test
                @DisplayName("GIVEN a future timestamp WHEN validate is called THEN IllegalArgumentException is thrown")
                void givenFutureTimestamp_whenValidated_thenThrowsIllegalArgumentException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR300", "USD", "EUR", "2099-12-31T23:59:59Z", new BigDecimal("1000.00"));
                        when(currencyProvider.isValidCurrencyCode("USD")).thenReturn(true);
                        when(currencyProvider.isValidCurrencyCode("EUR")).thenReturn(true);

                        assertThatThrownBy(() -> validationService.validate(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("future");
                }

                @Test
                @DisplayName("GIVEN an invalid timestamp format WHEN validate is called THEN IllegalArgumentException is thrown")
                void givenInvalidTimestampFormat_whenValidated_thenThrowsIllegalArgumentException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR301", "USD", "EUR", "not-a-date", new BigDecimal("1000.00"));
                        when(currencyProvider.isValidCurrencyCode("USD")).thenReturn(true);
                        when(currencyProvider.isValidCurrencyCode("EUR")).thenReturn(true);

                        assertThatThrownBy(() -> validationService.validate(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("Invalid timestamp format");
                }
        }

        @Nested
        @DisplayName("Validation - Amount")
        class AmountValidation {

                @Test
                @DisplayName("GIVEN a negative amount WHEN validate is called THEN IllegalArgumentException is thrown")
                void givenNegativeAmount_whenValidated_thenThrowsIllegalArgumentException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR400", "USD", "EUR", "2024-06-15T12:00:00Z", new BigDecimal("-100.00"));
                        when(currencyProvider.isValidCurrencyCode("USD")).thenReturn(true);
                        when(currencyProvider.isValidCurrencyCode("EUR")).thenReturn(true);

                        assertThatThrownBy(() -> validationService.validate(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("positive number");
                }

                @Test
                @DisplayName("GIVEN zero amount WHEN validate is called THEN IllegalArgumentException is thrown")
                void givenZeroAmount_whenValidated_thenThrowsIllegalArgumentException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR401", "USD", "EUR", "2024-06-15T12:00:00Z", BigDecimal.ZERO);
                        when(currencyProvider.isValidCurrencyCode("USD")).thenReturn(true);
                        when(currencyProvider.isValidCurrencyCode("EUR")).thenReturn(true);

                        assertThatThrownBy(() -> validationService.validate(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("positive number");
                }
        }
}
