package app.core.contrato.listener;

import app.core.contrato.entity.Contrato;
import app.core.database.redis.RedisService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostUpdate;

@RequestScoped
public class ContratoListener {

    @Inject
    RedisService redisService;

    @PostUpdate
    public void updateContratoTenantsOnRedis(Contrato contrato) throws JsonProcessingException {
        redisService.setTenantOnRedis(contrato);
    }

    @PostPersist
    public void insertContratoTenantsOnRedis(Contrato contrato) throws JsonProcessingException {
        redisService.setTenantOnRedis(contrato);
    }
}