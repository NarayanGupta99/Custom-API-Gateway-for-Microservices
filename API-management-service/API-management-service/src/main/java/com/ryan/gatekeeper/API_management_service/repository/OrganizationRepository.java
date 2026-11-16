package com.ryan.gatekeeper.API_management_service.repository;

import com.ryan.gatekeeper.API_management_service.entity.Organization;
import com.ryan.gatekeeper.API_management_service.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface OrganizationRepository extends JpaRepository<Organization,Long> {



    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlugIgnoreCase(String slug);

    Organization[] findAllByStatusNot(OrganizationStatus organizationStatus);

    Optional<Organization> findByIdAndStatusNot(Long id, OrganizationStatus organizationStatus);


}
