package app.core.recoveryPassword.service;

import app.core.application.DTO.Responses;
import app.core.helpers.utils.TokenExtractor;
import app.core.recoveryPassword.manager.RecoveryPasswordManager;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RequestScoped
@Transactional
public class RecoveryPasswordService extends RecoveryPasswordManager {

    private static final Logger LOGGER = Logger.getLogger(RecoveryPasswordService.class);

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public RecoveryPasswordService() {
        super();
    }

    @Inject
    public RecoveryPasswordService(TokenExtractor context, Mailer mailer) {
        super(context, mailer);
    }

    public Response sendEmail(String email, String subject, String mailText) {

        responses = new Responses();

        executor.submit(() -> {
            try {
                mailer.send(Mail.withText(email, subject, mailText));
            } catch (Exception e) {
                LOGGER.error("erro ao enviar email " + e);
            }
        });

        responses.setMessages("Enviado uma nova senha para o email informado: " + email);
        responses.setStatus(200);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }
}
