package com.progressoft.clustereddatawarehouse.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;
import com.progressoft.clustereddatawarehouse.dto.FxDealResponseDTO;
import com.progressoft.clustereddatawarehouse.entity.FxDeal;
import com.progressoft.clustereddatawarehouse.exception.BusinessViolationException;
import com.progressoft.clustereddatawarehouse.mapper.FxDealMapper;
import com.progressoft.clustereddatawarehouse.repository.FxDealRepository;
import com.progressoft.clustereddatawarehouse.service.FxDealService;
import com.progressoft.clustereddatawarehouse.service.FxDealValidationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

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

    @Override
    public List<FxDealResponseDTO> importMultipleDeals(List<FxDealCreateRequestDTO> requests) {
        log.info("Importing multiple FX deals, count: {}", requests == null ? 0 : requests.size());

        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("The list of deals cannot be null or empty.");
        }

        return requests.stream()
                .map(request -> {
                    try {
                        return importDeal(request);
                    } catch (BusinessViolationException | IllegalArgumentException e) {
                        log.error("Failed to import deal ID {}: {}", request.id(), e.getMessage());
                        return new FxDealResponseDTO(request.id(), "", "", null, java.math.BigDecimal.valueOf(-1));
                    }
                })
                .collect(Collectors.toList());
    }

}
