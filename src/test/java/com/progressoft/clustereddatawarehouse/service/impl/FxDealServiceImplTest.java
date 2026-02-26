package com.progressoft.clustereddatawarehouse.service.impl;

import com.progressoft.clustereddatawarehouse.entity.FxDeal;
import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;
import com.progressoft.clustereddatawarehouse.dto.FxDealResponseDTO;
import com.progressoft.clustereddatawarehouse.exception.BusinessViolationException;
import com.progressoft.clustereddatawarehouse.mapper.FxDealMapper;
import com.progressoft.clustereddatawarehouse.repository.FxDealRepository;
import com.progressoft.clustereddatawarehouse.service.FxDealValidationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FxDealServiceImpl Tests")
class FxDealServiceImplTest {

        @Mock
        private FxDealRepository fxDealRepository;

        @Mock
        private FxDealValidationService validationService;

        @Mock
        private FxDealMapper fxDealMapper;

        @InjectMocks
        private FxDealServiceImpl fxDealService;

        private FxDealCreateRequestDTO createValidRequest() {
                return new FxDealCreateRequestDTO(
                                "DR123456",
                                "USD",
                                "EUR",
                                "2024-01-01T10:00:00Z",
                                new BigDecimal("100000.00"));
        }

        private FxDeal createFxDealEntity() {
                return FxDeal.builder()
                                .id("DR123456")
                                .fromCurrency("USD")
                                .toCurrency("EUR")
                                .dealTimestamp(Instant.parse("2024-01-01T10:00:00Z"))
                                .amount(new BigDecimal("100000.00"))
                                .createdAt(Instant.now())
                                .build();
        }

        private FxDealResponseDTO createExpectedResponse() {
                return new FxDealResponseDTO(
                                "DR123456",
                                "USD",
                                "EUR",
                                Instant.parse("2024-01-01T10:00:00Z"),
                                new BigDecimal("100000.00"));
        }

        @Nested
        @DisplayName("Import Deal - Success Scenarios")
        class ImportDealSuccess {

                @Test
                @DisplayName("GIVEN a valid deal request WHEN importDeal is called THEN the deal is saved and response is returned")
                void givenValidDeal_whenImported_thenDealIsSavedAndResponseReturned() {
                        FxDealCreateRequestDTO request = createValidRequest();
                        FxDeal entity = createFxDealEntity();
                        FxDealResponseDTO expectedResponse = createExpectedResponse();

                        when(fxDealRepository.existsById(request.id())).thenReturn(false);
                        doNothing().when(validationService).validate(request);
                        when(fxDealMapper.toEntity(request)).thenReturn(entity);
                        when(fxDealRepository.save(entity)).thenReturn(entity);
                        when(fxDealMapper.toResponseDTO(entity)).thenReturn(expectedResponse);

                        FxDealResponseDTO result = fxDealService.importDeal(request);

                        assertThat(result).isNotNull();
                        assertThat(result.id()).isEqualTo("DR123456");
                        assertThat(result.fromCurrency()).isEqualTo("USD");
                        assertThat(result.toCurrency()).isEqualTo("EUR");
                        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("100000.00"));

                        verify(fxDealRepository).existsById(request.id());
                        verify(validationService).validate(request);
                        verify(fxDealMapper).toEntity(request);
                        verify(fxDealRepository).save(entity);
                        verify(fxDealMapper).toResponseDTO(entity);
                }

                @Test
                @DisplayName("GIVEN a valid deal WHEN importDeal is called THEN save is invoked exactly once (no rollback)")
                void givenValidDeal_whenImported_thenSaveIsInvokedExactlyOnce() {
                        FxDealCreateRequestDTO request = createValidRequest();
                        FxDeal entity = createFxDealEntity();

                        when(fxDealRepository.existsById(request.id())).thenReturn(false);
                        doNothing().when(validationService).validate(request);
                        when(fxDealMapper.toEntity(request)).thenReturn(entity);
                        when(fxDealRepository.save(entity)).thenReturn(entity);
                        when(fxDealMapper.toResponseDTO(entity)).thenReturn(createExpectedResponse());

                        fxDealService.importDeal(request);

                        verify(fxDealRepository, times(1)).save(entity);
                }
        }

        @Nested
        @DisplayName("Import Deal - Duplicate Detection")
        class ImportDealDuplicate {

                @Test
                @DisplayName("GIVEN a duplicate deal ID WHEN importDeal is called THEN BusinessViolationException is thrown")
                void givenDuplicateDealId_whenImported_thenThrowsBusinessViolationException() {
                        FxDealCreateRequestDTO request = createValidRequest();
                        when(fxDealRepository.existsById(request.id())).thenReturn(true);

                        assertThatThrownBy(() -> fxDealService.importDeal(request))
                                        .isInstanceOf(BusinessViolationException.class)
                                        .hasMessageContaining("already exists")
                                        .hasMessageContaining("DR123456");

                        verify(fxDealRepository).existsById(request.id());
                        verify(fxDealRepository, never()).save(any());
                        verify(validationService, never()).validate(any());
                }
        }

        @Nested
        @DisplayName("Import Deal - Validation Failures")
        class ImportDealValidation {

                @Test
                @DisplayName("GIVEN an invalid from-currency WHEN importDeal is called THEN validation throws IllegalArgumentException")
                void givenInvalidFromCurrency_whenImported_thenValidationThrowsException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR999", "INVALID", "EUR", "2024-01-01T10:00:00Z", new BigDecimal("500.00"));

                        when(fxDealRepository.existsById(request.id())).thenReturn(false);
                        doThrow(new IllegalArgumentException(
                                        "From currency 'INVALID' is not a valid ISO 4217 currency code"))
                                        .when(validationService).validate(request);

                        assertThatThrownBy(() -> fxDealService.importDeal(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("not a valid ISO 4217");

                        verify(fxDealRepository, never()).save(any());
                }

                @Test
                @DisplayName("GIVEN same from and to currency WHEN importDeal is called THEN validation throws IllegalArgumentException")
                void givenSameCurrencyPair_whenImported_thenValidationThrowsException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR888", "USD", "USD", "2024-01-01T10:00:00Z", new BigDecimal("1000.00"));

                        when(fxDealRepository.existsById(request.id())).thenReturn(false);
                        doThrow(new IllegalArgumentException(
                                        "From currency and To currency must be different, but both are: 'USD'"))
                                        .when(validationService).validate(request);

                        assertThatThrownBy(() -> fxDealService.importDeal(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("must be different");

                        verify(fxDealRepository, never()).save(any());
                }

                @Test
                @DisplayName("GIVEN a negative amount WHEN importDeal is called THEN validation throws IllegalArgumentException")
                void givenNegativeAmount_whenImported_thenValidationThrowsException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR777", "USD", "EUR", "2024-01-01T10:00:00Z", new BigDecimal("-500.00"));

                        when(fxDealRepository.existsById(request.id())).thenReturn(false);
                        doThrow(new IllegalArgumentException("Amount must be a positive number, but got: -500.00"))
                                        .when(validationService).validate(request);

                        assertThatThrownBy(() -> fxDealService.importDeal(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("positive number");

                        verify(fxDealRepository, never()).save(any());
                }

                @Test
                @DisplayName("GIVEN a future timestamp WHEN importDeal is called THEN validation throws IllegalArgumentException")
                void givenFutureTimestamp_whenImported_thenValidationThrowsException() {
                        FxDealCreateRequestDTO request = new FxDealCreateRequestDTO(
                                        "DR666", "USD", "EUR", "2099-01-01T10:00:00Z", new BigDecimal("1000.00"));

                        when(fxDealRepository.existsById(request.id())).thenReturn(false);
                        doThrow(new IllegalArgumentException("Deal timestamp must not be in the future"))
                                        .when(validationService).validate(request);

                        assertThatThrownBy(() -> fxDealService.importDeal(request))
                                        .isInstanceOf(IllegalArgumentException.class)
                                        .hasMessageContaining("future");

                        verify(fxDealRepository, never()).save(any());
                }
        }
}
