package com.ryan.gatekeeper.API_management_service.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class LoginRequest {
    @NotBlank
    String username;
    @NotBlank
    String password;
}
