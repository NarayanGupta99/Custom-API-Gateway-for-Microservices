package com.ryan.gatekeeper.API_management_service.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TenantAdminRequest {

    @NotBlank
    @Size(min = 3, max = 100)
    @Pattern(regexp = "^[a-z0-9]+(?:[._-][a-z0-9]+)*$",
            message = "username must contain lowercase letters, numbers and single . _ or -")
    private String username;

    @NotBlank
    @Size(min = 8, max = 72)
    private String password;

    private boolean enabled= true;
}