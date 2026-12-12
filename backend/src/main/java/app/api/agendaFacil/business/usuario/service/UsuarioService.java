package app.api.agendaFacil.business.usuario.service;

import app.api.agendaFacil.business.agendamento.DTO.AgendamentoDTO;
import app.api.agendaFacil.business.configuradorAgendamento.DTO.ConfiguradorAgendamentoDTO;
import app.api.agendaFacil.business.configuradorAgendamento.entity.ConfiguradorAgendamento;
import app.api.agendaFacil.business.configuradorAgendamento.loader.ConfiguradorAgendamentoLoader;
import app.api.agendaFacil.business.configuradorAgendamento.service.ConfiguradorAgendamentoService;
import app.api.agendaFacil.business.configuradorAgendamentoEspecial.DTO.ConfiguradorAgendamentoEspecialDTO;
import app.api.agendaFacil.business.configuradorAgendamentoEspecial.entity.ConfiguradorAgendamentoEspecial;
import app.api.agendaFacil.business.configuradorAgendamentoEspecial.loader.ConfiguradorAgendamentoEspecialLoader;
import app.api.agendaFacil.business.organizacao.DTO.OrganizacaoDTO;
import app.api.agendaFacil.business.organizacao.entity.Organizacao;
import app.api.agendaFacil.business.organizacao.loader.OrganizacaoLoader;
import app.api.agendaFacil.business.pessoa.DTO.EntidadeDTO;
import app.api.agendaFacil.business.pessoa.entity.Pessoa;
import app.api.agendaFacil.business.pessoa.loader.PessoaLoader;
import app.api.agendaFacil.business.pessoa.repository.PessoaRepository;
import app.api.agendaFacil.business.tipoAgendamento.DTO.TipoAgendamentoDTO;
import app.api.agendaFacil.business.tipoAgendamento.entity.TipoAgendamento;
import app.api.agendaFacil.business.tipoAgendamento.loader.TipoAgendamentoLoader;
import app.api.agendaFacil.business.usuario.DTO.CopyUserDTO;
import app.api.agendaFacil.business.usuario.DTO.UsuarioDTO;
import app.api.agendaFacil.business.usuario.DTO.UsuarioSelect;
import app.api.agendaFacil.business.usuario.entity.Usuario;
import app.api.agendaFacil.business.usuario.filter.UsuarioFilters;
import app.api.agendaFacil.business.usuario.loader.UsuarioLoader;
import app.api.agendaFacil.business.usuario.manager.UsuarioManager;
import app.api.agendaFacil.business.usuario.repository.UsuarioRepository;
import app.api.agendaFacil.business.usuario.validator.UsuarioValidator;
import app.core.application.DTO.Responses;
import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.TokenExtractor;
import app.core.role.entity.Role;
import app.core.role.loader.RoleLoader;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static app.api.agendaFacil.business.usuario.filter.UsuarioFilters.makeUsuarioQueryStringByFilters;

@RequestScoped
public class UsuarioService extends UsuarioManager {

    private Usuario usuario;
    private Usuario usuarioDestino;
    private Usuario usuarioOrigem;
    private Pessoa pessoa;
    private Organizacao organizacaoDefault;
    private List<Organizacao> organizacoes = new ArrayList<>();
    private List<Role> roles = new ArrayList<>();
    private List<TipoAgendamento> tiposAgendamentos = new ArrayList<>();

    private List<ConfiguradorAgendamento> configuradoresAgendamentos = new ArrayList<>();
    private List<ConfiguradorAgendamentoEspecial> configuradoresAgendamentosEspeciais = new ArrayList<>();

    public UsuarioService() {
        super();
    }

    @Inject
    public UsuarioService(UsuarioRepository usuarioRepository, PessoaRepository pessoaRepository, TokenExtractor tokenExtractor, ConfiguradorAgendamentoService configuradorAgendamentoService, UsuarioValidator usuarioValidator, UsuarioLoader usuarioLoader, PessoaLoader pessoaLoader, RoleLoader roleLoader, OrganizacaoLoader organizacaoLoader, TipoAgendamentoLoader tipoAgendamentoLoader, ConfiguradorAgendamentoEspecialLoader configuradorAgendamentoEspecialLoader, ConfiguradorAgendamentoLoader configuradorAgendamentoLoader) {
        super(usuarioRepository, pessoaRepository, tokenExtractor, configuradorAgendamentoService, usuarioValidator, usuarioLoader, pessoaLoader, roleLoader, organizacaoLoader, tipoAgendamentoLoader, configuradorAgendamentoEspecialLoader, configuradorAgendamentoLoader);
    }

    public static List<UsuarioDTO> toDTO(List<Usuario> usuarios) {

        List<UsuarioDTO> usuarioDTOS = new ArrayList<>();

        usuarios.forEach(usuario -> {

            UsuarioDTO usuarioDTO = new UsuarioDTO(usuario);

            usuarioDTOS.add(usuarioDTO);
        });
        return usuarioDTOS;
    }

    public Response addUser(@NotNull EntidadeDTO entity) {

        Usuario usuarioValidate = new Usuario(entity);

        responses = new Responses();


        loadUsuarioByLogin(usuarioValidate);

        validaUsuario();

        if (BasicFunctions.isEmpty(usuario)) {

            usuario = new Usuario();

            loadByUsuario(usuarioValidate, entity);

            if (!responses.hasMessages()) {

                usuario = new Usuario(entity, pessoa, roles, organizacoes, tiposAgendamentos, tokenExtractor);

                usuarioRepository.create(usuario);

                responses.setStatus(201);
            }
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response updateUser(@NotNull EntidadeDTO entity) {

        responses = new Responses();


        Usuario usuarioValidate = new Usuario(entity);

        loadUsuarioById(usuarioValidate);

        if (BasicFunctions.isNotEmpty(usuario)) {

            loadByUsuario(usuarioValidate, entity);

            if (!responses.hasMessages()) {

                usuario = usuario.usuario(usuario, entity, pessoa, roles, organizacoes, tiposAgendamentos, tokenExtractor);

                usuarioRepository.update(usuario);

                responses.setStatus(200);
            }
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response deleteUser(@NotNull List<Long> pListIdUsuario) {

        responses = new Responses();


        QueryFilter query = UsuarioFilters.updateField(pListIdUsuario, Boolean.FALSE);

        usuarioRepository.update(query);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response reactivateUser(@NotNull List<Long> pListIdUsuario) {

        responses = new Responses();


        QueryFilter query = UsuarioFilters.updateField(pListIdUsuario, Boolean.TRUE);

        usuarioRepository.update(query);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public void loadPessoa(EntidadeDTO entity, Usuario pUsuario) {

        Usuario usuario;

        if (BasicFunctions.isNotEmpty(pUsuario)) {

            usuario = usuarioLoader.findByUsuario(pUsuario);

            if (BasicFunctions.isNotEmpty(usuario)) {
                pessoa = usuario.getPessoa();
            }
        }

        if (BasicFunctions.isEmpty(pessoa) && BasicFunctions.isNotEmpty(entity)) {
            pessoa = pessoaLoader.findByEntidade(entity);

        }

        if (BasicFunctions.isEmpty(pessoa)) {
            persistPessoa(entity);
        }
    }

    public void persistPessoa(EntidadeDTO entity) {

        if (BasicFunctions.isValid(entity.getPessoa())) {

            pessoa = new Pessoa(entity.getPessoa(), tokenExtractor);

        }

        if (BasicFunctions.isEmpty(pessoa)) {
            pessoa = new Pessoa(entity, tokenExtractor, getTenant());
        }

        pessoaRepository.create(pessoa);
    }

    private void loadByUsuario(Usuario pUsuario, EntidadeDTO entity) {

        pessoa = null;
        organizacaoDefault = new Organizacao();
        organizacoes = new ArrayList<>();
        tiposAgendamentos = new ArrayList<>();
        configuradoresAgendamentos = new ArrayList<>();
        configuradoresAgendamentosEspeciais = new ArrayList<>();

        loadPessoa(entity, pUsuario);

        if (BasicFunctions.isNotEmpty(entity, entity.getPrivilegios())) {

            roles = roleLoader.listByListIdRole(entity.getPrivilegios());

            if (!pUsuario.bot()) {
                roles.removeIf(role -> role.getId().equals(Usuario.BOT));
            }
        }

        organizacoes = organizacaoLoader.listByOrganizacoes(pUsuario, entity);

        tiposAgendamentos = tipoAgendamentoLoader.listByTipoAgendamentos(pUsuario, entity);

        organizacaoDefault = organizacaoLoader.findByOrganizacaoDefault(pUsuario);

        configuradoresAgendamentosEspeciais = configuradorAgendamentoEspecialLoader.listByProfissional(pUsuario);

        configuradoresAgendamentos = configuradorAgendamentoLoader.listByProfissional(pUsuario);

        usuarioValidator.validaUsuario(pUsuario, responses, organizacoes, tiposAgendamentos);
    }

    private void loadUsuarioByLogin(Usuario pUsuario) {

        usuario = usuarioLoader.findByLogin(pUsuario);

        if (BasicFunctions.isNotEmpty(usuario)) {
            usuarioValidator.validaUsuario(usuario, responses, usuario.getOrganizacoes(), usuario.getTiposAgendamentos());
        }
    }

    private void loadUsuarioById(Usuario pUsuario) {

        usuario = usuarioLoader.findByUsuario(pUsuario);

        usuarioValidator.validaUsuario(pUsuario, responses, pUsuario.getOrganizacoes(), pUsuario.getTiposAgendamentos());
    }

    public Response findById(Long pId) {


        responses = new Responses();
        return Response.ok(new UsuarioDTO(usuarioLoader.findById(pId))).status(responses.getStatus()).build();
    }

    public Response count(Long id, String login, Long pessoaId, Long organizacaoDefaultId, List<Long> roleId, String nomeprofissional, List<Long> organizacaoId, List<Long> tipoAgendamentoId, Boolean bot, String sortQuery, int pageIndex, int pageSize, Boolean ativo, String strgOrder, String view) {

        responses = new Responses();

        QueryFilter queryString = makeUsuarioQueryStringByFilters(id, login, pessoaId, organizacaoDefaultId, roleId, nomeprofissional, organizacaoId, tipoAgendamentoId, bot, sortQuery, pageIndex, pageSize, ativo, strgOrder, view);

        Integer count = usuarioLoader.count(queryString);

        return Response.ok(count).status(responses.getStatus()).build();
    }

    public Response list(Long id, String login, Long pessoaId, Long organizacaoDefaultId, List<Long> roleId, String nomeprofissional, List<Long> organizacaoId, List<Long> tipoAgendamentoId, Boolean bot, String sortQuery, int pageIndex, int pageSize, Boolean ativo, String strgOrder, String view) {

        responses = new Responses();

        QueryFilter queryString = makeUsuarioQueryStringByFilters(id, login, pessoaId, organizacaoDefaultId, roleId, nomeprofissional, organizacaoId, tipoAgendamentoId, bot, sortQuery, pageIndex, pageSize, ativo, strgOrder, view);

        switch (view) {
            case "select":
                List<UsuarioSelect> usuariosSelect = usuarioLoader.listSelect(queryString);
                return Response.ok(usuariosSelect).status(responses.getStatus()).build();
            default:
                List<Usuario> usuarios = usuarioLoader.list(queryString);
                return Response.ok(toDTO(usuarios)).status(responses.getStatus()).build();
        }
    }

    public Response listForScheduler(LocalDate dataAgendamento, Long organizaao, Long tipoAgendamento, Boolean comPreferencia, String view) {

        responses = new Responses();

        List<Usuario> usuariosFiltrados;
        AgendamentoDTO agendamento = new AgendamentoDTO();
        agendamento.setDataAgendamento(dataAgendamento);
        agendamento.setComPreferencia(comPreferencia);
        if (BasicFunctions.isNotEmpty(tipoAgendamento)) {
            agendamento.setTipoAgendamento(new TipoAgendamentoDTO(tipoAgendamento));
        }
        if (BasicFunctions.isNotEmpty(organizaao)) {
            agendamento.setOrganizacaoAgendamento(new OrganizacaoDTO(organizaao));
        }

        switch (view) {
            case "select":
                List<UsuarioSelect> usuarioSelects = usuarioLoader.loadListUsuariosByOrganizacaoAndDataAgendamentoSelect(agendamento);
                return Response.ok(usuarioSelects).status(responses.getStatus()).build();
            default:
                usuariosFiltrados = usuarioLoader.loadListUsuariosByOrganizacaoAndDataAgendamento(agendamento);
                return Response.ok(toDTO(usuariosFiltrados)).status(responses.getStatus()).build();
        }
    }

    public Response copyUser(@NotNull CopyUserDTO entity) {

        usuarioDestino = usuarioLoader.findByUsuarioDestino(entity);

        usuarioOrigem = usuarioLoader.findByUsuarioOrigem(entity);

        EntidadeDTO entityDTO = new EntidadeDTO(usuarioOrigem);

        loadByUsuario(usuarioOrigem, entityDTO);

        responses = new Responses();


        validaCopyUser();

        if (BasicFunctions.isNotEmpty(usuarioOrigem, usuarioDestino)) {

            if (!responses.hasMessages()) {

                makeCopyFromUsuario(entity);

                usuarioRepository.update(usuarioDestino);

                responses.setStatus(201);
            }
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public void makeCopyFromUsuario(CopyUserDTO copy) {

        if (copy.copyOrganizacaoDefault()) {

            usuarioDestino.setOrganizacaoDefaultId(organizacaoDefault.getId());
        }
        if (copy.copyOrganizacoes()) {

            usuarioDestino.setOrganizacoes(organizacoes);
        }
        if (copy.copyTipoAgendamentos()) {

            usuarioDestino.setTiposAgendamentos(tiposAgendamentos);
        }
        if (copy.getPrivilegios()) {

            usuarioDestino.setPrivilegio(roles);
        }
        if (copy.copyConfiguradorAgendamentoEspecial()) {

            usuarioDestino.setConfiguradoresEspeciais(makeConfiguradoresAgendamentoEspeciaisCopy());
        }
        if (copy.copyConfiguradorAgendamento()) {

            makeConfiguradorAgendamentoCopy();
        }
    }

    public void makeConfiguradorAgendamentoCopy() {

        List<ConfiguradorAgendamento> newConfiguradoresAgendamentos = new ArrayList<>();

        configuradoresAgendamentos.forEach(config -> {
            ConfiguradorAgendamentoDTO configuradorAgendamentoDTO = new ConfiguradorAgendamentoDTO(config);
            configuradorAgendamentoDTO.setId(-1L);
            configuradorAgendamentoDTO.setProfissionalConfigurador(new UsuarioDTO(usuarioDestino));
            newConfiguradoresAgendamentos.add(new ConfiguradorAgendamento(configuradorAgendamentoDTO));
        });

        newConfiguradoresAgendamentos.forEach(config -> {

            configuradorAgendamentoService.addConfiguradorAgendamento(new ConfiguradorAgendamentoDTO(config));
        });
    }

    public List<ConfiguradorAgendamentoEspecial> makeConfiguradoresAgendamentoEspeciaisCopy() {

        List<ConfiguradorAgendamentoEspecial> newConfiguradoresAgendamentosEspeciais = new ArrayList<>();

        configuradoresAgendamentosEspeciais.forEach(config -> {
            ConfiguradorAgendamentoEspecialDTO configuradorAgendamentoEspecialDTO = new ConfiguradorAgendamentoEspecialDTO(config);
            configuradorAgendamentoEspecialDTO.setProfissionalConfigurador(new UsuarioDTO(usuarioDestino));
            newConfiguradoresAgendamentosEspeciais.add(new ConfiguradorAgendamentoEspecial(configuradorAgendamentoEspecialDTO));

        });
        return newConfiguradoresAgendamentosEspeciais;
    }

    private void validaUsuario() {

        if (BasicFunctions.isNotEmpty(usuario)) {

            responses.setMessages("Verifique as informações do Usuário!");
            responses.setStatus(400);
        }
    }

    private void validaUsuarios(List<Usuario> usuarios) {

        if (BasicFunctions.isEmpty(usuarios)) {
            responses.setMessages("Usuários não localizados ou já excluídos.");
            responses.setStatus(404);
        }
    }

    private void validaUsuariosReativados(List<Usuario> usuarios) {

        if (BasicFunctions.isEmpty(usuarios)) {
            responses.setMessages("Usuários não localizados ou já reativados.");
            responses.setStatus(404);
        }
    }

    private void validaCopyUser() {

        if (BasicFunctions.isEmpty(usuarioOrigem) || BasicFunctions.isEmpty(usuarioDestino)) {
            responses.setMessages("Verifique as informações dos usuários!");
            responses.setStatus(400);
        }
    }

    public Response loadLast() {
        responses = new Responses();
        Optional<Usuario> entity = usuarioLoader.loadLast();
        if (entity.isEmpty()) {
            responses.setStatus(404);
        }
        return Response.ok(entity.get().getId()).status(responses.getStatus()).build();
    }
}
