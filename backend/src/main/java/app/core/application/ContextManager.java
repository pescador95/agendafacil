package app.core.application;

import app.core.application.DTO.Responses;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.Contexto;
import app.core.helpers.utils.TokenExtractor;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@ApplicationScoped
public abstract class ContextManager {

    protected static Boolean traceMethods;
    protected static Boolean schedulerEnabled;

    static {

        traceMethods = Contexto.traceMethods();
        schedulerEnabled = Contexto.scheduleEnabled();
    }

    protected final TokenExtractor tokenExtractor;
    protected LocalDate dataContexto;
    protected LocalTime horarioContexto;
    protected LocalDateTime dataHoraContexto;
    protected Responses responses;
    protected Long count;
    protected String query;
    protected String tenant;

    protected ContextManager(TokenExtractor tokenExtractor) {
        this.tokenExtractor = tokenExtractor;
        this.dataContexto = Contexto.dataContexto();
        this.horarioContexto = Contexto.horarioContexto(Contexto.defaultZoneIdToString());
        this.dataHoraContexto = Contexto.dataHoraContexto();
        this.count = 0L;
        this.query = null;
    }

    protected ContextManager() {
        this.tokenExtractor = null;
        this.dataContexto = Contexto.dataContexto();
        this.horarioContexto = Contexto.horarioContexto(Contexto.defaultZoneIdToString());
        this.dataHoraContexto = Contexto.dataHoraContexto();
        this.count = 0L;
        this.query = null;
    }

    public static Boolean getTraceMethods() {
        return BasicFunctions.isNotEmpty(traceMethods) && traceMethods;
    }

    public static Boolean getSchedulerEnabled() {
        return BasicFunctions.isNotEmpty(schedulerEnabled) && schedulerEnabled;
    }

    public String getTenant() {
        if (BasicFunctions.isNotEmpty(this, this.tenant)) {
            return this.tenant.toLowerCase();
        }
        return "config".toLowerCase();
    }

    public void setTenant(String tenant) {
        if (BasicFunctions.isNotEmpty(tenant)) {
            this.tenant = tenant.toLowerCase();
        }
    }
}
