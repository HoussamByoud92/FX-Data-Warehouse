package com.progressoft.clustereddatawarehouse.service.impl;

import com.progressoft.clustereddatawarehouse.entity.FxDeal;
import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;
import com.progressoft.clustereddatawarehouse.dto.FxDealResponseDTO;
import com.progressoft.clustereddatawarehouse.exception.BusinessViolationException;
import com.progressoft.clustereddatawarehouse.mapper.FxDealMapper;
import com.progressoft.clustereddatawarehouse.repository.FxDealRepository;
import com.progressoft.clustereddatawarehouse.service.FxDealService;
import com.progressoft.clustereddatawarehouse.service.FxDealValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FxDealServiceImpl implements FxDealService {

    private final FxDealRepository fxDealRepository;
    private final FxDealValidationService validationService;
    private final FxDealMapper fxDealMapper;

    @Override
    public FxDealResponseDTO importDeal(FxDealCreateRequestDTO request) {
        log.info("Importing FX deal with ID: {}", request.id());

        if (fxDealRepository.existsById(request.id())) {
            log.warn("Duplicate deal detected with ID: {}", request.id());
            throw new BusinessViolationException(
                    "Deal with ID '" + request.id() + "' already exists. Duplicate imports are not allowed.");
        }

        validationService.validate(request);

        FxDeal entity = fxDealMapper.toEntity(request);

        FxDeal savedDeal = fxDealRepository.save(entity);
        log.info("Successfully imported FX deal with ID: {}", savedDeal.getId());

        return fxDealMapper.toResponseDTO(savedDeal);
    }
}
