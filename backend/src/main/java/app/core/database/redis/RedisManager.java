package app.core.database.redis;

import app.core.application.ContextManager;
import app.core.helpers.utils.TokenExtractor;
import io.vertx.mutiny.redis.client.RedisAPI;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public abstract class RedisManager extends ContextManager {

    protected final RedisAPI redisAPI;
    protected final TokenExtractor context;

    protected RedisManager() {
        this.redisAPI = null;
        this.context = null;
    }

    protected RedisManager(TokenExtractor context, RedisAPI redisAPI) {
        super(context);
        this.redisAPI = redisAPI;
        this.context = context;
    }
}
