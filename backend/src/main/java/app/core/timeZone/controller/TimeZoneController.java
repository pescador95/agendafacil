package app.core.timeZone.controller;

import app.core.application.tenant.ConfigTenant;
import app.core.helpers.trace.exception.ControllerManager;
import app.core.timeZone.DTO.TimeZoneDTO;
import app.core.timeZone.service.TimeZoneService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@ConfigTenant 
@Path("/admin/admin/timezones")
public class TimeZoneController extends ControllerManager {

    final TimeZoneService timeZoneService;

    public TimeZoneController(TimeZoneService timeZoneService) {
        this.timeZoneService = timeZoneService;
    }

    @GET
    @Path("/admin/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response list() {

        return timeZoneService.list();
    }

    @GET
    @Path("/admin/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @PermitAll
    public Response get(@PathParam("id") Long id) {

        return timeZoneService.get(id);
    }

    @POST
    @Path("/admin/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    @Transactional
    public Response create(TimeZoneDTO pTimeZone) {

        return timeZoneService.create(pTimeZone);
    }

    @POST
    @Path("/admin/list")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    @Transactional
    public Response createByList(List<TimeZoneDTO> timeZones) {

        return timeZoneService.createByList(timeZones);
    }

    @PUT
    @Path("/admin/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    @Transactional
    public Response update(TimeZoneDTO timeZone) {

        return timeZoneService.update(timeZone);
    }

    @DELETE
    @Path("/admin/")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes("application/json")
    @RolesAllowed({"admin"})
    @Transactional
    public Response delete(@PathParam("id") List<Long> id) {

        return timeZoneService.delete(id);
    }
}