package app.core.application.config.listener;

import app.core.application.config.entity.ApplicationConfig;
import app.core.database.redis.RedisService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PostUpdate;

@RequestScoped
public class ApplicationConfigListener {

    @Inject
    RedisService redisService;

    @Inject
    public ApplicationConfigListener(RedisService redisService) {
        this.redisService = redisService;
    }

    @PostUpdate
    public void updateApplicationConfigOnRedis(ApplicationConfig applicationConfig) throws JsonProcessingException {
        redisService.setApplicationConfigAutomatic(applicationConfig);
    }
}
