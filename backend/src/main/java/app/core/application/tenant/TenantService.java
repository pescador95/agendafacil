package app.core.application.tenant;

import app.core.database.redis.RedisService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class TenantService extends TenantManager {

    @Inject
    RedisService redisService;

    public TenantService() {
        super();
    }

    @Inject
    protected TenantService(TenantRepository tenantRepository) {
        super(tenantRepository);
    }

    public List<String> getTenants() {
        return redisService.getAllActiveTenantNames();
    }

    @Transactional
    public void createTenants() {
        tenantRepository.insertTenantFromContrato();
    }
}
