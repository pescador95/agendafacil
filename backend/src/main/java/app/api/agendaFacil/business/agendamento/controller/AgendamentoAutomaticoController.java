package app.api.agendaFacil.business.agendamento.controller;

import app.api.agendaFacil.business.agendamento.DTO.AgendamentoDTO;
import app.api.agendaFacil.business.agendamento.service.AgendamentoAutomaticoService;
import app.api.agendaFacil.business.agendamento.service.AgendamentoService;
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
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.text.ParseException;
import java.util.List;


@Path("/agendafacil/agendamento")
public class AgendamentoAutomaticoController extends ControllerManager {

    final AgendamentoService agendamentoService;
    final AgendamentoAutomaticoService agendamentoAutomaticoService;

    public AgendamentoAutomaticoController(AgendamentoService agendamentoService, AgendamentoAutomaticoService agendamentoAutomaticoService, @HeaderParam(CustomTenantResolver.TENANT_HEADER) String tenant) {
        this.agendamentoService = agendamentoService;
        this.agendamentoAutomaticoService = agendamentoAutomaticoService;
        this.agendamentoService.setTenant(tenant);
        this.agendamentoAutomaticoService.setTenant(tenant);
    }

    @POST
    @Path("/bot/listar")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response listFreeAppointmentByUsuario(@QueryParam("reagendar") @DefaultValue("false") Boolean reagendar, AgendamentoDTO pAgendamento) {

        return agendamentoAutomaticoService.listAgendamentosLivresByAgendamento(pAgendamento, reagendar);
    }

    @POST
    @Path("/bot/listar/v2/meusAgendamentos")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response listAppointmentsByPessoaJSON(@QueryParam("reagendar") @DefaultValue("false") Boolean reagendar,
                                                 @QueryParam("JSON") @DefaultValue("true") Boolean json,
                                                 AgendamentoDTO pAgendamento) throws ParseException {

        return agendamentoAutomaticoService.listAgendamentosByPessoa(pAgendamento, reagendar, json);
    }

    @POST
    @Path("/bot/listar/meusAgendamentos")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes("application/json")
    @PermitAll
    public Response listAppointmentsByPessoaTextPlain(@QueryParam("reagendar") @DefaultValue("false") Boolean reagendar,
                                                      @QueryParam("JSON") @DefaultValue("false") Boolean json,
                                                      AgendamentoDTO pAgendamento) throws ParseException {

        return agendamentoAutomaticoService.listAgendamentosByPessoa(pAgendamento, reagendar, json);
    }

    @POST
    @Path("/bot/marcar")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response schedule(AgendamentoDTO pAgendamento) {

        return agendamentoService.marcarAgendamento(pAgendamento);
    }


    @POST
    @Path("/bot/remarcar")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response reschedule(List<AgendamentoDTO> pListAgendamento) {

        return agendamentoService.remarcarAgendamento(pListAgendamento);
    }

    @POST
    @Path("/bot/verificarData")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response checkDate(AgendamentoDTO pAgendamento,
                              @QueryParam("reagendar") @DefaultValue("false") Boolean reagendar) {

        return agendamentoService.checkDataValida(pAgendamento, reagendar);
    }

    @DELETE
    @Path("/bot/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"usuario"})
    public Response deleteList(List<Long> pListIdAgendamento) {

        return agendamentoService.deleteAgendamento(pListIdAgendamento);
    }

    @GET
    @Path("/bot/last")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    public Response getLast() {
        return agendamentoService.loadLast();
    }

}
