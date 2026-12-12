package app.core.application.entity;

import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.Contexto;
import app.core.helpers.utils.TokenExtractor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.enterprise.context.RequestScoped;

import java.time.LocalDateTime;

@RequestScoped
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class EntityBase extends PanacheEntityBase {

    protected final TokenExtractor tokenExtractor;
    protected LocalDateTime currentDateTime;
    protected Long currentUserId;
    protected String currentTimeZone;


    protected EntityBase(TokenExtractor tokenExtractor) {
        this.tokenExtractor = tokenExtractor;
        this.currentDateTime = Contexto.dataHoraContexto();
        if (BasicFunctions.isNotNull(tokenExtractor)) {
            this.currentUserId = this.tokenExtractor.getUserId();
            this.currentTimeZone = this.tokenExtractor.getTimeZone();
        }
    }

    protected EntityBase() {
        this.tokenExtractor = null;
        this.currentUserId = null;
        this.currentDateTime = Contexto.dataHoraContexto();
        this.currentTimeZone = Contexto.defaultTimeZoneOffset();
    }

}