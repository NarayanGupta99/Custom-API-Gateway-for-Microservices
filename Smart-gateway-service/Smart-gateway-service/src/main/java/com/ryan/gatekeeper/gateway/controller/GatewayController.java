package com.ryan.gatekeeper.gateway.controller;

import com.ryan.gatekeeper.gateway.service.GatewayService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

public class GatewayController {
    private final GatewayService gatewayService;

    public GatewayController(GatewayService gatewayService){
        this.gatewayService = gatewayService;
    }

    public ResponseEntity<byte[]> proxy(HttpServletRequest request){

        return gatewayService.handle(request);
    }
}

