package app.core.application.config.service;

import app.core.application.DTO.Responses;
import app.core.application.config.entity.ApplicationConfig;
import app.core.application.config.repository.ApplicationConfigRepository;
import app.core.database.redis.RedisService;
import app.core.helpers.utils.BasicFunctions;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;


@RequestScoped
public class ApplicationConfigService {

    @Inject
    ApplicationConfigRepository applicationConfigRepository;

    @Inject
    RedisService redisService;

    public Response update(ApplicationConfig applicationConfig) throws JsonProcessingException {

        Responses responses = new Responses();

        ApplicationConfig old = loadById(applicationConfig);

        old.update(applicationConfig);

        updateEntity(old);

        return Response.ok(old).status(responses.getStatus()).build();
    }

    public Response setApplicationOnRedis() throws JsonProcessingException {

        Responses responses = new Responses();

        ApplicationConfig applicationConfig = ApplicationConfigRepository.findByProfile();

        redisService.setApplicationConfigAutomatic(applicationConfig);

        return Response.ok().status(responses.getStatus()).build();
    }


    public void updateEntity(ApplicationConfig entity) {
        applicationConfigRepository.update(entity);
    }

    public ApplicationConfig loadById(ApplicationConfig applicationConfig) {

        if (BasicFunctions.isNotEmpty(applicationConfig, applicationConfig.getId())) {
            return ApplicationConfigRepository.findById(applicationConfig.getId());
        }
        return null;
    }

    public Response listALl() {

        Responses responses = new Responses();

        return Response.ok(ApplicationConfigRepository.listAll()).status(responses.getStatus()).build();
    }

    public Response getById(Long id) {

        Responses responses = new Responses();

        return Response.ok(ApplicationConfigRepository.findById(id)).status(responses.getStatus()).build();
    }
}
