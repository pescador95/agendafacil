package app.core.timeZone.entity;

import app.core.application.entity.EntityBase;
import app.core.helpers.utils.TokenExtractor;
import app.core.timeZone.DTO.TimeZoneDTO;
import jakarta.inject.Inject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "timezone", schema = "config")
public class TimeZone extends EntityBase {

    @Column()
    @SequenceGenerator(name = "timezoneIdSequence", sequenceName = "timezone_id_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;
    @Column()
    private String timeZoneId;
    @Column()
    private String timeZoneOffset;

    public TimeZone() {
        super();
    }

    public TimeZone(String timeZoneId, String timeZoneOffset) {
        super();
        this.timeZoneId = timeZoneId;
        this.timeZoneOffset = timeZoneOffset;
    }

    public TimeZone(TimeZoneDTO timeZone) {
        super();
        this.id = timeZone.getId();
        this.timeZoneId = timeZone.getTimeZoneId();
        this.timeZoneOffset = timeZone.getTimeZoneOffset();
    }


    @Inject
    protected TimeZone(TokenExtractor tokenExtractor) {
        super(tokenExtractor);
    }

    public String getTimeZoneId() {
        return timeZoneId;
    }

    public String getTimeZoneOffset() {
        return timeZoneOffset;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
