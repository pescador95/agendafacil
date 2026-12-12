package app.api.agendaFacil.business.usuario.controller;

import app.api.agendaFacil.business.pessoa.DTO.EntidadeDTO;
import app.api.agendaFacil.business.usuario.DTO.CopyUserDTO;
import app.api.agendaFacil.business.usuario.service.UsuarioService;
import app.core.application.tenant.CustomTenantResolver;
import app.core.helpers.trace.exception.ControllerManager;
import jakarta.annotation.security.PermitAll;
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
@Path("/agendafacil/usuario")
public class UsuarioController extends ControllerManager {

    final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService, @HeaderParam(CustomTenantResolver.TENANT_HEADER) String tenant) {
        this.usuarioService = usuarioService;
        this.usuarioService.setTenant(tenant);
    }

    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"usuario"})
    public Response getById(@PathParam("id") Long pId) {

        return usuarioService.findById(pId);
    }

    @GET
    @Path("/count")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"usuario"})
    public Response count(@QueryParam("id") Long id,
                          @QueryParam("login") String login,
                          @QueryParam("pessoaId") Long pessoaId,
                          @QueryParam("organizacaoDefaultId") Long organizacaoDefaultId,
                          @QueryParam("roleId") List<Long> roleId,
                          @QueryParam("nomeprofissional") String nomeprofissional,
                          @QueryParam("organizacaoId") List<Long> organizacaoId,
                          @QueryParam("tipoAgendamentoId") List<Long> tipoAgendamentoId,
                          @QueryParam("bot") Boolean bot,
                          @QueryParam("sort") @DefaultValue("desc") @NotNull String sortQuery,
                          @QueryParam("page") @DefaultValue("1") int pageIndex,
                          @QueryParam("size") @DefaultValue("20") int pageSize,
                          @QueryParam("ativo") @DefaultValue("true") Boolean ativo,
                          @QueryParam("strgOrder") @DefaultValue("id") String strgOrder,
                          @HeaderParam("view") @DefaultValue("detail") String view) {

        return usuarioService.count(id, login, pessoaId, organizacaoDefaultId, roleId, nomeprofissional, organizacaoId, tipoAgendamentoId, bot, sortQuery, pageIndex, pageSize, ativo, strgOrder, view);
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"usuario"})
    public Response list(
            @QueryParam("id") Long id,
            @QueryParam("login") String login,
            @QueryParam("pessoaId") Long pessoaId,
            @QueryParam("organizacaoDefaultId") Long organizacaoDefaultId,
            @QueryParam("roleId") List<Long> roleId,
            @QueryParam("nomeprofissional") String nomeprofissional,
            @QueryParam("organizacaoId") List<Long> organizacaoId,
            @QueryParam("tipoAgendamentoId") List<Long> tipoAgendamentoId,
            @QueryParam("bot") Boolean bot,
            @QueryParam("sort") @DefaultValue("desc") @NotNull String sortQuery,
            @QueryParam("page") @DefaultValue("1") int pageIndex,
            @QueryParam("size") @DefaultValue("20") int pageSize,
            @QueryParam("ativo") @DefaultValue("true") Boolean ativo,
            @QueryParam("strgOrder") @DefaultValue("id") String strgOrder,
            @HeaderParam("view") @DefaultValue("detail") String view) {

        return usuarioService.list(id, login, pessoaId, organizacaoDefaultId, roleId, nomeprofissional, organizacaoId, tipoAgendamentoId, bot, sortQuery, pageIndex, pageSize, ativo, strgOrder, view);
    }

    @GET
    @Path("/bot")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response listForScheduler(
            @QueryParam("dataAgendamento") @DefaultValue("1970-01-01") LocalDate dataAgendamento,
            @QueryParam("organizacao") @DefaultValue("1") Long organizaao,
            @QueryParam("tipoAgendamento") @DefaultValue("1") Long tipoAgendamento,
            @QueryParam("comPreferencia") @DefaultValue("true") boolean comPreferencia,
            @HeaderParam("view") @DefaultValue("detail") String view) {

        return usuarioService.listForScheduler(dataAgendamento, organizaao, tipoAgendamento, comPreferencia, view);
    }

    @POST
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"usuario"})
    public Response add(EntidadeDTO entity) {

        return usuarioService.addUser(entity);
    }

    @PUT
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"usuario"})
    public Response update(EntidadeDTO entity) {

        return usuarioService.updateUser(entity);
    }

    @DELETE
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"usuario"})
    public Response deleteList(List<Long> pListIdUsuario) {

        return usuarioService.deleteUser(pListIdUsuario);
    }

    @PUT
    @Path("/reactivate")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"usuario"})
    public Response reactivateList(List<Long> pListIdUsuario) {

        return usuarioService.reactivateUser(pListIdUsuario);
    }

    @POST
    @Path("/copy")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"usuario"})
    public Response copy(CopyUserDTO entity) {

        return usuarioService.copyUser(entity);
    }

    @GET
    @Path("/last")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response getLast() {
        return usuarioService.loadLast();
    }
}
