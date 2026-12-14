package com.example.monitoraggiocoffeapp.listener;

import com.example.monitoraggiocoffeapp.service.DistributoreService;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.Timer;
import java.util.TimerTask;

/*avvia un timer per verificare periodicamente lo stato dei distributori.
* Ho deciso di metterlo ogni 10 secondi cosicchè quando avvio l'applizaione e apro
* una dashboard di un distributore esso, comincia a inviare heartbeat e diventa ATTIVO*/
/*Se successivamente chiudo la dashboard del distributore, esso non invierà più heartbeat
* e ci vorranno 3 minuti per marcarlo INATTIVO, perchè la funzione verificaEMarcaGuasti chiamata
* da questo Scheduler verifica i distributori con hearbeat più vecchio di 3 minuti*/

@WebListener
public class VerificaGuastiScheduler implements ServletContextListener {

    private Timer timer;
    private DistributoreService distributoreService;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("[" + new java.util.Date() + "] Scheduler verifica guasti avviato (intervallo: 3 minuti)");

        distributoreService = new DistributoreService();
        timer = new Timer("VerificaGuastiTimer", true);

        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    distributoreService.verificaEMarcaGuasti();
                } catch (Exception e) {
                    System.err.println("[" + new java.util.Date() + "] Errore durante verifica guasti: " + e.getMessage());
                }
            }
        }, 5000, 10000); // Ogni 10 secondi controlla lo stato dei distributori
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (timer != null) {
            timer.cancel();
            System.out.println("[" + new java.util.Date() + "] Scheduler verifica guasti fermato");
        }
    }
}

