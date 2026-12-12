package app.core.recoveryPassword.manager;

import app.core.application.ContextManager;
import app.core.application.DTO.Responses;
import app.core.helpers.utils.TokenExtractor;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public abstract class RecoveryPasswordManager extends ContextManager {

    protected final Mailer mailer;
    protected final TokenExtractor context;

    protected Responses responses;

    protected RecoveryPasswordManager() {
        super();
        this.mailer = null;
        this.context = null;
    }

    protected RecoveryPasswordManager(TokenExtractor context, Mailer mailer) {
        super(context);
        this.mailer = mailer;
        this.context = context;
    }
}
