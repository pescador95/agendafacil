package app.core.role.manager;

import app.core.application.ContextManager;
import app.core.helpers.utils.TokenExtractor;
import app.core.role.loader.RoleLoader;
import app.core.role.validator.RoleValidator;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public abstract class RoleManager extends ContextManager {


    protected final TokenExtractor context;
    protected final RoleLoader roleLoader;
    protected final RoleValidator roleValidator;

    public RoleManager(TokenExtractor context, RoleLoader roleLoader, RoleValidator roleValidator) {
        super(context);
        this.context = context;
        this.roleLoader = roleLoader;
        this.roleValidator = roleValidator;
    }

    public RoleManager() {
        super();
        this.context = null;
        this.roleLoader = null;
        this.roleValidator = null;
    }

}