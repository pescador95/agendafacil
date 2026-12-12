package app.core.contrato.controller;

import app.core.application.tenant.ConfigTenant;
import app.core.application.tenant.CustomTenantResolver;
import app.core.contrato.DTO.ContratoDTO;
import app.core.contrato.service.ContratoService;
import app.core.helpers.trace.exception.ControllerManager;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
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
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.List;

@SuppressWarnings("RestParamTypeInspection")
@ConfigTenant
@Path("/admin/contrato")
public class ContratoController extends ControllerManager {

    final ContratoService contratoService;

    public ContratoController(ContratoService contratoService, @HeaderParam(CustomTenantResolver.TENANT_HEADER) String tenant) {
        this.contratoService = contratoService;
        this.contratoService.setTenant(tenant);
    }

    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})

    public Response getById(@PathParam("id") Long pId) {

        return contratoService.findById(pId);
    }

    @GET
    @Path("/count")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response count(@QueryParam("tenant") String tenant,
                          @QueryParam("tipoContrato") Long tipoContrato,
                          @QueryParam("numeroMaximoSessoes") Integer numeroMaximoSessoes,
                          @QueryParam("consideracoes") String consideracoes,
                          @QueryParam("dataContrato") LocalDate dataContrato,
                          @QueryParam("dataTermino") LocalDate dataTermino,
                          @QueryParam("sort") @DefaultValue("desc") @NotNull String sortQuery,
                          @QueryParam("page") @DefaultValue("1") int pageIndex,
                          @QueryParam("size") @DefaultValue("20") int pageSize,
                          @QueryParam("ativo") @DefaultValue("true") Boolean ativo,
                          @QueryParam("strgOrder") @DefaultValue("id") String strgOrder) {

        return contratoService.count(tenant, tipoContrato, numeroMaximoSessoes, consideracoes, dataContrato, dataTermino, sortQuery, pageIndex, pageSize, ativo, strgOrder);
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response list(
            @QueryParam("tenant") String tenant,
            @QueryParam("tipoContrato") Long tipoContrato,
            @QueryParam("numeroMaximoSessoes") Integer numeroMaximoSessoes,
            @QueryParam("consideracoes") String consideracoes,
            @QueryParam("dataContrato") LocalDate dataContrato,
            @QueryParam("dataTermino") LocalDate dataTermino,
            @QueryParam("sort") @DefaultValue("desc") @NotNull String sortQuery,
            @QueryParam("page") @DefaultValue("1") int pageIndex,
            @QueryParam("size") @DefaultValue("20") int pageSize,
            @QueryParam("ativo") @DefaultValue("true") Boolean ativo,
            @QueryParam("strgOrder") @DefaultValue("id") String strgOrder) {

        return contratoService.list(tenant, tipoContrato, numeroMaximoSessoes, consideracoes, dataContrato, dataTermino, sortQuery, pageIndex, pageSize, ativo, strgOrder);
    }

    @POST
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response add(ContratoDTO pContrato) {

        return contratoService.addContrato(pContrato);
    }

    @PUT
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})

    public Response update(ContratoDTO pContrato) {

        return contratoService.updateContrato(pContrato);
    }

    @DELETE
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response deleteList(List<Long> pListIdContrato) {

        return contratoService.deleteContrato(pListIdContrato);
    }

    @PUT
    @Path("/reactivate")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response reactivateList(List<Long> pListIdContrato) {

        return contratoService.reactivateContrato(pListIdContrato);
    }

    @GET
    @Path("/last")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response getLast() {
        return contratoService.loadLast();
    }
}
