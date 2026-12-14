package eu.powercoffy.progettows.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/*Entity per rappresentare un Cliente*/
@Entity
@Table(name = "clienti")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String cognome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private Double credito = 0.0;

    @Column(name = "connesso", nullable = false)
    private Boolean connesso = false;

    @Column(name = "distributore_connesso")
    private String distributoreConnesso; // Codice distributore a cui è connesso

    @Column(name = "data_registrazione")
    private LocalDateTime dataRegistrazione;

    @Column(name = "ultima_ricarica")
    private LocalDateTime ultimaRicarica;

    // Costruttori
    public Cliente() {
        this.dataRegistrazione = LocalDateTime.now();
    }

    public Cliente(String nome, String cognome, String email, String password) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
        this.credito = 0.0;
        this.dataRegistrazione = LocalDateTime.now();
    }

    // Getter e Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Double getCredito() {
        return credito;
    }

    public void setCredito(Double credito) {
        this.credito = credito;
    }

    public Boolean getConnesso() {
        return connesso;
    }

    public void setConnesso(Boolean connesso) {
        this.connesso = connesso;
    }

    public String getDistributoreConnesso() {
        return distributoreConnesso;
    }

    public void setDistributoreConnesso(String distributoreConnesso) {
        this.distributoreConnesso = distributoreConnesso;
    }

    public void setUltimaRicarica(LocalDateTime ultimaRicarica) {
        this.ultimaRicarica = ultimaRicarica;
    }

    // Helper methods
    public boolean isConnesso() {
        return connesso != null && connesso && distributoreConnesso != null && !distributoreConnesso.isEmpty();
    }

    public String getNomeCompleto() {
        return nome + " " + cognome;
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", cognome='" + cognome + '\'' +
                ", email='" + email + '\'' +
                ", credito=" + credito +
                ", distributoreConnesso='" + distributoreConnesso + '\'' +
                '}';
    }
}