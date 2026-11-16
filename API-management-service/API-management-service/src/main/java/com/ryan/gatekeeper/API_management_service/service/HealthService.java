package com.ryan.gatekeeper.API_management_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor   //autowire
public class HealthService {

    private final JdbcTemplate jdbcTemplate;

    public String getHealth() {

        String databaseStatus = "DOWN";

        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);

            if (Integer.valueOf(result) == 1) {
                databaseStatus = "UP";
            }
        } catch (Exception e) {
            System.out.println("MYsql health check failed" + e.getMessage());
        }
        return databaseStatus;

    }
}
