package app.api.agendaFacil.business.agendamento.service;

import app.api.agendaFacil.business.agendamento.DTO.AgendamentoDTO;
import app.api.agendaFacil.business.agendamento.DTO.AgendamentoHorario;
import app.api.agendaFacil.business.agendamento.DTO.AgendamentoPayload;
import app.api.agendaFacil.business.agendamento.DTO.ProfissionalAgendamentoPayload;
import app.api.agendaFacil.business.agendamento.entity.Agendamento;
import app.api.agendaFacil.business.agendamento.loader.AgendamentoAutomaticoLoader;
import app.api.agendaFacil.business.agendamento.loader.AgendamentoLoader;
import app.api.agendaFacil.business.agendamento.manager.AgendamentoAutomaticoManager;
import app.api.agendaFacil.business.agendamento.validator.AgendamentoAutomaticoValidator;
import app.api.agendaFacil.business.configuradorAgendamento.entity.ConfiguradorAgendamento;
import app.api.agendaFacil.business.configuradorAgendamento.loader.ConfiguradorAgendamentoLoader;
import app.api.agendaFacil.business.endereco.entity.Endereco;
import app.api.agendaFacil.business.endereco.service.EnderecoService;
import app.api.agendaFacil.business.organizacao.entity.Organizacao;
import app.api.agendaFacil.business.organizacao.loader.OrganizacaoLoader;
import app.api.agendaFacil.business.pessoa.entity.Pessoa;
import app.api.agendaFacil.business.pessoa.loader.PessoaLoader;
import app.api.agendaFacil.business.statusAgendamento.entity.StatusAgendamento;
import app.api.agendaFacil.business.tipoAgendamento.entity.TipoAgendamento;
import app.api.agendaFacil.business.tipoAgendamento.loader.TipoAgendamentoLoader;
import app.api.agendaFacil.business.usuario.DTO.UsuarioDTO;
import app.api.agendaFacil.business.usuario.entity.Usuario;
import app.api.agendaFacil.business.usuario.loader.UsuarioLoader;
import app.api.agendaFacil.business.usuario.service.UsuarioService;
import app.api.agendaFacil.business.usuario.validator.UsuarioValidator;
import app.core.application.DTO.Responses;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.StringFunctions;
import app.core.helpers.utils.TokenExtractor;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.jetbrains.annotations.NotNull;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RequestScoped
public class AgendamentoAutomaticoService extends AgendamentoAutomaticoManager {


    protected TipoAgendamento tipoAgendamento;
    protected Pessoa pessoa;
    protected Usuario profissional;
    protected Organizacao organizacao;
    protected ConfiguradorAgendamento configuradorAgendamento;
    protected List<Agendamento> agendamentos = new ArrayList<>();
    protected List<AgendamentoDTO> agendamentosDTO = new ArrayList<>();
    protected Set<ConfiguradorAgendamento> configuradorAgendamentoList = new HashSet<>();
    protected Set<Usuario> listaProfissionais = new HashSet<>();
    protected Boolean comPreferencia;

    public AgendamentoAutomaticoService() {
        super();
    }

    @Inject
    public AgendamentoAutomaticoService(UsuarioService usuarioService, ConfiguradorAgendamentoLoader configuradorAgendamentoLoader, AgendamentoAutomaticoValidator agendamentoAutomaticoValidator, UsuarioValidator usuarioValidator, TokenExtractor context, AgendamentoLoader agendamentoLoader, AgendamentoAutomaticoLoader agendamentoAutomaticoLoader, UsuarioLoader usuarioLoader, TipoAgendamentoLoader tipoAgendamentoLoader, PessoaLoader pessoaLoader, OrganizacaoLoader organizacaoLoader) {
        super(usuarioService, configuradorAgendamentoLoader, agendamentoAutomaticoValidator, usuarioValidator, context, agendamentoLoader, agendamentoAutomaticoLoader, usuarioLoader, tipoAgendamentoLoader, pessoaLoader, organizacaoLoader);
    }

    public Response listAgendamentosLivresByAgendamento(@NotNull AgendamentoDTO pAgendamento, Boolean reagendar) {

        AgendamentoPayload agendamentoPayload = listAgendamentosLivres(pAgendamento, reagendar);

        if (BasicFunctions.isNotEmpty(agendamentoPayload)) {
            return Response.ok(agendamentoPayload).status(responses.getStatus()).build();
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public AgendamentoPayload listAgendamentosLivres(@NotNull AgendamentoDTO pAgendamento, Boolean reagendar) {

        responses = new Responses();
        responses.setDatas(new ArrayList<>());

        comPreferencia = false;

        if (BasicFunctions.isNotEmpty(pAgendamento)) {
            comPreferencia = pAgendamento.getComPreferencia();
        }

        responses = agendamentoAutomaticoValidator.validarDataAgendamento(pAgendamento, reagendar, comPreferencia);

        if (responses.getOk()) {

            loadByAgendamentoPreferencia(pAgendamento, comPreferencia);

            if (validaProfissionalDisponivel(pAgendamento, comPreferencia)) {

                List<Agendamento> agendamentosLivres = makeAgendamentosByProfissionaisConfiguradores(new Agendamento(pAgendamento), comPreferencia);
                AgendamentoPayload agendamentoPayload = returnAgendamentosLivresPayload(agendamentosLivres, pAgendamento, reagendar);

                if (BasicFunctions.isNotEmpty(agendamentoPayload)) {
                    return agendamentoPayload;
                }
            }
        }
        return null;
    }

    public Boolean profissionalDisponivel(Boolean comPreferencia) {
        return usuarioValidator.checkProfissional(profissional, comPreferencia);
    }

    public Boolean validaProfissionalDisponivel(AgendamentoDTO pAgendamento, Boolean comPreferencia) {

        if (!profissionalDisponivel(comPreferencia)) {
            responses.setData(pAgendamento);
            responses.setMessages("O profissional em questão não estará disponível na data escolhida: "
                    + pAgendamento.getDataAgendamento());
            responses.setStatus(400);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    public AgendamentoPayload returnAgendamentosLivresPayload(List<Agendamento> agendamentosLivresAux, AgendamentoDTO pAgendamento, Boolean reagendar) {

        List<Agendamento> returnAgendamentosLivres;

        if (validaAgendamentoLivre(agendamentosLivresAux, pAgendamento)) {

            returnAgendamentosLivres = agendamentoLoader.makeAgendamentosLivres(agendamentosLivresAux,
                    agendamentosDTO, reagendar);

            if (BasicFunctions.isEmpty(returnAgendamentosLivres)) {
                responses.setMessages("Não há horário disponível.");
                responses.setStatus(404);
                return null;
            }
            return makeAgendamentosLivresPayload(returnAgendamentosLivres);
        }
        return null;
    }

    public void loadByAgendamentoPreferencia(AgendamentoDTO pAgendamento, Boolean comPreferencia) {

        if (comPreferencia) {
            loadWithPreferencia(pAgendamento);
        }

        if (!comPreferencia) {
            loadWithoutPreferencia(pAgendamento);
        }

        tipoAgendamento = tipoAgendamentoLoader.loadTipoAgendamentoByAgendamento(pAgendamento);

        pessoa = pessoaLoader.loadPessoaByAgendamento(pAgendamento);

        organizacao = organizacaoLoader.loadByOrganizacao(pAgendamento);
    }

    public void loadWithPreferencia(AgendamentoDTO pAgendamento) {

        configuradorAgendamento = configuradorAgendamentoLoader.loadConfiguradorByUsuarioOrganizacao(pAgendamento);

        if (BasicFunctions.isNotEmpty(configuradorAgendamento)) {
            configuradorAgendamentoList.add(configuradorAgendamento);
        }

        agendamentos = new ArrayList<>(agendamentoLoader.loadListAgendamentosByUsuarioDataAgenda(pAgendamento));

        agendamentosDTO = toDTO(agendamentos);

        profissional = usuarioLoader.loadUsuarioByOrganizacao(pAgendamento);

        if (BasicFunctions.isNotEmpty(profissional)) {
            listaProfissionais.add(profissional);
        }
    }

    public void loadWithoutPreferencia(AgendamentoDTO pAgendamento) {

        configuradorAgendamentoList = configuradorAgendamentoLoader.listConfiguradoresByOrganizacao(pAgendamento);

        agendamentos = agendamentoLoader.loadListAgendamentosByDataAgenda(pAgendamento);

        agendamentosDTO = toDTO(agendamentos);

        listaProfissionais = usuarioLoader.loadListUsuariosByOrganizacaoAndDataAgendamentoSet(pAgendamento);

    }

    public List<Agendamento> makeAgendamentosByProfissionaisConfiguradores(Agendamento pAgendamento, Boolean comPreferencia) {

        List<Agendamento> agendamentosLivres;

        List<Agendamento> returnAgendamentosLivres = new ArrayList<>();

        StatusAgendamento statusAgendamento = StatusAgendamento.statusLivre();

        if (BasicFunctions.isNotNull(listaProfissionais, configuradorAgendamentoList)) {

            for (Usuario profissional : listaProfissionais) {

                ConfiguradorAgendamento forConfiguradorAgendamento;

                forConfiguradorAgendamento = configuradorAgendamentoList.stream().filter(config -> config.getProfissionalConfigurador().getId().equals(profissional.getId())).findFirst().orElse(null);

                if (BasicFunctions.isNotEmpty(forConfiguradorAgendamento)
                        && forConfiguradorAgendamento.getProfissionalConfigurador().getId().equals(profissional.getId())) {

                    String mensagem = validaUsuarioDisponivel(forConfiguradorAgendamento, pAgendamento, comPreferencia);

                    if (BasicFunctions.isNotEmpty(mensagem)) {
                        responses.setMessages(mensagem);
                    }
                    pAgendamento.setPessoaAgendamento(pessoa);
                    pAgendamento.setTipoAgendamento(tipoAgendamento);
                    pAgendamento.setOrganizacaoAgendamento(organizacao);
                    pAgendamento.setProfissionalAgendamento(profissional);
                    pAgendamento.setStatusAgendamento(statusAgendamento);
                    if (responses.getOk()) {
                        agendamentosLivres = agendamentoLoader.makeListAgendamentosByProfissionalAgendamento(pAgendamento, forConfiguradorAgendamento);
                        if (BasicFunctions.isNotEmpty(agendamentosLivres)) {
                            returnAgendamentosLivres.addAll(agendamentosLivres);
                        }
                    }
                }
            }
        }
        return returnAgendamentosLivres;
    }

    public Boolean validaAgendamentoLivre(List<Agendamento> agendamentosLivresAux, AgendamentoDTO pAgendamento) {
        if (!BasicFunctions.isNotEmpty(agendamentosLivresAux)) {
            horariosIndisponiveis(pAgendamento);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    public void horariosIndisponiveis(AgendamentoDTO pAgendamento) {
        responses.setData(pAgendamento);
        if (BasicFunctions.isEmpty(responses.getMessages())) {
            responses.setMessages("Não existe horários disponíveis para a seguinte data: "
                    + pAgendamento.getDataAgendamento() + " na Empresa: " + organizacao.getNome() + ".");
        }
        responses.setStatus(400);
    }

    public String validaUsuarioDisponivel(ConfiguradorAgendamento configuradorAgendamento, Agendamento pAgendamento, Boolean comPreferencia) {
        String mensagem = "";

        if (configuradorAgendamento.naoAtendeFimDeSemana(pAgendamento.getDataAgendamento())) {
            responses.setData(pAgendamento);
            responses.setStatus(400);

            mensagem = mensagemUsuarioIndisponivel(comPreferencia);
            responses.setOk(Boolean.FALSE);
            mensagem += " para atendimentos " + AgendamentoService.nomeSemana(pAgendamento.getDataAgendamento()) + ": " + pAgendamento.getDataAgendamento() + " na Empresa: " + organizacao.getNome() + ".";
        }
        return mensagem;
    }

    public String mensagemUsuarioIndisponivel(Boolean comPreferencia) {

        if (comPreferencia) {
            return "O profissional " + profissional.getLogin() + " em questão não estará disponível";
        }
        return "Não há nenhum profissional disponível";
    }


    private List<AgendamentoDTO> toDTO(List<Agendamento> entityList) {

        List<AgendamentoDTO> entityDTOList = new ArrayList<>();

        if (BasicFunctions.isNotEmpty(entityList)) {
            entityList.forEach(entity -> {
                entityDTOList.add(new AgendamentoDTO(entity));
            });
        }
        return entityDTOList;
    }

    public Response loadLast() {
        responses = new Responses();
        Optional<Agendamento> entity = agendamentoLoader.loadLast();
        if (entity.isEmpty()) {
            responses.setStatus(404);
        }
        return Response.ok(entity.get().getId()).status(responses.getStatus()).build();
    }

    public Response listAgendamentosByPessoa(AgendamentoDTO pAgendamento, Boolean reagendar, Boolean json) throws ParseException {

        responses = new Responses();

        List<Agendamento> agendamentos = agendamentoLoader.listByPessoaDataAgendamentoStatusAgendadoAndReagendar(pAgendamento, reagendar);

        agendamentosDTODisponiveis(agendamentos);

        if (!responses.getOk()) {
            return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
        }

        responses.setStatus(200);

        if (json) {
            return Response.ok(makeAgendamentosLivresPayloadPorData(agendamentos)).status(responses.getStatus()).build();
        }
        return Response.ok(montarMensagemAgendamentos(agendamentos)).status(responses.getStatus()).build();
    }

    public Boolean agendamentosDTODisponiveis(List<Agendamento> agendamentosDTO) {

        return agendamentosDisponiveis(agendamentosDTO);
    }

    public Boolean agendamentosDisponiveis(List<Agendamento> agendamentos) {

        if (BasicFunctions.isEmpty(agendamentos)) {
            responses.setMessages("Agendamentos não localizados ou já excluídos.");
            responses.setStatus(404);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }


    public AgendamentoPayload makeAgendamentosLivresPayload(List<Agendamento> agendamentosFiltrados) {

        if (BasicFunctions.isEmpty(agendamentosFiltrados)) {
            return null;
        }

        Agendamento first = agendamentosFiltrados.get(0);

        AgendamentoPayload payload = new AgendamentoPayload(
                first.getDataAgendamento(),
                first.getOrganizacaoAgendamento().getEndereco(),
                first.getPessoaAgendamento(),
                first.getOrganizacaoAgendamento(),
                first.getTipoAgendamento(),
                new ArrayList<>()
        );

        for (Agendamento agendamento : agendamentosFiltrados) {
            Usuario profissional = agendamento.getProfissionalAgendamento();

            ProfissionalAgendamentoPayload horarioPayload = payload.getProfissionaisDisponiveis().stream()
                    .filter(h -> h.getProfissionalAgendamento().getId().equals(profissional.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        ProfissionalAgendamentoPayload novo = new ProfissionalAgendamentoPayload(
                                new UsuarioDTO(profissional),
                                agendamento.getStatusAgendamento(),
                                agendamento.getComPreferencia(),
                                new ArrayList<>()
                        );
                        payload.getProfissionaisDisponiveis().add(novo);
                        return novo;
                    });

            horarioPayload.getHorarios().add(new AgendamentoHorario(agendamento.getId(), agendamento.getHorarioAgendamento()));
        }

        return payload;
    }

    public List<AgendamentoPayload> makeAgendamentosLivresPayloadPorData(List<Agendamento> agendamentosFiltrados) {

        if (BasicFunctions.isEmpty(agendamentosFiltrados)) {
            return new ArrayList<>();
        }


        Map<String, AgendamentoPayload> mapPayloads = new LinkedHashMap<>();

        for (Agendamento agendamento : agendamentosFiltrados) {

            String key = agendamento.getDataAgendamento() + "-" +
                    agendamento.getOrganizacaoAgendamento().getEndereco().getId() + "-" +
                    agendamento.getPessoaAgendamento().getId() + "-" +
                    agendamento.getOrganizacaoAgendamento().getId() + "-" +
                    agendamento.getTipoAgendamento().getId();

            AgendamentoPayload payload = mapPayloads.computeIfAbsent(key, k ->
                    new AgendamentoPayload(
                            agendamento.getDataAgendamento(),
                            agendamento.getOrganizacaoAgendamento().getEndereco(),
                            agendamento.getPessoaAgendamento(),
                            agendamento.getOrganizacaoAgendamento(),
                            agendamento.getTipoAgendamento(),
                            new ArrayList<>()
                    )
            );

            Usuario profissional = agendamento.getProfissionalAgendamento();

            ProfissionalAgendamentoPayload horarioPayload = payload.getProfissionaisDisponiveis().stream()
                    .filter(h -> h.getProfissionalAgendamento().getId().equals(profissional.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        ProfissionalAgendamentoPayload novo = new ProfissionalAgendamentoPayload(
                                new UsuarioDTO(profissional),
                                agendamento.getStatusAgendamento(),
                                agendamento.getComPreferencia(),
                                new ArrayList<>()
                        );
                        payload.getProfissionaisDisponiveis().add(novo);
                        return novo;
                    });

            horarioPayload.getHorarios().add(new AgendamentoHorario(agendamento.getId(), agendamento.getHorarioAgendamento()));
        }

        return new ArrayList<>(mapPayloads.values());
    }

    public String montarMensagemAgendamentos(List<Agendamento> agendamentosFiltrados) throws ParseException {
        if (BasicFunctions.isEmpty(agendamentosFiltrados)) {
            return "Não há agendamentos disponíveis.";
        }

        StringBuilder message = new StringBuilder();
        message.append("Aqui estão os agendamentos de ").append(agendamentosFiltrados.getFirst().getPessoaAgendamento().getNome()).append(":\n\n");


        Map<Long, List<Agendamento>> agendamentosPorOrganizacao = agendamentosFiltrados.stream()
                .collect(Collectors.groupingBy(a -> a.getOrganizacaoAgendamento().getId(), LinkedHashMap::new, Collectors.toList()));

        for (Map.Entry<Long, List<Agendamento>> orgEntry : agendamentosPorOrganizacao.entrySet()) {
            List<Agendamento> listaOrg = orgEntry.getValue();
            Organizacao organizacao = listaOrg.get(0).getOrganizacaoAgendamento();
            Endereco endereco = listaOrg.get(0).getOrganizacaoAgendamento().getEndereco();

            message.append(organizacao.getNome()).append("\n")
                    .append("Endereço: ").append(EnderecoService.makeEnderecoString(endereco)).append("\n")
                    .append("Contato: ").append(StringFunctions.makeMaskCelularFormatter(organizacao.getCelular())).append("\n\n");


            Map<LocalDate, List<Agendamento>> agendamentosPorData = listaOrg.stream()
                    .collect(Collectors.groupingBy(Agendamento::getDataAgendamento, LinkedHashMap::new, Collectors.toList()));

            for (Map.Entry<LocalDate, List<Agendamento>> dataEntry : agendamentosPorData.entrySet()) {
                LocalDate data = dataEntry.getKey();
                List<Agendamento> listaData = dataEntry.getValue();

                message.append("Data: ").append(StringFunctions.dataFormatter(LocalDate.parse(data.toString()))).append("\n\n");

                Map<Long, List<Agendamento>> agendamentosPorProfissional = listaData.stream()
                        .collect(Collectors.groupingBy(a -> a.getProfissionalAgendamento().getId(), LinkedHashMap::new, Collectors.toList()));

                for (Map.Entry<Long, List<Agendamento>> profEntry : agendamentosPorProfissional.entrySet()) {
                    Usuario profissional = profEntry.getValue().get(0).getProfissionalAgendamento();
                    String tipo = profEntry.getValue().get(0).getTipoAgendamento().getTipoAgendamento();

                    message.append("Profissional: ").append(profissional.nomeProfissional()).append("\n")
                            .append("Tipo: ").append(tipo).append("\n\n");

                    message.append("Horários:\n");
                    List<LocalTime> horarios = profEntry.getValue().stream()
                            .map(Agendamento::getHorarioAgendamento)
                            .sorted()
                            .toList();

                    for (LocalTime h : horarios) {
                        message.append(" - ").append(h.toString(), 0, 5).append("\n");
                    }

                    message.append("\n");
                }

                message.append("-------------------------\n\n");
            }
        }

        return message.toString();
    }

}