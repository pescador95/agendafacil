package app.api.agendaFacil.management.auth.controller;

import app.api.agendaFacil.management.auth.service.AgendaFacilAuthService;
import app.core.application.tenant.CustomTenantResolver;
import app.core.auth.DTO.AuthDTO;
import app.core.database.redis.RedisService;
import app.core.helpers.trace.exception.ControllerManager;
import app.core.helpers.utils.Info;
import io.smallrye.jwt.auth.principal.ParseException;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/agendafacil/auth")
@RequestScoped
public class AgendaFacilAuthController extends ControllerManager {

    final AgendaFacilAuthService authService;

    final RedisService redisService;
    @Context
    final HttpHeaders headers;
    private final String application = Info.getApplication();

    public AgendaFacilAuthController(AgendaFacilAuthService authService, RedisService redisService, HttpHeaders headers, @HeaderParam(CustomTenantResolver.TENANT_HEADER) String tenant) {
        this.authService = authService;
        this.redisService = redisService;
        this.headers = headers;
        this.authService.setTenant(tenant);
        this.redisService.setTenant(tenant);
    }

    @POST
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response auth(AuthDTO data) throws ParseException {
        return authService.doLogin(data, application);
    }

    @POST
    @Path("/refresh")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response refreshToken(AuthDTO data) throws ParseException {
        return authService.doRefresh(data, application);
    }

    @POST
    @Path("/logout")
    @PermitAll
    public Response logout() throws ParseException {
        return redisService.del(application);
    }

    @POST
    @Path("/flush")
    @RolesAllowed({"admin"})
    public Response flush() {
        return redisService.flushRedis(application);
    }

    @GET
    @Path("/tenants")
    @RolesAllowed({"admin"})
    public Response getAllTenants() {
        return Response.ok(redisService.getAllTenants()).build();
    }

    @GET
    @Path("/sessions")
    @RolesAllowed({"admin"})
    public Response getSessions() {
        return Response.ok(redisService.getAllSessions(application)).build();
    }
}