package com.ryan.gatekeeper.API_management_service.event;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
@AllArgsConstructor
public class GatewayConfigurationChangeEvent {

        private String eventId;
        private String eventType;
        private String changeType;
        private Long organizationId;
        private String routeId;
        private Long ConfigurationVersion;
        private LocalDateTime occuredAt;
    }
