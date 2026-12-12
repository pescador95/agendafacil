package app.api.agendaFacil.management.auth.validator;

import app.api.agendaFacil.business.organizacao.entity.Organizacao;
import app.api.agendaFacil.business.organizacao.loader.OrganizacaoLoader;
import app.api.agendaFacil.business.organizacao.repository.OrganizacaoRepository;
import app.api.agendaFacil.business.usuario.entity.Usuario;
import app.api.agendaFacil.business.usuario.loader.UsuarioLoader;
import app.core.application.DTO.Responses;
import app.core.auth.JwtClaim;
import app.core.auth.entity.Auth;
import app.core.auth.validator.AuthValidator;
import app.core.contrato.loader.ContratoLoader;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.Contexto;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@ApplicationScoped
public class AgendaFacilAuthValidator {

    final ContratoLoader contratoLoader;
    final OrganizacaoLoader organizacaoLoader;
    final UsuarioLoader usuarioLoader;
    final AgendaFacilAuthValidator agendaFacilAuthValidator;
    final JWTParser parser;

    Responses responses;
    Organizacao organizacao;

    @Inject
    AuthValidator authValidator;

    @Inject
    public AgendaFacilAuthValidator(AgendaFacilAuthValidator agendaFacilAuthValidator, ContratoLoader contratoLoader, OrganizacaoLoader organizacaoLoader, JWTParser parser, UsuarioLoader usuarioLoader) {
        this.agendaFacilAuthValidator = agendaFacilAuthValidator;
        this.contratoLoader = contratoLoader;
        this.organizacaoLoader = organizacaoLoader;
        this.parser = parser;
        this.usuarioLoader = usuarioLoader;
    }

    public Responses validaAutenticacao(Usuario usuario, String userUUID, Auth data) {

        responses = new Responses();

        if (BasicFunctions.isNull(usuario)) {

            responses.setMessages("Credenciais não encontradas.");
            responses.setStatus(404);
            responses.setData(data);
            return responses;
        }

        responses = validaUsuarioOrganizacao(usuario, data);
        responses = validaOrganizacao(usuario.getLogin());
        if (responses.getOk()) {
            responses = authValidator.validaContrato(organizacao.getNome(), organizacao.getId(), organizacao.getTenant(), usuario.getLogin(), userUUID, organizacao.getZoneId(), data.getApplication(), usuario.admin());
        }

        return responses;
    }

    public Responses validaReautenticacao(Usuario usuario, String userUUID, Auth data) throws ParseException {

        if (BasicFunctions.isNotEmpty(usuario)) {
            loadOrganizacaoByUsuario(usuario.getOrganizacaoDefaultId());
            responses = validaOrganizacao(usuario.getLogin());
            responses = authValidator.validaContrato(organizacao.getNome(), organizacao.getId(), organizacao.getTenant(), usuario.getLogin(), userUUID, organizacao.getZoneId(), data.getApplication(), usuario.admin());
        }
        responses = validaExpiracaoToken(data);

        return responses;
    }

    public Responses validaUsuarioOrganizacao(Usuario usuario, Auth data) {

        if (BasicFunctions.isNotEmpty(usuario)) {

            loadOrganizacaoByUsuario(usuario.getOrganizacaoDefaultId());

        }

        if (!usuario.checkPassword(data.getPassword())) {

            responses.setMessages("Credenciais inválidas.");
            responses.setStatus(404);
            responses.setData(data);
        }
        return responses;
    }

    public Responses validaOrganizacao(String login) {

        if (BasicFunctions.isEmpty(organizacao)) {

            responses.setMessages(
                    "Não foi possível localizar um contrato para a organização do usuário " + login + ".");
            responses.setStatus(400);
            return responses;
        }
        return responses;
    }

    public Responses validaExpiracaoToken(Auth data) throws ParseException {

        responses = new Responses();

        LocalDateTime expireDate;

        String login = parser.parse(data.getRefreshToken()).getClaim(JwtClaim.UPN.key());

        long expireDateOldToken = parser.parse(data.getRefreshToken()).getClaim(JwtClaim.EXP.key());

        Usuario usuario = usuarioLoader.findByLoginEmail(login);


        organizacao = OrganizacaoRepository.findById(usuario.getOrganizacaoDefaultId());

        expireDate = LocalDateTime.ofInstant(Instant.ofEpochSecond(expireDateOldToken),
                ZoneId.of(organizacao.getZoneId()));

        if (BasicFunctions.isEmpty(usuario) || BasicFunctions.isNotEmpty(usuario) && expireDate.isBefore(Contexto.dataHoraContexto(organizacao.getZoneId()))) {
            responses.setData(data);
            responses.setMessages("Credenciais expiradas.");
            responses.setStatus(400);
        }
        return responses;
    }

    public void loadOrganizacaoByUsuario(Long organizacaoId) {

        organizacao = organizacaoLoader.findById(organizacaoId);
    }
}
