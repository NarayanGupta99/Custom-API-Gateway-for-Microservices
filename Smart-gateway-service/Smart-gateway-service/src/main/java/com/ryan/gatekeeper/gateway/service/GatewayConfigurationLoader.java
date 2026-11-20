package com.ryan.gatekeeper.gateway.service;

import com.ryan.gatekeeper.gateway.client.ManagementApiClient;
import com.ryan.gatekeeper.gateway.dto.responseDto.GatewayRoute;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GatewayConfigurationLoader implements ApplicationRunner {

    private final ManagementApiClient managementApiClient;

    public GatewayConfigurationLoader(ManagementApiClient managementApiClient) {
        this.managementApiClient = managementApiClient;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        refresh();
    }

    public void refresh() {
        List<GatewayRoute> routeslist =   managementApiClient.fetchActiveRoutes();

        for(GatewayRoute route : routeslist){
            System.out.println("Route : "+ route.getTargetPathPrefix());
        }
    }
}
