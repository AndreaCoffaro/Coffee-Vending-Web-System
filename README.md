# Sistema Web per distributori automatici di caffè

Progetto universitario sviluppato nell'ambito
dell'insegnamento di Sistemi Web presso
l'Università degli Studi di Palermo.

## Descrizione

Sistema web per la gestione e il monitoraggio
di distributori automatici di caffè.

L'architettura separa il servizio principale
dal servizio dedicato al monitoraggio dei distributori.

## Funzionalità

- Autenticazione degli utenti
- Gestione dei clienti
- Gestione dei distributori automatici
- Gestione dei manutentori e dei gestori
- Monitoraggio dello stato dei distributori
- Monitoraggio della posizione
- Rilevamento e gestione dei guasti
- Comunicazione tra i servizi applicativi

## Architettura

### PrincipaleCoffeeApp

Applicazione principale sviluppata mediante Spring Boot,
Spring Security, JPA e MySQL.

Gestisce l'autenticazione e le funzionalità
associate ai diversi ruoli degli utenti.

### MonitoraggioCoffeeApp

Applicazione Jakarta Servlet dedicata al monitoraggio
dei distributori, dei segnali periodici di attività,
della posizione e dei guasti.

## Tecnologie

- Java 17
- Spring Boot
- Spring Security
- JPA
- Jakarta Servlet
- MySQL
- Maven
- Apache Tomcat

## Database

Il file database/DatabaseProgettoWS.sql contiene
la struttura originale dei database del progetto.

## Installazione

Installare Java 17, Maven, MySQL e un server
compatibile con Jakarta Servlet 6.1.

Configurare i database e i parametri di connessione
prima di avviare le applicazioni.

### Applicazione principale

    cd PrincipaleCoffeeApp
    mvn clean package
    mvn spring-boot:run

### Applicazione di monitoraggio

    cd MonitoraggioCoffeeApp
    mvn clean package

Distribuire il file WAR generato sul server applicativo.

