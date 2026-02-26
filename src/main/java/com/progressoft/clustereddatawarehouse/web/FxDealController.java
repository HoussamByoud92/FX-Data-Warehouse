package com.progressoft.clustereddatawarehouse.web;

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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
