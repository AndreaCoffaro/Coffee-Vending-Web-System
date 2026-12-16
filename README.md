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

## Avvio locale

Servono Java 17, Maven 3.9, MySQL 8 e Tomcat 11. Eseguire i comandi dalla radice del progetto. Usare un server MySQL locale dedicato, con i nomi dei database ancora liberi.

1. Preparare MySQL con `mysql -u root -p < database/DatabaseProgettoWS.sql`. Lo script crea due database e un distributore dimostrativo. Non elimina database né importa account personali.
2. Configurare `DB_USER` e `DB_PASSWORD` per entrambi i processi, con accesso ai due database su localhost, porta 3306. In Bash si può usare `read -rs -p "Password MySQL " DB_PASSWORD` e poi `export DB_PASSWORD`. Se si usa un utente diverso da root, esportare anche `DB_USER`.
3. Compilare il monitoraggio con `mvn -f MonitoraggioCoffeeApp/pom.xml clean verify`. Distribuire `MonitoraggioCoffeeApp/target/monitoraggioCoffeApp_war_exploded.war` in `webapps/` di Tomcat configurato sulla porta 8081. Mantenere il nome del WAR per rispettare il percorso usato dal frontend.
4. Avviare Tomcat con le variabili del punto 2. Verificare che il contesto `/monitoraggioCoffeApp_war_exploded` sia stato distribuito.
5. Eseguire `mvn -f PrincipaleCoffeeApp/pom.xml clean verify` e poi `mvn -f PrincipaleCoffeeApp/pom.xml spring-boot:run`. Aprire [l'applicazione principale](http://localhost:8080). Il test di avvio Spring richiede MySQL configurato.

## Verifica dei dati

Dopo l'importazione entrambe le query devono restituire DEMO001.

```sql
SELECT codice_distributore FROM database_principale.distributori;
SELECT codice_distributore FROM database_monitoraggio.distributori;
```
