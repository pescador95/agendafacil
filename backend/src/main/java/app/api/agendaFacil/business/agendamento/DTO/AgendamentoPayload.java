package app.api.agendaFacil.business.agendamento.DTO;

import app.api.agendaFacil.business.endereco.entity.Endereco;
import app.api.agendaFacil.business.endereco.service.EnderecoService;
import app.api.agendaFacil.business.organizacao.entity.Organizacao;
import app.api.agendaFacil.business.pessoa.entity.Pessoa;
import app.api.agendaFacil.business.tipoAgendamento.entity.TipoAgendamento;
import app.core.helpers.utils.BasicFunctions;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import java.time.LocalDate;
import java.util.List;

public class AgendamentoPayload {

    private LocalDate dataAgendamento;
    private String endereco;
    @JsonIncludeProperties({"nome", "celular"})
    private Pessoa pessoaAgendamento;
    @JsonIncludeProperties({"nome", "celular"})
    private Organizacao organizacaoAgendamento;
    @JsonIncludeProperties({"tipoAgendamento"})
    private TipoAgendamento tipoAgendamento;
    private List<ProfissionalAgendamentoPayload> profissionaisDisponiveis;

    public AgendamentoPayload() {
    }

    public AgendamentoPayload(LocalDate dataAgendamento, Endereco endereco, Pessoa pessoaAgendamento, Organizacao organizacaoAgendamento, TipoAgendamento tipoAgendamento, List<ProfissionalAgendamentoPayload> horarios) {
        this.dataAgendamento = dataAgendamento;
        if (BasicFunctions.isNotEmpty(organizacaoAgendamento)) {
            this.endereco = EnderecoService.makeEnderecoString(endereco);
        }
        this.pessoaAgendamento = pessoaAgendamento;
        this.organizacaoAgendamento = organizacaoAgendamento;
        this.tipoAgendamento = tipoAgendamento;
        this.profissionaisDisponiveis = horarios;
    }

    public LocalDate getDataAgendamento() {
        return dataAgendamento;
    }

    public void setDataAgendamento(LocalDate dataAgendamento) {
        this.dataAgendamento = dataAgendamento;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public Pessoa getPessoaAgendamento() {
        return pessoaAgendamento;
    }

    public void setPessoaAgendamento(Pessoa pessoaAgendamento) {
        this.pessoaAgendamento = pessoaAgendamento;
    }

    public Organizacao getOrganizacaoAgendamento() {
        return organizacaoAgendamento;
    }

    public void setOrganizacaoAgendamento(Organizacao organizacaoAgendamento) {
        this.organizacaoAgendamento = organizacaoAgendamento;
    }

    public TipoAgendamento getTipoAgendamento() {
        return tipoAgendamento;
    }

    public void setTipoAgendamento(TipoAgendamento tipoAgendamento) {
        this.tipoAgendamento = tipoAgendamento;
    }

    public List<ProfissionalAgendamentoPayload> getProfissionaisDisponiveis() {
        return profissionaisDisponiveis;
    }

    public void setProfissionaisDisponiveis(List<ProfissionalAgendamentoPayload> profissionaisDisponiveis) {
        this.profissionaisDisponiveis = profissionaisDisponiveis;
    }

    public void addHorarios(List<ProfissionalAgendamentoPayload> horarios) {
        this.profissionaisDisponiveis.addAll(horarios);
    }
}


