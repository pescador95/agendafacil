package app.api.agendaFacil.management.rotina.manager;

import app.core.application.ContextManager;
import app.core.application.DTO.Responses;
import app.core.helpers.utils.TokenExtractor;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public abstract class RotinaManager extends ContextManager {

    protected final TokenExtractor context;
    protected Responses responses;
    protected String query;

    protected RotinaManager() {
        super();
        this.context = null;
    }

    protected RotinaManager(TokenExtractor context) {
        super(context);
        this.context = context;
    }
}
