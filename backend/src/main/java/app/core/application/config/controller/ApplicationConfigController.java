package app.core.application.config.controller;

import app.core.application.config.entity.ApplicationConfig;
import app.core.application.config.service.ApplicationConfigService;
import app.core.application.tenant.ConfigTenant;
import app.core.helpers.trace.exception.ControllerManager;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@ConfigTenant 
@Path("/admin/applicationConfig")
@RequestScoped

public class ApplicationConfigController extends ControllerManager {

    final ApplicationConfigService applicationConfigService;


    public ApplicationConfigController(ApplicationConfigService applicationConfigService) {
        this.applicationConfigService = applicationConfigService;
    }

    @PUT
    @Path("/admin/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response updateApplication(ApplicationConfig applicationConfig) throws JsonProcessingException {

        return applicationConfigService.update(applicationConfig);
    }

    @POST
    @Path("/admin/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response setApplicationOnRedis() throws JsonProcessingException {

        return applicationConfigService.setApplicationOnRedis();
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response list() {

        return applicationConfigService.listALl();
    }

    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response getById(@PathParam("id") Long pId) {

        return applicationConfigService.getById(pId);
    }

}
