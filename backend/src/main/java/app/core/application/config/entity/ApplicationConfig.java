package app.core.application.config.entity;

import app.core.application.config.listener.ApplicationConfigListener;
import app.core.application.entity.EntityBase;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.TokenExtractor;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.inject.Inject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Table(name = "applicationconfig", schema = "config")
@Entity
@EntityListeners(ApplicationConfigListener.class)
public class ApplicationConfig extends EntityBase {


    @Column()
    @SequenceGenerator(name = "applicationIdSequence", sequenceName = "application_id_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @Column()
    private String agendaFacilUrl;

    @Column()
    private Boolean scheduleEnabled;

    @Column()
    private Integer quarkusPort;

    @Column()
    private String quarkusUrl;

    @Column()
    private String quarkusBaseUrl;

    @Column()
    private String whatsappBaseUrl;

    @Column()
    private String telegramBaseUrl;

    @Column()
    private String redisBaseUrl;

    @Column()
    private String emailUser;

    @Column()
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String emailPassword;

    @Column()
    private String profile;

    @Column()
    private Boolean traceMethods;

    public ApplicationConfig() {
        super();
    }

    @Inject
    protected ApplicationConfig(TokenExtractor tokenExtractor) {
        super(tokenExtractor);
    }

    protected ApplicationConfig(Boolean scheduleEnabled, Integer quarkusPort, String quarkusUrl, String quarkusBaseUrl, String whatsappBaseUrl, String telegramBaseUrl, String redisBaseUrl, String emailUser, String emailPassword, String agendaFacilUrl, String profile) {
        super();
        this.scheduleEnabled = scheduleEnabled;
        this.quarkusPort = quarkusPort;
        this.quarkusUrl = quarkusUrl;
        this.quarkusBaseUrl = quarkusBaseUrl;
        this.whatsappBaseUrl = whatsappBaseUrl;
        this.telegramBaseUrl = telegramBaseUrl;
        this.redisBaseUrl = redisBaseUrl;
        this.emailUser = emailUser;
        this.emailPassword = emailPassword;
        this.agendaFacilUrl = agendaFacilUrl;
        this.profile = profile;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getScheduleEnabled() {
        return scheduleEnabled;
    }

    public void setScheduleEnabled(Boolean scheduleEnabled) {
        this.scheduleEnabled = scheduleEnabled;
    }

    public Integer getQuarkusPort() {
        return quarkusPort;
    }

    public void setQuarkusPort(Integer quarkusPort) {
        this.quarkusPort = quarkusPort;
    }

    public String getQuarkusUrl() {
        return quarkusUrl;
    }

    public void setQuarkusUrl(String quarkusUrl) {
        this.quarkusUrl = quarkusUrl;
    }

    public String getQuarkusBaseUrl() {
        return quarkusBaseUrl;
    }

    public void setQuarkusBaseUrl(String quarkusBaseUrl) {
        this.quarkusBaseUrl = quarkusBaseUrl;
    }

    public String getWhatsappBaseUrl() {
        return whatsappBaseUrl;
    }

    public void setWhatsappBaseUrl(String whatsappBaseUrl) {
        this.whatsappBaseUrl = whatsappBaseUrl;
    }

    public String getTelegramBaseUrl() {
        return telegramBaseUrl;
    }

    public void setTelegramBaseUrl(String telegramBaseUrl) {
        this.telegramBaseUrl = telegramBaseUrl;
    }

    public String getRedisBaseUrl() {
        return redisBaseUrl;
    }

    public void setRedisBaseUrl(String redisBaseUrl) {
        this.redisBaseUrl = redisBaseUrl;
    }

    public String getEmailUser() {
        return emailUser;
    }

    public void setEmailUser(String emailUser) {
        this.emailUser = emailUser;
    }

    public String getEmailPassword() {
        return emailPassword;
    }

    public void setEmailPassword(String emailPassword) {
        this.emailPassword = emailPassword;
    }

    public String getAgendaFacilUrl() {
        return agendaFacilUrl;
    }

    public void setAgendaFacilUrl(String agendaFacilUrl) {
        this.agendaFacilUrl = agendaFacilUrl;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public Boolean getTraceMethods() {
        return traceMethods;
    }

    public void setTraceMethods(Boolean traceMethods) {
        this.traceMethods = traceMethods;
    }

    public ApplicationConfig update(ApplicationConfig old) {

        if (BasicFunctions.isNotEmpty(old)) {
            if (BasicFunctions.isNotEmpty(old.getAgendaFacilUrl())) {
                this.setAgendaFacilUrl(old.getAgendaFacilUrl());
            }

            if (BasicFunctions.isNotEmpty(old.getEmailUser())) {
                this.setEmailUser(old.getEmailUser());
            }

            if (BasicFunctions.isNotEmpty(old.getEmailPassword())) {
                this.setEmailPassword(old.getEmailPassword());
            }

            if (BasicFunctions.isNotEmpty(old.getProfile())) {
                this.setProfile(old.getProfile());
            }

            if (BasicFunctions.isNotEmpty(old.getQuarkusPort())) {
                this.setQuarkusPort(old.getQuarkusPort());
            }

            if (BasicFunctions.isNotEmpty(old.getRedisBaseUrl())) {
                this.setRedisBaseUrl(old.getRedisBaseUrl());
            }

            if (BasicFunctions.isNotEmpty(old.getQuarkusBaseUrl())) {
                this.setQuarkusBaseUrl(old.getQuarkusBaseUrl());
            }

            if (BasicFunctions.isNotEmpty(old.getTelegramBaseUrl())) {
                this.setTelegramBaseUrl(old.getTelegramBaseUrl());
            }

            if (BasicFunctions.isNotEmpty(old.getWhatsappBaseUrl())) {
                this.setWhatsappBaseUrl(old.getWhatsappBaseUrl());
            }

            if (BasicFunctions.isValid(old.getScheduleEnabled())) {
                this.setScheduleEnabled(old.getScheduleEnabled());
            }

            if (BasicFunctions.isValid(old.getTraceMethods())) {
                this.setTraceMethods(old.getTraceMethods());
            }
        }
        return this;
    }
}
