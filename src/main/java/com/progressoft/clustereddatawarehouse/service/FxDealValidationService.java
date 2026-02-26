package com.progressoft.clustereddatawarehouse.service;

import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;

public interface FxDealValidationService {

    void validate(FxDealCreateRequestDTO request);
}
