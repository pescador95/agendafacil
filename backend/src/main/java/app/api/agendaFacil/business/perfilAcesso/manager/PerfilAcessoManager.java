package app.api.agendaFacil.business.perfilAcesso.manager;

import app.api.agendaFacil.business.perfilAcesso.repository.PerfilAcessoRepository;
import app.core.application.ContextManager;
import app.core.application.DTO.Responses;
import app.core.helpers.utils.TokenExtractor;

public abstract class PerfilAcessoManager extends ContextManager {

    protected final TokenExtractor context;
    protected final PerfilAcessoRepository perfilAcessoRepository;

    protected Responses responses;

    protected PerfilAcessoManager() {
        super();
        this.context = null;
        this.perfilAcessoRepository = null;
    }

    protected PerfilAcessoManager(TokenExtractor context, PerfilAcessoRepository perfilAcessoRepository) {
        super(context);
        this.context = context;
        this.perfilAcessoRepository = perfilAcessoRepository;
    }
}
