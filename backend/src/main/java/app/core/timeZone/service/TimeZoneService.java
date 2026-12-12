package app.core.timeZone.service;

import app.core.application.DTO.Responses;
import app.core.helpers.utils.BasicFunctions;
import app.core.timeZone.DTO.TimeZoneDTO;
import app.core.timeZone.entity.TimeZone;
import app.core.timeZone.repository.TimeZoneRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ApplicationScoped
@Transactional
public class TimeZoneService {

    private TimeZone timeZone;

    private Responses responses;

    public Response list() {

        responses = new Responses();

        List<TimeZone> allTimeZones = ZoneId.getAvailableZoneIds().stream()
                .sorted()
                .map(zoneId -> {
                    ZoneId zone = ZoneId.of(zoneId);
                    String offset = zone.getRules().getOffset(Instant.now()).toString();
                    return new TimeZone(zoneId, offset);
                })
                .toList();

        Responses responses = new Responses();

        responses.setDatas(Collections.singletonList(toDTO(allTimeZones)));

        return Response.ok(responses).status(responses.getStatus()).build();
    }


    public Response get(Long id) {

        responses = new Responses();

        TimeZone timeZone = TimeZoneRepository.findById(id);

        Responses responses = new Responses();

        return Response.ok(new TimeZoneDTO(timeZone)).status(responses.getStatus()).build();
    }

    public Response create(TimeZoneDTO pTimeZone) {

        responses = new Responses();

        TimeZone timeZone = TimeZoneRepository.findByTimeZoneOffset(pTimeZone.getTimeZoneOffset());

        if (timeZone != null) {
            timeZone = new TimeZone(pTimeZone);
            timeZone.persist();
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response createByList(List<TimeZoneDTO> timeZones) {


        List<TimeZone> newTimeZones = new ArrayList<>();
        List<TimeZone> allTimeZones = TimeZone.listAll();

        responses = new Responses();

        timeZones.forEach(timezone -> {
            if (!allTimeZones.contains(timezone)) {
                newTimeZones.add(timeZone);
            }
        });

        if (BasicFunctions.isNotEmpty(newTimeZones)) {
            newTimeZones.forEach(timezone -> {
                timezone.persist();
            });
        }

        Responses responses = new Responses();
        responses.setStatus(201);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }


    public Response update(TimeZoneDTO pTimeZone) {

        responses = new Responses();

        timeZone = new TimeZone(pTimeZone);

        timeZone.persist();

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }


    public Response delete(List<Long> id) {

        responses = new Responses();

        List<TimeZone> timeZones = TimeZoneRepository.findById(id);

        int count = timeZones.size();

        if (BasicFunctions.isNotEmpty(timeZones)) {
            timeZones.forEach(timezone -> {
                timezone.delete();
            });
        }

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    private List<TimeZoneDTO> toDTO(List<TimeZone> entityList) {

        List<TimeZoneDTO> entityDTOList = new ArrayList<>();

        if (BasicFunctions.isNotEmpty(entityList)) {
            entityList.forEach(entity -> {
                entityDTOList.add(new TimeZoneDTO(entity));
            });
        }
        return entityDTOList;
    }
}
