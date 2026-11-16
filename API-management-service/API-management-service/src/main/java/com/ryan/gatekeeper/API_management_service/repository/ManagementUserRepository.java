package com.ryan.gatekeeper.API_management_service.repository;

import com.ryan.gatekeeper.API_management_service.entity.ManagementUser;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ManagementUserRepository extends JpaRepository<ManagementUser, Long> {

    @EntityGraph(attributePaths = {"role", "organization"})
    Optional<ManagementUser> findByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByOrganizationIdAndRoleName(Long organizationId, String roleName);

    @EntityGraph
    Optional<ManagementUser> existsByOrganizationId(Long id);

    boolean findByOrganizationId(Long id);
}
