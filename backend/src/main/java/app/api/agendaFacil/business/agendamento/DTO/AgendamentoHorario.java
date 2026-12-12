package app.api.agendaFacil.business.agendamento.DTO;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalTime;

public class AgendamentoHorario {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long id;
    private LocalTime horario;


    public AgendamentoHorario() {
    }

    public AgendamentoHorario(Long id, LocalTime horarios) {
        this.id = id;
        this.horario = horarios;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }
}
