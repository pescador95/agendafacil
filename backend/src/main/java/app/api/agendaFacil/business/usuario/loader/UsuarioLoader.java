package app.api.agendaFacil.business.usuario.loader;

import app.api.agendaFacil.business.agendamento.DTO.AgendamentoDTO;
import app.api.agendaFacil.business.configuradorAgendamento.DTO.ConfiguradorAgendamentoDTO;
import app.api.agendaFacil.business.configuradorAgendamentoEspecial.DTO.ConfiguradorAgendamentoEspecialDTO;
import app.api.agendaFacil.business.usuario.DTO.CopyUserDTO;
import app.api.agendaFacil.business.usuario.DTO.UsuarioDTO;
import app.api.agendaFacil.business.usuario.DTO.UsuarioSelect;
import app.api.agendaFacil.business.usuario.entity.Usuario;
import app.api.agendaFacil.business.usuario.repository.UsuarioRepository;
import app.core.application.QueryFilter;
import app.core.auth.DTO.AuthDTO;
import app.core.auth.entity.Auth;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.TokenExtractor;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.smallrye.jwt.auth.principal.JWTParser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Context;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@ApplicationScoped
public class UsuarioLoader {

    final UsuarioLoader usuarioLoader;
    final UsuarioRepository usuarioRepository;
    final JWTParser parser;

    public UsuarioLoader(UsuarioLoader usuarioLoader, UsuarioRepository usuarioRepository, JWTParser parser) {
        this.usuarioLoader = usuarioLoader;
        this.usuarioRepository = usuarioRepository;
        this.parser = parser;
    }

    public static PanacheQuery<Usuario> find(String query) {
        return UsuarioRepository.find(query);
    }

    public static Usuario getContextUser(@NotNull TokenExtractor context) {

        if (BasicFunctions.isNotEmpty(context)) {

            String login = context.getUserLogin();
            if (BasicFunctions.isNotEmpty(login)) {
                return UsuarioRepository.findByLogin(login);
            }
        }
        return UsuarioRepository.findBot();
    }

    public static Usuario getContextUser(@NotNull TokenExtractor context, String tenant) {

        if (BasicFunctions.isNotEmpty(context, context.getUserLogin()) && BasicFunctions.isNotNull(tenant) && !tenant.equals("config")) {

            String login = context.getUserLogin();
            if (BasicFunctions.isNotEmpty(login)) {
                return UsuarioRepository.findByLogin(login);
            }
        }
        return UsuarioRepository.findBot();
    }

    public static Usuario getContextUserAuth(@Context @NotNull TokenExtractor context) {

        if (BasicFunctions.isNotEmpty(context, context.getUserLogin())) {

            String login = context.getUserLogin();
            if (BasicFunctions.isNotEmpty(login)) {
                return UsuarioRepository.findByLogin(login);
            }
        }
        return null;
    }

    public static Usuario getUserRefreshLogin(String login) {

        if (BasicFunctions.isNotEmpty(login)) {

            return UsuarioRepository.findByLoginEmail(login);
        }
        return null;
    }

    public List<Usuario> loadListUsuariosByOrganizacaoAndDataAgendamento(AgendamentoDTO pAgendamento) {
        return usuarioRepository.loadListUsuariosByOrganizacaoAndDataAgendamento(pAgendamento);
    }

    public List<UsuarioSelect> loadListUsuariosByOrganizacaoAndDataAgendamentoSelect(AgendamentoDTO pAgendamento) {
        return usuarioRepository.loadListUsuariosByOrganizacaoAndDataAgendamentoSelect(pAgendamento);
    }

    public Set<Usuario> loadListUsuariosByOrganizacaoAndDataAgendamentoSet(AgendamentoDTO pAgendamento) {
        return new HashSet<>(loadListUsuariosByOrganizacaoAndDataAgendamento(pAgendamento));
    }

    public Usuario loadUsuarioByOrganizacao(AgendamentoDTO pAgendamento) {
        return usuarioRepository.loadUsuarioByOrganizacaoAndProfissionalAndTipoAgendamento(pAgendamento);
    }

    public Usuario loadByAgendamento(AgendamentoDTO pAgendamento) {
        if (BasicFunctions.isNotEmpty(pAgendamento, pAgendamento.getProfissionalAgendamento())) {
            return findByUsuario(new Usuario(pAgendamento.getProfissionalAgendamento()));
        }
        return null;
    }

    public Usuario findByConfiguradorAgendamentoEspecial(ConfiguradorAgendamentoEspecialDTO pConfiguradorAgendamentoEspecial) {
        if (BasicFunctions.isNotEmpty(pConfiguradorAgendamentoEspecial, pConfiguradorAgendamentoEspecial.getProfissionalConfigurador())
                && BasicFunctions.isValid(pConfiguradorAgendamentoEspecial.getProfissionalConfigurador())) {
            return UsuarioRepository.findById(pConfiguradorAgendamentoEspecial.getProfissionalConfigurador().getId());
        }
        return null;
    }

    public Usuario findByConfiguradorAgendamento(ConfiguradorAgendamentoDTO pConfiguradorAgendamento) {
        if (BasicFunctions.isNotEmpty(pConfiguradorAgendamento)
                && BasicFunctions.isNotEmpty(pConfiguradorAgendamento.getProfissionalConfigurador())
                && BasicFunctions.isValid(pConfiguradorAgendamento.getProfissionalConfigurador())) {
            return UsuarioRepository.findById(pConfiguradorAgendamento.getProfissionalConfigurador().getId());
        }
        return null;
    }

    public List<Usuario> listByIds(List<Long> profissionaisAusentesId, Boolean ativo) {
        return UsuarioRepository.listByIds(profissionaisAusentesId, ativo);
    }

    public Usuario findByLogin(Usuario pUsuario) {
        if (BasicFunctions.isNotEmpty(pUsuario, pUsuario.getLogin())) {
            return UsuarioRepository.findByLogin(pUsuario.getLogin());
        }
        return null;
    }

    public Usuario findByLoginEmail(String login) {
        if (BasicFunctions.isNotEmpty(login)) {
            return UsuarioRepository.findByLoginEmail(login);
        }
        return null;
    }

    public Usuario findById(Long id) {
        if (BasicFunctions.isNotEmpty(id)) {
            return UsuarioRepository.findById(id);
        }
        return null;
    }

    public Usuario findByUsuarioOrigem(CopyUserDTO entity) {
        if (BasicFunctions.isNotEmpty(entity, entity.getUsuarioOrigem())) {
            return findByUsuario(entity.getUsuarioOrigem());
        }
        return null;
    }

    public Usuario findByUsuarioDestino(CopyUserDTO entity) {
        if (BasicFunctions.isNotEmpty(entity, entity.getUsuarioDestino())) {
            return findByUsuario(entity.getUsuarioDestino());
        }
        return null;
    }

    public Usuario findByUsuario(UsuarioDTO entity) {
        if (BasicFunctions.isNotEmpty(entity)) {
            if (BasicFunctions.isNotEmpty(entity.getId())) {
                return UsuarioRepository.findById(entity.getId());
            }
            if (BasicFunctions.isNotEmpty(entity.getLogin())) {
                return UsuarioRepository.findByLogin(entity.getLogin());
            }
        }
        return null;
    }

    public Usuario findByUsuario(Usuario entity) {
        if (BasicFunctions.isNotEmpty(entity)) {
            if (BasicFunctions.isNotEmpty(entity.getId())) {
                return UsuarioRepository.findById(entity.getId());
            }
            if (BasicFunctions.isNotEmpty(entity.getLogin())) {
                return UsuarioRepository.findByLogin(entity.getLogin());
            }
        }
        return null;
    }

    public Usuario findByToken(AuthDTO auth) {
        if (BasicFunctions.isNotEmpty(auth, auth.getToken())) {
            return UsuarioRepository.findByToken(auth.getToken());
        }
        return null;
    }

    public Usuario getUserLogin(Auth data) {

        if (BasicFunctions.isNotEmpty(data, data.getLogin())) {

            return usuarioLoader.findByLoginEmail(data.getLogin());
        }
        return null;
    }

    public List<Usuario> list(QueryFilter queryFilter) {
        return usuarioRepository.list(queryFilter);
    }

    public List<UsuarioSelect> listSelect(QueryFilter queryFilter) {
        return usuarioRepository.listSelect(queryFilter);
    }

    public Integer count(QueryFilter queryFilter) {
        return usuarioRepository.count(queryFilter);
    }

    public Optional<Usuario> loadLast() {
        return usuarioRepository.findLast(Usuario.class, "ID");
    }
}
