package com.ryan.gatekeeper.API_management_service.dto.responseDto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HealthResponse {

    private String serviceStatus;
    private String dbStatus;
    private LocalTime timestamp;
}
