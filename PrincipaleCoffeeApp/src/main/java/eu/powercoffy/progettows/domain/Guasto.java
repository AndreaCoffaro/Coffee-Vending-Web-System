package eu.powercoffy.progettows.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/*Entity JPA per la tabella guasti nel database_principale*/
@Entity
@Table(name = "guasti")
public class Guasto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codice_distributore", nullable = false, length = 50)
    private String codiceDistributore;

    @Column(name = "fault_code", nullable = false, length = 50)
    private String faultCode;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", length = 20)
    private Severity severity;

    @Column(name = "timestamp_rilevamento")
    private LocalDateTime timestampRilevamento;

    @Column(name = "risolto")
    private Boolean risolto;

    @Column(name = "data_risoluzione")
    private LocalDateTime dataRisoluzione;

    // Enum per la severità
    public enum Severity {
        low, medium, high, critical
    }

    // Costruttori
    public Guasto() {
        this.timestampRilevamento = LocalDateTime.now();
        this.risolto = false;
    }

    public Guasto(String codiceDistributore, String faultCode, String description, Severity severity) {
        this();
        this.codiceDistributore = codiceDistributore;
        this.faultCode = faultCode;
        this.description = description;
        this.severity = severity;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodiceDistributore() {
        return codiceDistributore;
    }

    public void setCodiceDistributore(String codiceDistributore) {
        this.codiceDistributore = codiceDistributore;
    }

    public String getFaultCode() {
        return faultCode;
    }

    public String getDescription() {
        return description;
    }


    public Severity getSeverity() {
        return severity;
    }


    public LocalDateTime getTimestampRilevamento() {
        return timestampRilevamento;
    }


    public Boolean getRisolto() {
        return risolto;
    }

    public void setRisolto(Boolean risolto) {
        this.risolto = risolto;
    }

    public LocalDateTime getDataRisoluzione() {
        return dataRisoluzione;
    }

    public void setDataRisoluzione(LocalDateTime dataRisoluzione) {
        this.dataRisoluzione = dataRisoluzione;
    }

    @Override
    public String toString() {
        return "Guasto{" +
                "id=" + id +
                ", codiceDistributore='" + codiceDistributore + '\'' +
                ", faultCode='" + faultCode + '\'' +
                ", severity=" + severity +
                ", risolto=" + risolto +
                '}';
    }
}

