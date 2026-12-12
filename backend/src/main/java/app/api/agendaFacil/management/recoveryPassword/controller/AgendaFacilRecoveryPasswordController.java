package app.api.agendaFacil.management.recoveryPassword.controller;

import app.api.agendaFacil.management.recoveryPassword.service.AgendaFacilRecoveryPasswordService;
import app.core.application.tenant.CustomTenantResolver;
import app.core.auth.DTO.AuthDTO;
import app.core.helpers.trace.exception.ControllerManager;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/agendafacil/recoverPassword")
public class AgendaFacilRecoveryPasswordController extends ControllerManager {

    final AgendaFacilRecoveryPasswordService recoveryPasswordService;

    public AgendaFacilRecoveryPasswordController(AgendaFacilRecoveryPasswordService recoveryPasswordService, @HeaderParam(CustomTenantResolver.TENANT_HEADER) String tenant) {
        this.recoveryPasswordService = recoveryPasswordService;
        this.recoveryPasswordService.setTenant(tenant);
    }

    @POST
    @Path("{login}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    public Response sendMail(@PathParam("login") String login) {

        return recoveryPasswordService.doSendEmail(login);
    }

    @PUT
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response update(AuthDTO authDTO) {

        return recoveryPasswordService.doUpdatePassword(authDTO);
    }

    @POST
    @Path("/crypt")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response returnCryptPassword(@QueryParam("password") String password) {

        return recoveryPasswordService.returnCryptPassword(password);
    }

    @GET
    @Path("{login}")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response getToken(@PathParam("login") String login) {

        return recoveryPasswordService.getToken(login);
    }
}