package com.example.monitoraggiocoffeapp.entity;

import java.io.Serializable;
import java.sql.Timestamp;

public class Distributore implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String codiceDistributore;
    private double latitudine;
    private double longitudine;
    private StatoDistributore stato;
    private Timestamp ultimoHeartbeat;
    private Timestamp dataCreazione;
    private Timestamp dataAggiornamento;

    // Campi aggiuntivi
    private String location;
    private String model;
    private int supplyCaffe;
    private int supplyLatte;
    private int supplyCioccolato;
    private int supplyZucchero;
    private int supplyBicchieri;
    private int supplyAcqua;

    // Enum per lo stato del distributore
    public enum StatoDistributore {
        ATTIVO,
        IN_MANUTENZIONE,
        INATTIVO
    }

    // Costruttori
    public Distributore() {
    }

    public Distributore(String codiceDistributore, double latitudine, double longitudine) {
        this.codiceDistributore = codiceDistributore;
        this.latitudine = latitudine;
        this.longitudine = longitudine;
        this.stato = StatoDistributore.ATTIVO;
    }

    public Distributore(int id, String codiceDistributore, double latitudine,
                        double longitudine, StatoDistributore stato, Timestamp ultimoHeartbeat) {
        this.id = id;
        this.codiceDistributore = codiceDistributore;
        this.latitudine = latitudine;
        this.longitudine = longitudine;
        this.stato = stato;
        this.ultimoHeartbeat = ultimoHeartbeat;
    }

    // Getter e Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodiceDistributore() {
        return codiceDistributore;
    }

    public void setCodiceDistributore(String codiceDistributore) {
        this.codiceDistributore = codiceDistributore;
    }

    public double getLatitudine() {
        return latitudine;
    }

    public void setLatitudine(double latitudine) {
        this.latitudine = latitudine;
    }

    public double getLongitudine() {
        return longitudine;
    }

    public void setLongitudine(double longitudine) {
        this.longitudine = longitudine;
    }

    public StatoDistributore getStato() {
        return stato;
    }

    public void setStato(StatoDistributore stato) {
        this.stato = stato;
    }

    public Timestamp getUltimoHeartbeat() {
        return ultimoHeartbeat;
    }

    public void setUltimoHeartbeat(Timestamp ultimoHeartbeat) {
        this.ultimoHeartbeat = ultimoHeartbeat;
    }

    public Timestamp getDataCreazione() {
        return dataCreazione;
    }

    public void setDataCreazione(Timestamp dataCreazione) {
        this.dataCreazione = dataCreazione;
    }

    public Timestamp getDataAggiornamento() {
        return dataAggiornamento;
    }

    public void setDataAggiornamento(Timestamp dataAggiornamento) {
        this.dataAggiornamento = dataAggiornamento;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getSupplyCaffe() {
        return supplyCaffe;
    }

    public void setSupplyCaffe(int supplyCaffe) {
        this.supplyCaffe = supplyCaffe;
    }

    public int getSupplyLatte() {
        return supplyLatte;
    }

    public void setSupplyLatte(int supplyLatte) {
        this.supplyLatte = supplyLatte;
    }

    public int getSupplyCioccolato() {
        return supplyCioccolato;
    }

    public void setSupplyCioccolato(int supplyCioccolato) {
        this.supplyCioccolato = supplyCioccolato;
    }

    public int getSupplyZucchero() {
        return supplyZucchero;
    }

    public void setSupplyZucchero(int supplyZucchero) {
        this.supplyZucchero = supplyZucchero;
    }

    public int getSupplyBicchieri() {
        return supplyBicchieri;
    }

    public void setSupplyBicchieri(int supplyBicchieri) {
        this.supplyBicchieri = supplyBicchieri;
    }

    public int getSupplyAcqua() {
        return supplyAcqua;
    }

    public void setSupplyAcqua(int supplyAcqua) {
        this.supplyAcqua = supplyAcqua;
    }


    @Override
    public String toString() {
        return "Distributore{" +
                "id=" + id +
                ", codiceDistributore='" + codiceDistributore + '\'' +
                ", latitudine=" + latitudine +
                ", longitudine=" + longitudine +
                ", stato=" + stato +
                ", ultimoHeartbeat=" + ultimoHeartbeat +
                '}';
    }
}