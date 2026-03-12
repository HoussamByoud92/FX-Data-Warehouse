package com.progressoft.clustereddatawarehouse.web;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.progressoft.clustereddatawarehouse.dto.FxDealCreateRequestDTO;
import com.progressoft.clustereddatawarehouse.dto.FxDealResponseDTO;
import com.progressoft.clustereddatawarehouse.service.FxDealService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RestController
@RequestMapping("/api/v1/fx-deals")
@RequiredArgsConstructor
@Tag(name = "FX Deals", description = "FX Deal Import API")
public class FxDealController {

    private final FxDealService fxDealService;

    @PostMapping
    @Operation(summary = "Import a single FX deal", description = "Validates and persists a single FX deal into the data warehouse")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Deal successfully imported"),
            @ApiResponse(responseCode = "400", description = "Invalid request data", content = @Content),
            @ApiResponse(responseCode = "409", description = "Deal ID already exists", content = @Content)
    })
    public ResponseEntity<FxDealResponseDTO> importDeal(@Valid @RequestBody FxDealCreateRequestDTO request) {
        log.info("Received FX deal import request for ID: {}", request.id());
        FxDealResponseDTO response = fxDealService.importDeal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/import-multiple")
    @Operation(summary = "Import multiple FX deals", description = "Validates and persists a list of FX deals into the data warehouse")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Deals successfully imported"),
            @ApiResponse(responseCode = "400", description = "Invalid request data or batch validation failed", content = @Content),
            @ApiResponse(responseCode = "409", description = "Deal ID already exists within the batch", content = @Content)
    })
    public ResponseEntity<List<FxDealResponseDTO>> importMultipleDeals(@Valid @RequestBody List<FxDealCreateRequestDTO> deals) {
        log.info("Received FX deals bulk import request for {} deals", deals != null ? deals.size() : 0);
        List<FxDealResponseDTO> results = fxDealService.importMultipleDeals(deals);
        return ResponseEntity.status(HttpStatus.CREATED).body(results);
    }
}
