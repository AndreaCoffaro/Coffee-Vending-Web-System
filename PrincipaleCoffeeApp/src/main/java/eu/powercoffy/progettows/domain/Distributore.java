package eu.powercoffy.progettows.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity JPA per la tabella distributori nel database_principale
 * Contiene SOLO i dati del database principale (modello, ubicazione, forniture)
 * NON contiene stato, GPS, heartbeat (quelli sono nel servizio di monitoraggio)*/
@Entity
@Table(name = "distributori")
public class Distributore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codice_distributore", unique = true, nullable = false, length = 50)
    private String codiceDistributore;

    @Column(name = "modello", nullable = false, length = 100)
    private String modello;

    @Column(name = "ubicazione", nullable = false, length = 255)
    private String ubicazione;

    @Column(name = "data_installazione")
    private LocalDateTime dataInstallazione;

    @Column(name = "livello_caffe")
    private Integer livelloCaffe;

    @Column(name = "livello_latte")
    private Integer livelloLatte;

    @Column(name = "livello_zucchero")
    private Integer livelloZucchero;

    @Column(name = "livello_acqua")
    private Integer livelloAcqua;

    @Column(name = "livello_cioccolato")
    private Integer livelloCioccolato;

    @Column(name = "livello_bicchieri")
    private Integer livelloBicchieri;

    @Transient
    private java.util.List<Guasto> guasti;


    // Costruttori
    public Distributore() {
        this.dataInstallazione = LocalDateTime.now();
        this.livelloCaffe = 100;
        this.livelloLatte = 100;
        this.livelloZucchero = 100;
        this.livelloAcqua = 100;
        this.livelloCioccolato = 100;
        this.livelloBicchieri = 100;
    }

    public Distributore(String codiceDistributore, String modello, String ubicazione) {
        this();
        this.codiceDistributore = codiceDistributore;
        this.modello = modello;
        this.ubicazione = ubicazione;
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

    public String getModello() {
        return modello;
    }

    public String getUbicazione() {
        return ubicazione;
    }

    public LocalDateTime getDataInstallazione() {
        return dataInstallazione;
    }

    public Integer getLivelloCaffe() {
        return livelloCaffe;
    }

    public void setLivelloCaffe(Integer livelloCaffe) {
        this.livelloCaffe = livelloCaffe;
    }

    public Integer getLivelloLatte() {
        return livelloLatte;
    }

    public void setLivelloLatte(Integer livelloLatte) {
        this.livelloLatte = livelloLatte;
    }

    public Integer getLivelloZucchero() {
        return livelloZucchero;
    }

    public void setLivelloZucchero(Integer livelloZucchero) {
        this.livelloZucchero = livelloZucchero;
    }

    public Integer getLivelloAcqua() {
        return livelloAcqua;
    }

    public void setLivelloAcqua(Integer livelloAcqua) {
        this.livelloAcqua = livelloAcqua;
    }

    public Integer getLivelloCioccolato() {
        return livelloCioccolato;
    }

    public void setLivelloCioccolato(Integer livelloCioccolato) {
        this.livelloCioccolato = livelloCioccolato;
    }

    public Integer getLivelloBicchieri() {
        return livelloBicchieri;
    }

    public void setLivelloBicchieri(Integer livelloBicchieri) {
        this.livelloBicchieri = livelloBicchieri;
    }

    public java.util.List<Guasto> getGuasti() {
        return guasti;
    }

    public void setGuasti(java.util.List<Guasto> guasti) {
        this.guasti = guasti;
    }


    @Override
    public String toString() {
        return "Distributore{" +
                "id=" + id +
                ", codiceDistributore='" + codiceDistributore + '\'' +
                ", modello='" + modello + '\'' +
                ", ubicazione='" + ubicazione + '\'' +
                '}';
    }
}

