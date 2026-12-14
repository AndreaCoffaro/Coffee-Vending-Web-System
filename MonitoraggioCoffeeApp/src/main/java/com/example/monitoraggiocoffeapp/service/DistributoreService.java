package com.example.monitoraggiocoffeapp.service;

import com.example.monitoraggiocoffeapp.Dao.DistributoreDao;
import com.example.monitoraggiocoffeapp.entity.Distributore;

import java.util.Date;
import java.util.List;

public class DistributoreService {

    private final DistributoreDao distributoreDao;

    // Costanti di business (se per 180 secondi non arriva heartbeat, il distributore è INATTIVO)
    private static final int TIMEOUT_INATTIVO_SECONDI = 180;

    public DistributoreService() {
        this.distributoreDao = new DistributoreDao();
    }


    public boolean registraHeartbeat(String codiceDistributore) {
        if (codiceDistributore == null || codiceDistributore.isBlank()) {
            System.err.println("[" + new Date() + "] [ERROR] Tentativo di registrare heartbeat con codice nullo");
            return false;
        }

        boolean successo = distributoreDao.aggiornaHeartbeat(codiceDistributore);

        if (successo) {
            System.out.println("[" + new Date() + "] [INFO] Heartbeat ricevuto da: " + codiceDistributore);
        } else {
            System.err.println("[" + new Date() + "] [WARNING] Heartbeat fallito per distributore non trovato: " + codiceDistributore);
        }

        return successo;
    }


    public List<Distributore> getTuttiIDistributori() {
        List<Distributore> distributori = distributoreDao.getAllDistributori();
        System.out.println("[" + new Date() + "] [INFO] Recuperati " + distributori.size() + " distributori");
        return distributori;
    }


    public boolean aggiungiDistributore(String codiceDistributore, double latitudine,
                                        double longitudine, String stato) {
        // Validazione business
        if (codiceDistributore == null || codiceDistributore.isBlank()) {
            System.err.println("[" + new Date() + "] [ERROR] Codice distributore non valido");
            return false;
        }

        if (latitudine < -90 || latitudine > 90 || longitudine < -180 || longitudine > 180) {
            System.err.println("[" + new Date() + "] [ERROR] Coordinate non valide: lat=" + latitudine + ", lon=" + longitudine);
            return false;
        }

        boolean successo = distributoreDao.aggiungiDistributore(codiceDistributore, latitudine, longitudine, stato);

        if (successo) {
            System.out.println("[" + new Date() + "] [SUCCESS] Distributore aggiunto: " + codiceDistributore +
                             " (Lat: " + latitudine + ", Lon: " + longitudine + ", Stato: " + stato + ")");
        } else {
            System.err.println("[" + new Date() + "] [ERROR] Errore aggiunta distributore: " + codiceDistributore +
                             " (potrebbe già esistere)");
        }

        return successo;
    }


    public boolean rimuoviDistributore(String codiceDistributore) {
        if (codiceDistributore == null || codiceDistributore.isBlank()) {
            System.err.println("[" + new Date() + "] [ERROR] Codice distributore nullo per rimozione");
            return false;
        }

        boolean successo = distributoreDao.rimuoviDistributore(codiceDistributore);

        if (successo) {
            System.out.println("[" + new Date() + "] [SUCCESS] Distributore eliminato: " + codiceDistributore);
        } else {
            System.out.println("[" + new Date() + "] [WARNING] Distributore non trovato per eliminazione: " + codiceDistributore);
        }

        return successo;
    }


    public boolean cambiaStato(String codiceDistributore, Distributore.StatoDistributore nuovoStato) {
        if (codiceDistributore == null || codiceDistributore.isBlank()) {
            System.err.println("[" + new Date() + "] [ERROR] Codice distributore nullo per cambio stato");
            return false;
        }

        if (nuovoStato == null) {
            System.err.println("[" + new Date() + "] [ERROR] Nuovo stato nullo");
            return false;
        }

        boolean successo = distributoreDao.cambiaStato(codiceDistributore, nuovoStato);

        if (successo) {
            System.out.println("[" + new Date() + "] [SUCCESS] Stato distributore " + codiceDistributore +
                             " cambiato a " + nuovoStato.name());
        } else {
            System.out.println("[" + new Date() + "] [WARNING] Nessun distributore trovato con codice: " + codiceDistributore);
        }

        return successo;
    }


    public int verificaEMarcaGuasti() {
        System.out.println("[" + new Date() + "] [INFO] Verifico stato distributori...");

        // Identifica distributori da marcare INATTIVI
        List<Distributore> distributoriDaMarcareInattivi =
            distributoreDao.findDistributoriDaMarcareInattivi(TIMEOUT_INATTIVO_SECONDI);

        int numMarcatiInattivi = 0;
        for (Distributore d : distributoriDaMarcareInattivi) {
            boolean successo = distributoreDao.cambiaStato(d.getCodiceDistributore(), Distributore.StatoDistributore.INATTIVO);
            if (successo) {
                numMarcatiInattivi++;
                System.out.println("[" + new Date() + "] [WARNING] Stato distributore cambiato: " +
                                 d.getCodiceDistributore() + " → INATTIVO (timeout heartbeat)");
            }
        }

        // Identifica distributori INATTIVI da riattivare
        List<Distributore> distributoriDaRiattivare =
            distributoreDao.findDistributoriDaRiattivare(TIMEOUT_INATTIVO_SECONDI);

        int numRiattivati = 0;
        for (Distributore d : distributoriDaRiattivare) {
            boolean successo = distributoreDao.cambiaStato(d.getCodiceDistributore(), Distributore.StatoDistributore.ATTIVO);
            if (successo) {
                numRiattivati++;
                System.out.println("[" + new Date() + "] [SUCCESS] Stato distributore cambiato: " +
                                 d.getCodiceDistributore() + " → ATTIVO (heartbeat ripristinato)");
            }
        }

        if (numMarcatiInattivi > 0 || numRiattivati > 0) {
            System.out.println("[" + new Date() + "] [INFO] Verifica completata: " +
                             numMarcatiInattivi + " marcati INATTIVI, " +
                             numRiattivati + " riattivati");
        }

        return numMarcatiInattivi;
    }

}

