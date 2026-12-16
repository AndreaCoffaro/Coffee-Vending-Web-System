-- Schema per due database nuovi. Nessun dato personale.
CREATE DATABASE database_principale;

USE database_principale;

CREATE TABLE IF NOT EXISTS clienti (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    cognome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL COMMENT 'Password criptata con BCrypt',
    credito DOUBLE NOT NULL DEFAULT 0.0,
    connesso TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'Indica se il cliente è attualmente connesso',
    distributore_connesso VARCHAR(255) NULL COMMENT 'Codice del distributore a cui è connesso',
    data_registrazione DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ultima_ricarica DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS distributori (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codice_distributore VARCHAR(50) NOT NULL UNIQUE,
    modello VARCHAR(100) NOT NULL,
    ubicazione VARCHAR(255) NOT NULL,
    data_installazione DATETIME DEFAULT CURRENT_TIMESTAMP,
    livello_caffe INT DEFAULT 100,
    livello_latte INT DEFAULT 100,
    livello_zucchero INT DEFAULT 100,
    livello_acqua INT DEFAULT 100,
    livello_cioccolato INT DEFAULT 100,
    livello_bicchieri INT DEFAULT 100
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS guasti (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codice_distributore VARCHAR(50) NOT NULL,
    fault_code VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    severity ENUM('critical', 'high', 'medium', 'low') DEFAULT 'low',
    timestamp_rilevamento DATETIME DEFAULT CURRENT_TIMESTAMP,
    risolto TINYINT(1) DEFAULT 0,
    data_risoluzione DATETIME NULL,
    INDEX idx_codice_distributore (codice_distributore),
    INDEX idx_severity (severity),
    INDEX idx_timestamp (timestamp_rilevamento),
    INDEX idx_risolto (risolto),
    FOREIGN KEY (codice_distributore) REFERENCES distributori(codice_distributore) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS manutentori (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    nome VARCHAR(255) NOT NULL,
    cognome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL COMMENT 'Password criptata con BCrypt',
    data_registrazione TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultimo_accesso TIMESTAMP NULL,
    telefono VARCHAR(20) NULL,
    zona VARCHAR(100) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS gestori (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    nome VARCHAR(255) NOT NULL,
    cognome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL COMMENT 'Password criptata con BCrypt',
    data_registrazione TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultimo_accesso TIMESTAMP NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE DATABASE database_monitoraggio;

USE database_monitoraggio;

CREATE TABLE IF NOT EXISTS distributori (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codice_distributore VARCHAR(50) NOT NULL UNIQUE,
    latitudine DECIMAL(10,8) NOT NULL COMMENT 'Coordinata GPS',
    longitudine DECIMAL(11,8) NOT NULL COMMENT 'Coordinata GPS',
    stato ENUM('ATTIVO', 'IN_MANUTENZIONE', 'INATTIVO') DEFAULT 'ATTIVO',
    ultimo_heartbeat TIMESTAMP NULL COMMENT 'Ultimo segnale ricevuto dal distributore',
    data_creazione TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_aggiornamento TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_stato (stato),
    INDEX idx_heartbeat (ultimo_heartbeat)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- Un distributore di prova sincronizzato tra i due database.
INSERT INTO database_principale.distributori (codice_distributore, modello, ubicazione)
VALUES ('DEMO001', 'Demo', 'Aula 1');
INSERT INTO database_monitoraggio.distributori (codice_distributore, latitudine, longitudine, stato, ultimo_heartbeat)
VALUES ('DEMO001', 38.1157, 13.3615, 'ATTIVO', CURRENT_TIMESTAMP);
