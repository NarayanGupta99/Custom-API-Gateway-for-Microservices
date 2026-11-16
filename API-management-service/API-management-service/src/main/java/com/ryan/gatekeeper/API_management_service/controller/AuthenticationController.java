package com.ryan.gatekeeper.API_management_service.controller;

import com.ryan.gatekeeper.API_management_service.dto.responseDto.LoginResponse;
import com.ryan.gatekeeper.API_management_service.dto.requestDto.LoginRequest;
import com.ryan.gatekeeper.API_management_service.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService){
    this.authenticationService = authenticationService;
        }


        @PostMapping("/login")
        public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
            return ResponseEntity.ok(authenticationService.login(request));
        }
}
