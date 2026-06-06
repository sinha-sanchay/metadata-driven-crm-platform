package com.codexcrm.platform.tenant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {
    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public TenantDtos.TenantResponse create(TenantDtos.TenantRequest request) {
        TenantEntity entity = new TenantEntity();
        entity.setName(request.name());
        TenantEntity saved = tenantRepository.save(entity);
        return new TenantDtos.TenantResponse(saved.getId(), saved.getName(), saved.getCreatedAt());
    }
}
