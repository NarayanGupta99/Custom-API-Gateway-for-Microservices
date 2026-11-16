package com.ryan.gatekeeper.API_management_service.controller;


import com.ryan.gatekeeper.API_management_service.dto.responseDto.HealthResponse;
import com.ryan.gatekeeper.API_management_service.service.HealthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;

@RestController
@RequestMapping("/health")
public class HealthController {

    private HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> health(){
        String status = healthService.getHealth();
        return ResponseEntity.ok(new HealthResponse("UP", status, LocalTime.now()));
    }
}