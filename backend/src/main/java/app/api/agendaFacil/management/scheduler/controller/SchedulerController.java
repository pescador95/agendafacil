package app.api.agendaFacil.management.scheduler.controller;

import app.api.agendaFacil.business.lembrete.service.LembreteServices;
import app.api.agendaFacil.management.scheduler.service.SchedulerServices;
import app.core.application.DTO.Responses;
import app.core.application.tenant.CustomTenantResolver;
import app.core.helpers.trace.exception.ControllerManager;
import jakarta.annotation.security.PermitAll;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.text.ParseException;

@Path("/agendafacil/scheduler")
public class SchedulerController extends ControllerManager {

    final SchedulerServices schedulerServices;

    final LembreteServices lembreteServices;

    Responses responses = new Responses();

    public SchedulerController(SchedulerServices schedulerServices, LembreteServices lembreteServices, @HeaderParam(CustomTenantResolver.TENANT_HEADER) String tenant) {
        this.schedulerServices = schedulerServices;
        this.lembreteServices = lembreteServices;
        this.schedulerServices.setTenant(tenant);
        this.lembreteServices.setTenant(tenant);
    }

    @POST
    @Path("/enviarLembrete")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response enviarLembrete(@QueryParam("mensagem") String mensagem,
                                   @QueryParam("whatsppId") Long whatsppId,
                                   @QueryParam("telegramId") Long telegramId) throws IOException, InterruptedException {

        return lembreteServices.enviarLembrete(mensagem, whatsppId, telegramId);
    }

    @POST
    @Path("/execute")
    @PermitAll
    @Transactional
    public Response execute(@HeaderParam(CustomTenantResolver.TENANT_HEADER) String tenant) throws IOException, InterruptedException, ParseException {

        this.schedulerServices.setTenant(tenant);
        this.lembreteServices.setTenant(tenant);

        responses = new Responses(200, "Scheduler executado com sucesso");

        schedulerServices.verifyAndRunScheduler(tenant);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }
}
