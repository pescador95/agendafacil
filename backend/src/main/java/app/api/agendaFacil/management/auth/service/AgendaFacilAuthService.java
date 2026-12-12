package app.api.agendaFacil.management.auth.service;

import app.api.agendaFacil.business.organizacao.entity.Organizacao;
import app.api.agendaFacil.business.organizacao.repository.OrganizacaoRepository;
import app.api.agendaFacil.business.usuario.entity.Usuario;
import app.api.agendaFacil.business.usuario.loader.UsuarioLoader;
import app.api.agendaFacil.management.auth.validator.AgendaFacilAuthValidator;
import app.core.application.ContextManager;
import app.core.application.DTO.Responses;
import app.core.auth.DTO.AuthDTO;
import app.core.auth.JwtClaim;
import app.core.auth.entity.Auth;
import app.core.auth.service.AuthService;
import app.core.helpers.utils.BasicFunctions;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

import java.util.HashSet;
import java.util.Set;

@RequestScoped
public class AgendaFacilAuthService extends ContextManager {

    @Inject
    UsuarioLoader usuarioLoader;
    @Inject
    AgendaFacilAuthValidator agendaFacilAuthValidator;
    @Inject
    JWTParser parser;
    @Inject
    AuthService authService;
    Usuario usuario;

    public Response doLogin(AuthDTO dataDTO, String application) throws ParseException {

        responses = new Responses();

        Auth data = new Auth(dataDTO, application);

        usuario = usuarioLoader.getUserLogin(data);

        responses = agendaFacilAuthValidator.validaAutenticacao(usuario, null, data);

        if (BasicFunctions.isNotEmpty(usuario) && responses.getOk()) {

            Organizacao organizacao = OrganizacaoRepository.findById(usuario.getOrganizacaoDefaultId());

            Set<String> privilegios = new HashSet<>();

            if (usuario.hasRole()) {
                usuario.getPrivilegio().forEach(c -> privilegios.add(c.getPrivilegio()));
            }

            Auth auth = new Auth(usuario.getId(), usuario.getOrganizacaoDefaultId(), organizacao.getZoneId(), organizacao.getTimeZoneOffset(), usuario.getLogin(), privilegios, tenant, null, usuario.admin(), application);

            responses = new Responses(200, auth, usuario.greetings(false));
            return authService.login(responses);
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response doRefresh(AuthDTO dataDTO, String application) throws ParseException {

        responses = new Responses();

        Auth data = new Auth(dataDTO, application);

        String userUUID = parserUUID(data);

        usuario = UsuarioLoader.getUserRefreshLogin(parserLogin(data));

        responses = agendaFacilAuthValidator.validaReautenticacao(usuario, userUUID, data);

        if (BasicFunctions.isNotEmpty(usuario) && responses.getOk()) {

            Organizacao organizacao = OrganizacaoRepository.findById(usuario.getOrganizacaoDefaultId());

            Set<String> privilegios = new HashSet<>();

            if (usuario.hasRole()) {
                usuario.getPrivilegio().forEach(c -> privilegios.add(c.getPrivilegio()));
            }

            Auth auth = new Auth(usuario.getId(), usuario.getOrganizacaoDefaultId(), organizacao.getZoneId(), organizacao.getTimeZoneOffset(), usuario.getLogin(), privilegios, tenant, userUUID, usuario.admin(), application);

            responses = new Responses(200, auth, usuario.greetings(true));
            return authService.refreshToken(responses);
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public String parserLogin(Auth data) throws ParseException {
        return parser.parse(data.getRefreshToken()).getClaim(JwtClaim.UPN.key());
    }

    public String parserUUID(Auth data) throws ParseException {
        return parser.parse(data.getRefreshToken()).getClaim(JwtClaim.USERSESSION_UUID.key());
    }
}
