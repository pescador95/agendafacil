package app.core.liquibase.controller;

import app.core.application.tenant.ConfigTenant;
import app.core.application.tenant.CustomTenantResolver;
import app.core.contrato.DTO.ContratoDTO;
import app.core.helpers.trace.exception.ControllerManager;
import app.core.liquibase.service.LiquibaseService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import liquibase.exception.LiquibaseException;

@ConfigTenant 
@Path("/admin/automaticLiquibase")
@RequestScoped
public class AutomaticLiquibaseController extends ControllerManager {

    final LiquibaseService liquibaseService;

    public AutomaticLiquibaseController(LiquibaseService liquibaseService, @HeaderParam(CustomTenantResolver.TENANT_HEADER) String tenant) {
        this.liquibaseService = liquibaseService;
        this.liquibaseService.setTenant(tenant);
    }

    @POST
    @Path("/createAutomatic")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response createAutomaticMigrations(ContratoDTO contrato) {

        return liquibaseService.copyCreateAndExecuteMigrationsByContrato(contrato);
    }

    @POST
    @Path("/copy")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response copyAutomaticMigrations() throws LiquibaseException {

        return liquibaseService.copyNewMigrationsAndRun();
    }

    @POST
    @Path("/executeAutomatic")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response executeAutomaticMigrations(@QueryParam("dropAll") @DefaultValue("false") Boolean dropAll,
                                               @QueryParam("validate") @DefaultValue("true") Boolean validate,
                                               @QueryParam("update") @DefaultValue("true") Boolean update) throws LiquibaseException {

        return liquibaseService.executeMigration(dropAll, validate, update);
    }
}
