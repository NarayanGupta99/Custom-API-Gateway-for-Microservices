package com.ryan.gatekeeper.API_management_service.dto.requestDto;

import com.ryan.gatekeeper.API_management_service.entity.OrganizationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OrganizationStatusRequest {

    @NotNull
    public OrganizationStatus status;
}
