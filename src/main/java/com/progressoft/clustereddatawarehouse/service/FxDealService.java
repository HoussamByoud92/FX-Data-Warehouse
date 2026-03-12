package com.progressoft.clustereddatawarehouse.service;

import java.util.List;

import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;
import com.progressoft.clustereddatawarehouse.dto.FxDealResponseDTO;

public interface FxDealService {

    FxDealResponseDTO importDeal(FxDealCreateRequestDTO request);

    List<FxDealResponseDTO> importMultipleDeals(List<FxDealCreateRequestDTO> requests);
}
