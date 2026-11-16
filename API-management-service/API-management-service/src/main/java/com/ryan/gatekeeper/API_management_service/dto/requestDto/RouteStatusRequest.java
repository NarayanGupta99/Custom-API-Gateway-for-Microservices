package com.ryan.gatekeeper.API_management_service.dto.requestDto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RouteStatusRequest {

    private boolean active;

    public boolean getActive() {
        return active;
    }
}
