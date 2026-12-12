package app.api.agendaFacil.business.agendamento.loader;

import app.api.agendaFacil.business.agendamento.entity.Agendamento;
import app.api.agendaFacil.business.agendamento.repository.AgendamentoRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class AgendamentoAutomaticoLoader {

    final AgendamentoAutomaticoLoader agendamentoAutomaticoLoader;
    final AgendamentoRepository agendamentoRepository;

    public AgendamentoAutomaticoLoader(AgendamentoAutomaticoLoader agendamentoAutomaticoLoader, AgendamentoRepository agendamentoRepository) {
        this.agendamentoAutomaticoLoader = agendamentoAutomaticoLoader;
        this.agendamentoRepository = agendamentoRepository;
    }

    public Optional<Agendamento> loadLast() {
        return agendamentoRepository.findLast(Agendamento.class, "ID");
    }
}
