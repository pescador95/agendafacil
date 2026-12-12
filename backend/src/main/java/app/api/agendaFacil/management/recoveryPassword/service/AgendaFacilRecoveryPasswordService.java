package app.api.agendaFacil.management.recoveryPassword.service;

import app.api.agendaFacil.business.organizacao.loader.OrganizacaoLoader;
import app.api.agendaFacil.business.pessoa.entity.Entidade;
import app.api.agendaFacil.business.pessoa.loader.PessoaLoader;
import app.api.agendaFacil.business.usuario.entity.Usuario;
import app.api.agendaFacil.business.usuario.loader.UsuarioLoader;
import app.core.application.DTO.Responses;
import app.core.auth.DTO.AuthDTO;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.Contexto;
import app.core.helpers.utils.StringFunctions;
import app.core.helpers.utils.TokenExtractor;
import app.core.recoveryPassword.manager.RecoveryPasswordManager;
import app.core.recoveryPassword.service.RecoveryPasswordService;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;


@RequestScoped
@Transactional
public class AgendaFacilRecoveryPasswordService extends RecoveryPasswordManager {

    @Inject
    RecoveryPasswordService recoveryPasswordService;
    @Inject
    UsuarioLoader usuarioLoader;
    @Inject
    PessoaLoader pessoaLoader;
    @Inject
    OrganizacaoLoader organizacaoLoader;
    private Usuario usuario;
    private Entidade pessoa;

    public AgendaFacilRecoveryPasswordService() {
        super();
    }

    @Inject
    public AgendaFacilRecoveryPasswordService(TokenExtractor context, Mailer mailer) {
        super(context, mailer);
    }

    public Response doSendEmail(String login) {

        responses = new Responses();


        loadByLogin(login);

        if (usuarioEncontrado()) {

            String token = StringFunctions.createToken(20);
            String recoveryUrl = recoveryUrl(token);

            usuario.setDataToken(Contexto.dataHoraContexto().plusMinutes(10));
            usuario.setToken(token);
            usuario.setAlterarSenha(Boolean.TRUE);
            usuario.persist();

            return recoveryPasswordService.sendEmail(pessoa.getEmail(), mailSubject(), mailText(recoveryUrl));
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response doUpdatePassword(AuthDTO auth) {

        responses = new Responses();

        Usuario userUpdating;

        userUpdating = usuarioLoader.findByToken(auth);

        if (canChangePassword(userUpdating)) {

            userUpdating.setNewPassword(auth.getPassword());
            userUpdating.persist();

            responses.setMessages("Senha atualizada com sucesso.");
            responses.setStatus(200);
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response returnCryptPassword(String password) {

        responses = new Responses();

        String cryptoPassword = BasicFunctions.setCryptedPassword(password);

        responses.setMessages((password));
        responses.setMessages(cryptoPassword);
        responses.setStatus(200);
        responses.setOk(true);

        return Response.ok(responses).status(responses.getStatus()).build();
    }

    public Boolean canChangePassword(Usuario userChecking) {

        if (BasicFunctions.isNull(userChecking)) {
            responses.setMessages("Usuário não encontrado ou token inexistente.");
            responses.setStatus(400);
            return Boolean.FALSE;
        }

        if (BasicFunctions.isNotEmpty(userChecking) && userChecking.canChangePassword()) {
            return Boolean.TRUE;
        }
        responses.setMessages("O prazo de 10 minutos do Token expirou.");
        responses.setStatus(400);
        return Boolean.FALSE;
    }

    public Boolean usuarioEncontrado() {

        if (BasicFunctions.isNotEmpty(usuario) && usuario.getAtivo() && BasicFunctions.isNotEmpty(pessoa)) {
            return Boolean.TRUE;
        }
        responses.setMessages("Não foi possível localizar um cadastro com o email informado.");
        responses.setStatus(400);
        return Boolean.FALSE;
    }


    public void loadByLogin(String login) {
        usuario = usuarioLoader.findByLoginEmail(login);
        if (BasicFunctions.isNotNull(usuario)) {
            pessoa = pessoaLoader.findByUsuario(usuario);
        }
    }

    public String mailSubject() {
        return "Agenda Fácil - Recuperação de Senha";
    }

    public String mailText(String recoveryUrl) {
        return "Olá, " + pessoa.getNome() + "!\n"
                + "Acesse o link a seguir para redefinir a sua senha: \n" + recoveryUrl;
    }

    public String recoveryUrl(String token) {
        return Contexto.getAgendaFacilUrl(getTenant()) + "/recoverPassword?token=" + token;
    }

    public Response getToken(String login) {

        responses = new Responses();

        loadByLogin(login);

        if (!usuarioEncontrado()) {
            responses.setStatus(404);
        }
        return Response.ok(usuario.getToken()).status(responses.getStatus()).build();
    }
}
