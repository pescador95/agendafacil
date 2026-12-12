package app.core.application.entity;

import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.TokenExtractor;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import java.time.LocalDateTime;

@RequestScoped
@MappedSuperclass
public abstract class Audit extends EntityBase {

    @Column(nullable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    LocalDateTime createdAt;

    @Column()
    Long createdBy;

    @Column()
    LocalDateTime updatedAt;

    @Column()
    Long updatedBy;

    @Column()
    LocalDateTime deletedAt;

    @Column()
    Long deletedBy;

    protected Audit() {
        super();
    }

    @Inject
    protected Audit(TokenExtractor tokenExtractor) {
        super(tokenExtractor);
    }

    public Audit createAudit() {
        if (BasicFunctions.isNotNull(tokenExtractor)) {
            this.createdBy = tokenExtractor.getUserId();
        }
        this.createdAt = currentDateTime;
        return this;
    }

    public Audit updateAudit(TokenExtractor tokenExtractor) {
        if (BasicFunctions.isNotNull(tokenExtractor)) {
            this.updatedBy = tokenExtractor.getUserId();
        }
        this.updatedAt = currentDateTime;
        return this;
    }

    public Audit deleteAudit(TokenExtractor tokenExtractor) {
        if (BasicFunctions.isNotNull(tokenExtractor)) {
            this.deletedBy = tokenExtractor.getUserId();
        }
        this.deletedAt = currentDateTime;
        return this;
    }

    public Audit restoreAudit(TokenExtractor tokenExtractor) {
        if (BasicFunctions.isNotNull(tokenExtractor)) {
            this.updatedBy = tokenExtractor.getUserId();
        }
        this.updatedAt = currentDateTime;
        this.deletedBy = null;
        this.deletedAt = null;
        return this;
    }

    public abstract Long getId();

    public abstract void setId(Long id);
}
