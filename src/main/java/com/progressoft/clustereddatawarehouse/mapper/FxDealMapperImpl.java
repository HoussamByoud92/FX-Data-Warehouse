package com.progressoft.clustereddatawarehouse.mapper;

import com.progressoft.clustereddatawarehouse.entity.FxDeal;
import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;
import com.progressoft.clustereddatawarehouse.dto.FxDealResponseDTO;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class FxDealMapperImpl implements FxDealMapper {

    @Override
    public FxDeal toEntity(FxDealCreateRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        return FxDeal.builder()
                .id(dto.id().trim())
                .fromCurrency(dto.fromCurrency().trim().toUpperCase())
                .toCurrency(dto.toCurrency().trim().toUpperCase())
                .dealTimestamp(Instant.parse(dto.timestamp()))
                .amount(dto.amount())
                .createdAt(Instant.now())
                .build();
    }

    @Override
    public FxDealResponseDTO toResponseDTO(FxDeal entity) {
        if (entity == null) {
            return null;
        }

        return new FxDealResponseDTO(
                entity.getId(),
                entity.getFromCurrency(),
                entity.getToCurrency(),
                entity.getDealTimestamp(),
                entity.getAmount());
    }
}
