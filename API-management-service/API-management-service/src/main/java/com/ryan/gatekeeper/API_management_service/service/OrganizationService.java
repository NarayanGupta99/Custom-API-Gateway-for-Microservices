package com.ryan.gatekeeper.API_management_service.service;

import com.ryan.gatekeeper.API_management_service.dto.requestDto.OrganizationRequest;
import com.ryan.gatekeeper.API_management_service.dto.requestDto.OrganizationStatusRequest;
import com.ryan.gatekeeper.API_management_service.dto.requestDto.TenantAdminRequest;
import com.ryan.gatekeeper.API_management_service.dto.requestDto.TenantOrganizationRequest;
import com.ryan.gatekeeper.API_management_service.dto.responseDto.OrganizationResponse;
import com.ryan.gatekeeper.API_management_service.dto.responseDto.TenantAdminResponse;
import com.ryan.gatekeeper.API_management_service.entity.ManagementUser;
import com.ryan.gatekeeper.API_management_service.entity.Organization;
import com.ryan.gatekeeper.API_management_service.entity.OrganizationStatus;
import com.ryan.gatekeeper.API_management_service.entity.Role;
import com.ryan.gatekeeper.API_management_service.event.GatewayConfigurationEventService;
import com.ryan.gatekeeper.API_management_service.exception.ApiEXCEPTION;
import com.ryan.gatekeeper.API_management_service.repository.ManagementUserRepository;
import com.ryan.gatekeeper.API_management_service.repository.OrganizationRepository;
import com.ryan.gatekeeper.API_management_service.repository.RoleRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final ManagementUserRepository managementUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TenantContext tenantContext;
    private final AuditService auditService;
    private final GatewayConfigurationEventService configurationEventService;

    public OrganizationService(OrganizationRepository organizationRepository,
                               ManagementUserRepository managementUserRepository,
                               RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder,
                               TenantContext tenantContext,
                               AuditService auditService, GatewayConfigurationEventService configurationEventService) {
        this.organizationRepository = organizationRepository;
        this.managementUserRepository = managementUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tenantContext = tenantContext;
        this.auditService = auditService;
        this.configurationEventService = configurationEventService;
    }


    @Transactional
    public OrganizationResponse create(OrganizationRequest request) {
        long startedAt = System.nanoTime();   // for audit record later

        checkUnique(request.getName(), request.getSlug(), null);

        Organization organization = new Organization();
        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setStatus(OrganizationStatus.PENDING);
        organization.setCreatedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        organizationRepository.save(organization);

        // audit record
        auditService.record(organization, "CREATE_ORGANIZATION", "ORGANIZATION",
                organization.getId().toString(), startedAt,
                "Organization created in PENDING status");


        return OrganizationResponse.from(organization);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> findAll() {
        List<OrganizationResponse> response = new ArrayList<>();

        for (Organization organization :
                organizationRepository.findAllByStatusNot(OrganizationStatus.DELETED)) {
            response.add(OrganizationResponse.from(organization));
        }

        return response;
    }

    @Transactional(readOnly = true)
    public OrganizationResponse findById(Long id) {
        return OrganizationResponse.from(getOrganization(id));  //getOrganization niche hai
    }

    @Transactional
    public OrganizationResponse update(Long id, OrganizationRequest request) {

        long startedAt = System.nanoTime();
        checkUnique(request.getName(), request.getSlug(), id);

        Organization organization = new Organization();

        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setUpdatedAt(LocalDateTime.now());

        configurationEventService.publish("ORGANIZATION_UPDATED",
                organization.getId(), null, null);

        return OrganizationResponse.from(organization);
    }

    //patch
    @Transactional
    public OrganizationResponse changeStatus(Long id, OrganizationStatusRequest request) {
        long startedAt = System.nanoTime();

        Organization organization = getOrganization(id);

        //we can't delete the in ChangeStatus
        if (request.getStatus() == OrganizationStatus.DELETED) {
            throw new ApiEXCEPTION(HttpStatus.BAD_REQUEST,
                    "Use DELETE to soft-Delete Organization");
        }

        organization.setStatus(request.getStatus());
        organization.setUpdatedAt(LocalDateTime.now());


        configurationEventService.publish("ORGANIZATION_" + request.getStatus(),
                organization.getId(), null, null);


        return OrganizationResponse.from(organization);
    }


    @Transactional
    public void delete(Long id) {
        Organization organization = getOrganization(id);

        organization.setStatus(OrganizationStatus.DELETED);
        organization.setDeletedAt(LocalDateTime.now());

        configurationEventService.publish("ORGANIZATION_DELETED",
                organization.getId(), null, null);
    }



    //CRUD --> TENANT-ADMIN


    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, TenantAdminRequest request) {
        Organization organization = getOrganization(organizationId);

        if (managementUserRepository.existsByOrganizationIdAndRoleName(organizationId, "TENANT_ADMIN")) {
            throw new ApiEXCEPTION(HttpStatus.CONFLICT, "Tenant admin already exists for this organization");
        }

        String username = request.getUsername().trim();
        if (managementUserRepository.existsByUsernameIgnoreCase(username)) {
            throw new ApiEXCEPTION(HttpStatus.CONFLICT, "Username already exists");
        }

        Role role = roleRepository.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new ApiEXCEPTION(HttpStatus.INTERNAL_SERVER_ERROR, "Role TENANT_ADMIN is Missing"));

        ManagementUser user = new ManagementUser();

        user.setOrganization(organization);
        user.setRole(role);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
//        user.setCreatedAt(LocalDateTime.now());
//        user.setUpdatedAt(LocalDateTime.now());  as @CreateTimeStamp automatically does this
        managementUserRepository.save(user);


        return TenantAdminResponse.from(user);
    }

    @Transactional(readOnly = true)
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        getOrganization(organizationId);
        return TenantAdminResponse.from(getTenantAdminUser(organizationId));  //helper function down there
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId, TenantAdminRequest request) {
     getOrganization(organizationId);
        ManagementUser user = getTenantAdminUser(organizationId);

        String username = request.getUsername();
        if (!user.getUsername().equalsIgnoreCase(username)
                && managementUserRepository.existsByUsernameIgnoreCase(username)) {
            throw new ApiEXCEPTION(HttpStatus.CONFLICT, "Username already exists");
        }

        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        return TenantAdminResponse.from(user);
    }

    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        getOrganization(organizationId);    //it is guard check if organization doesn't exist it throws an exception
        ManagementUser user = getTenantAdminUser(organizationId);
        managementUserRepository.delete(user);
    }

    // =====================================================
    // Helpers
    // =====================================================

    private Organization getOrganization(Long id) {
        return organizationRepository.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiEXCEPTION(HttpStatus.NOT_FOUND, "Organization not found with id: " + id));
    }

    private ManagementUser getTenantAdminUser(Long organizationId) {
        return managementUserRepository.existsByOrganizationId(organizationId)
                .orElseThrow(() -> new ApiEXCEPTION(HttpStatus.NOT_FOUND, "Tenant admin not found for organization: " + organizationId));
    }

    private void checkUnique(String name, String slug, Long currentId) {
        if (organizationRepository.existsByNameIgnoreCase(name)) {
            Organization current = currentId == null
                    ? null
                    : organizationRepository.findById(currentId).orElse(null);

            if (current == null || !current.getName().equalsIgnoreCase(name)) {
                throw new ApiEXCEPTION(HttpStatus.CONFLICT, "Organization name already exists");
            }
        }

        if (organizationRepository.existsBySlugIgnoreCase(slug)) {
            Organization current = currentId == null
                    ? null
                    : organizationRepository.findById(currentId).orElse(null);

            if (current == null || !current.getSlug().equalsIgnoreCase(slug)) {
                throw new ApiEXCEPTION(HttpStatus.CONFLICT, "Organization slug already exists");
            }
        }
    }

    public OrganizationResponse getOwnOrganization() {
        return OrganizationResponse.from(tenantContext.getOrganization());
    }

    public OrganizationResponse updateOwnOrganization(@Valid TenantOrganizationRequest request) {
        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();

        if(!organization.getName().equalsIgnoreCase(request.getName())
                && organizationRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ApiEXCEPTION(HttpStatus.CONFLICT, "Organization name already exists");
        }

        organization.setName(request.getName());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization, "UPDATE_OWN_ORGANIZATION",
                "ORGANIZATION", organization.getId().toString(), startedAt,
                "Tenant updated its organization name");

        return OrganizationResponse.from(organization);
    }
}