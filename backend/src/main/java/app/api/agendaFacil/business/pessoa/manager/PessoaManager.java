package app.api.agendaFacil.business.pessoa.manager;

import app.api.agendaFacil.business.genero.loader.GeneroLoader;
import app.api.agendaFacil.business.pessoa.loader.PessoaLoader;
import app.api.agendaFacil.business.pessoa.repository.PessoaRepository;
import app.api.agendaFacil.business.pessoa.validator.PessoaValidator;
import app.core.application.ContextManager;
import app.core.helpers.utils.TokenExtractor;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public abstract class PessoaManager extends ContextManager {

    protected final TokenExtractor context;
    protected final PessoaValidator pessoaValidator;
    protected final PessoaLoader pessoaLoader;
    protected final GeneroLoader generoLoader;
    protected final PessoaRepository pessoaRepository;

    protected PessoaManager(TokenExtractor context, PessoaValidator pessoaValidator, PessoaLoader pessoaLoader, GeneroLoader generoLoader, PessoaRepository pessoaRepository) {
        super(context);
        this.context = context;
        this.pessoaValidator = pessoaValidator;
        this.pessoaLoader = pessoaLoader;
        this.generoLoader = generoLoader;
        this.pessoaRepository = pessoaRepository;
    }

    protected PessoaManager() {
        super();
        this.context = null;
        this.pessoaValidator = null;
        this.pessoaLoader = null;
        this.generoLoader = null;
        this.pessoaRepository = null;
    }
}
