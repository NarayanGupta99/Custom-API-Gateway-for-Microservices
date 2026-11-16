package com.ryan.gatekeeper.API_management_service.repository;

import com.ryan.gatekeeper.API_management_service.entity.ApiRoute;
import com.ryan.gatekeeper.API_management_service.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface ApiRouteRepository extends JpaRepository<ApiRoute, Integer> {

    boolean existsByOrganizationIdAndRouteId(Long organizationId, String routeId);

    List<ApiRoute> findAllByOrganizationId(Long id);


    List<ApiRoute> findAllByActiveTrueAndOrganizationStatus(OrganizationStatus organizationStatus);

    Optional<ApiRoute> findByIdAndOrganizationId(Long id, Long organizationId);
}
