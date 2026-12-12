package app.api.agendaFacil.management.scheduler.controller;

import app.core.application.tenant.CustomTenantResolver;
import app.core.helpers.trace.exception.ControllerManager;
import app.core.helpers.trace.monitor.Monitor;
import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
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


@Path("/agendafacil/schedulerServices")
@RequestScoped
@Monitor()
public class AutomaticSchedulerController extends ControllerManager {

    final SchedulerController schedulerController;

    public AutomaticSchedulerController(SchedulerController schedulerController) {
        this.schedulerController = schedulerController;
    }

    @POST
    @Path("/enviarLembrete")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response enviarLembrete(@QueryParam("mensagem") String mensagem,
                                   @QueryParam("whatsppId") Long whatsppId,
                                   @QueryParam("telegramId") Long telegramId) throws IOException, InterruptedException {

        return schedulerController.enviarLembrete(mensagem, whatsppId, telegramId);
    }

    @POST
    @Path("/execute")
    @PermitAll
    @Transactional
    public Response execute(@HeaderParam(CustomTenantResolver.TENANT_HEADER) String tenant) throws IOException, InterruptedException, ParseException {
        return schedulerController.execute(tenant);
    }

}
