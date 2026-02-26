package com.progressoft.clustereddatawarehouse.mapper;

import com.progressoft.clustereddatawarehouse.entity.FxDeal;
import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;
import com.progressoft.clustereddatawarehouse.dto.FxDealResponseDTO;

public interface FxDealMapper {

    FxDeal toEntity(FxDealCreateRequestDTO dto);

    FxDealResponseDTO toResponseDTO(FxDeal entity);
}
