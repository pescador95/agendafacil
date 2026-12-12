package app.api.agendaFacil.business.atendimento.service;

import app.api.agendaFacil.business.atendimento.DTO.AtendimentoDTO;
import app.api.agendaFacil.business.atendimento.entity.Atendimento;
import app.api.agendaFacil.business.atendimento.filter.AtendimentoFilters;
import app.api.agendaFacil.business.atendimento.loader.AtendimentoLoader;
import app.api.agendaFacil.business.atendimento.manager.AtendimentoManager;
import app.api.agendaFacil.business.atendimento.repository.AtendimentoRepository;
import app.api.agendaFacil.business.atendimento.validator.AtendimentoValidator;
import app.api.agendaFacil.business.pessoa.entity.Pessoa;
import app.api.agendaFacil.business.pessoa.loader.PessoaLoader;
import app.api.agendaFacil.business.usuario.entity.Usuario;
import app.api.agendaFacil.business.usuario.loader.UsuarioLoader;
import app.core.application.DTO.Responses;
import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.TokenExtractor;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static app.api.agendaFacil.business.atendimento.filter.AtendimentoFilters.makeAtendimentoQueryStringByFilters;

@RequestScoped
public class AtendimentoService extends AtendimentoManager {

    protected Atendimento atendimento;
    protected Pessoa pessoa;

    public AtendimentoService() {
        super();
    }

    @Inject
    public AtendimentoService(AtendimentoRepository atendimentoRepository, AtendimentoValidator atendimentoValidator,
                              TokenExtractor context, AtendimentoLoader atendimentoLoader, PessoaLoader pessoaLoader) {
        super(atendimentoRepository, atendimentoValidator, context, atendimentoLoader, pessoaLoader);
    }

    public static List<AtendimentoDTO> toDTO(List<Atendimento> pAtendimento) {

        List<AtendimentoDTO> listAtendimentoDTO = new ArrayList<>();

        pAtendimento.forEach(atendimento -> {

            AtendimentoDTO atendimentoDTO = new AtendimentoDTO(atendimento);

            listAtendimentoDTO.add(atendimentoDTO);
        });

        return listAtendimentoDTO;

    }

    public Response addAtendimento(@NotNull AtendimentoDTO pAtendimentoDTO, Long agendamentoId) {

        responses = new Responses();


        Atendimento newAtendimento = new Atendimento(pAtendimentoDTO, context);

        loadAtendimentoByPessoaData(newAtendimento);

        validaAtendimentoRealizado();

        loadPessoaByAtendimento(newAtendimento);

        if (!responses.hasMessages()) {

            Usuario usuarioAuth = UsuarioLoader.getContextUserAuth(context);

            atendimento = new Atendimento(newAtendimento, agendamentoId, pessoa, tokenExtractor, usuarioAuth);
            atendimentoRepository.create(atendimento);

            responses.setStatus(201);
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response updateAtendimento(@NotNull AtendimentoDTO pAtendimentoDTO, Long agendamentoId) {

        responses = new Responses();

        Atendimento pAtendimento = new Atendimento(pAtendimentoDTO, context);

        loadAtendimentoById(pAtendimento);

        if (BasicFunctions.isNotEmpty(atendimento)) {

            loadPessoaByAtendimento(pAtendimento);

            Usuario usuarioAuth = UsuarioLoader.getContextUserAuth(context);

            atendimento = atendimento.atendimento(atendimento, pAtendimento, agendamentoId, pessoa, context, usuarioAuth);

            atendimentoRepository.update(atendimento);

            responses.setStatus(200);
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response deleteAtendimento(@NotNull List<Long> pListIdAtendimento) {

        responses = new Responses();


        QueryFilter query = AtendimentoFilters.updateField(pListIdAtendimento, Boolean.FALSE);

        atendimentoRepository.update(query);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response reactivateAtendimento(@NotNull List<Long> pListIdAtendimento) {

        responses = new Responses();


        QueryFilter query = AtendimentoFilters.updateField(pListIdAtendimento, Boolean.TRUE);

        atendimentoRepository.update(query);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    private void loadPessoaByAtendimento(Atendimento pAtendimento) {

        pessoa = pessoaLoader.loadPessoaByAtendimento(pAtendimento);
    }

    private void loadAtendimentoByPessoaData(Atendimento pAtendimento) {

        if (BasicFunctions.isNotEmpty(pAtendimento) && BasicFunctions.isValid(pAtendimento.getDataAtendimento())) {
            atendimento = atendimentoLoader.findByPessoaDataAtendimento(pAtendimento);
        }
        if (!atendimentoValidator.validarAtendimento(pAtendimento)) {
            addErrorValidaAtendimento();
        }

    }

    private void loadAtendimentoById(Atendimento pAtendimento) {

        atendimento = AtendimentoLoader.findById(pAtendimento);

        if (!atendimentoValidator.validarAtendimento(pAtendimento)) {
            addErrorValidaAtendimento();
        }
    }

    public void addErrorValidaAtendimento() {
        responses.setMessages("Informe os dados para atualizar o cadastro do Atendimento.");
        responses.setStatus(400);
    }

    public Response list(LocalDate dataAtendimento, LocalDate dataInicio, LocalDate dataFim, Long pessoaId,
                         Long usuarioId, String atividade, String evolucaoSintomas, String avaliacao, String sortQuery,
                         Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder) {

        QueryFilter queryString = makeAtendimentoQueryStringByFilters(dataAtendimento, dataInicio, dataFim, atividade,
                evolucaoSintomas, avaliacao, usuarioId, pessoaId, sortQuery, pageIndex, pageSize, ativo, strgOrder);

        responses = new Responses();

        List<Atendimento> atendimentos = atendimentoLoader.list(queryString);

        return Response.ok(toDTO(atendimentos)).status(responses.getStatus()).build();
    }

    public Response count(LocalDate dataAtendimento, LocalDate dataInicio, LocalDate dataFim, Long pessoaId,
                          Long usuarioId, String atividade, String evolucaoSintomas, String avaliacao, String sortQuery,
                          Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder) {

        QueryFilter queryString = makeAtendimentoQueryStringByFilters(dataAtendimento, dataInicio, dataFim, atividade,
                evolucaoSintomas, avaliacao, usuarioId, pessoaId, sortQuery, pageIndex, pageSize, ativo, strgOrder);

        responses = new Responses();

        Integer count = atendimentoLoader.count(queryString);
        return Response.ok(count).status(responses.getStatus()).build();
    }

    public Response findById(Long pId) {

        responses = new Responses();

        atendimento = AtendimentoLoader.findById(pId);

        if (BasicFunctions.isEmpty(atendimento)) {
            responses.setMessages("Atendimento não localizado.");
            responses.setStatus(404);
        }
        return Response.ok(new AtendimentoDTO(atendimento)).status(responses.getStatus()).build();
    }

    private void validaAtendimentoRealizado() {

        if (BasicFunctions.isNotEmpty(atendimento)) {
            responses.setData(atendimento);
            responses.setMessages("Atendimento já realizado!");
            responses.setStatus(400);
        }
    }

    public Boolean atendimentosDisponiveis(List<Atendimento> atendimentos) {

        if (BasicFunctions.isEmpty(atendimentos)) {
            responses.setMessages("Atendimentos não localizados ou já excluídos.");
            responses.setStatus(404);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    public Response loadLast() {
        responses = new Responses();
        Optional<Atendimento> entity = atendimentoLoader.loadLast();
        if (entity.isEmpty()) {
            responses.setStatus(404);
        }
        return Response.ok(entity.get().getId()).status(responses.getStatus()).build();
    }
}
