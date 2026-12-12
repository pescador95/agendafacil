package app.core.contrato.manager;

import app.core.application.ContextManager;
import app.core.contrato.loader.ContratoLoader;
import app.core.contrato.repository.ContratoRepository;
import app.core.database.redis.RedisService;
import app.core.helpers.utils.TokenExtractor;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public abstract class ContratoManager extends ContextManager {

    protected final TokenExtractor context;
    protected final ContratoLoader contratoLoader;
    protected final ContratoRepository contratoRepository;
    protected final RedisService redisService;

    protected ContratoManager() {
        super();
        this.context = null;
        this.contratoLoader = null;
        this.contratoRepository = null;
        this.redisService = null;
    }

    protected ContratoManager(TokenExtractor context, ContratoLoader contratoLoader, ContratoRepository contratoRepository, RedisService redisService) {
        super(context);
        this.context = context;
        this.contratoLoader = contratoLoader;
        this.contratoRepository = contratoRepository;
        this.redisService = redisService;
    }
}
