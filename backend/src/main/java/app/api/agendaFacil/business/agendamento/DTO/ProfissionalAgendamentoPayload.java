package app.api.agendaFacil.business.agendamento.DTO;

import app.api.agendaFacil.business.statusAgendamento.entity.StatusAgendamento;
import app.api.agendaFacil.business.usuario.DTO.UsuarioDTO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import java.util.List;

public class ProfissionalAgendamentoPayload {
    @JsonIncludeProperties({"id", "nomeProfissional"})
    private UsuarioDTO profissionalAgendamento;
    @JsonIgnore
    private StatusAgendamento statusAgendamento;
    @JsonIgnore
    private Boolean comPreferencia;
    private List<AgendamentoHorario> horarios;

    public ProfissionalAgendamentoPayload() {
    }

    public ProfissionalAgendamentoPayload(UsuarioDTO profissionalAgendamento, StatusAgendamento statusAgendamento, Boolean comPreferencia, List<AgendamentoHorario> horarios) {
        this.profissionalAgendamento = profissionalAgendamento;
        this.statusAgendamento = statusAgendamento;
        this.comPreferencia = comPreferencia;
        this.horarios = horarios;
    }

    public UsuarioDTO getProfissionalAgendamento() {
        return profissionalAgendamento;
    }

    public void setProfissionalAgendamento(UsuarioDTO profissionalAgendamento) {
        this.profissionalAgendamento = profissionalAgendamento;
    }

    public StatusAgendamento getStatusAgendamento() {
        return statusAgendamento;
    }

    public void setStatusAgendamento(StatusAgendamento statusAgendamento) {
        this.statusAgendamento = statusAgendamento;
    }

    public Boolean getComPreferencia() {
        return comPreferencia;
    }

    public void setComPreferencia(Boolean comPreferencia) {
        this.comPreferencia = comPreferencia;
    }

    public List<AgendamentoHorario> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<AgendamentoHorario> horarios) {
        this.horarios = horarios;
    }
}

