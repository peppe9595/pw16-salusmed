CREATE DATABASE IF NOT EXISTS salusmed;

CREATE TABLE `medico` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cognome` varchar(60) NOT NULL,
  `email` varchar(120) NOT NULL,
  `nome` varchar(60) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `biografia` varchar(500) DEFAULT NULL,
  `numero_albo` varchar(20) NOT NULL,
  `specialita_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email_unique_medico` (`email`),
  UNIQUE KEY `n_albo_unique` (`numero_albo`),
  KEY `specialita_id_key_medico` (`specialita_id`),
  CONSTRAINT `fk_specialita_id` FOREIGN KEY (`specialita_id`) REFERENCES `specialita` (`id`)
)

CREATE TABLE `paziente` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cognome` varchar(60) NOT NULL,
  `email` varchar(120) NOT NULL,
  `nome` varchar(60) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `codice_fiscale` varchar(16) NOT NULL,
  `data_nascita` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email_unique_paziente` (`email`),
  UNIQUE KEY `_cod_fiscale_unique` (`codice_fiscale`)
)

CREATE TABLE `prestazione` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attiva` bit(1) NOT NULL,
  `descrizione` varchar(500) DEFAULT NULL,
  `durata_minuti` int NOT NULL,
  `nome` varchar(120) NOT NULL,
  `prezzo` decimal(8,2) NOT NULL,
  `specialita_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `specialita_id_key_prestazione` (`specialita_id`),
  CONSTRAINT `fk_specialita_id` FOREIGN KEY (`specialita_id`) REFERENCES `specialita` (`id`)
)

CREATE TABLE `referto` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `codice` varchar(20) NOT NULL,
  `data_emissione` datetime(6) NOT NULL,
  `diagnosi` varchar(4000) NOT NULL,
  `note` varchar(1000) DEFAULT NULL,
  `terapia` varchar(4000) DEFAULT NULL,
  `appuntamento_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `codice_referto_unique` (`codice`),
  UNIQUE KEY `appuntamento_key_referto` (`appuntamento_id`),
  CONSTRAINT `fk_appuntamento_id` FOREIGN KEY (`appuntamento_id`) REFERENCES `appuntamento` (`id`)
)

CREATE TABLE `specialita` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `descrizione` varchar(300) DEFAULT NULL,
  `nome` varchar(80) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `nome_unique_specialita` (`nome`)
)

CREATE TABLE `utente` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attivo` bit(1) NOT NULL,
  `password_hash` varchar(100) NOT NULL,
  `ruolo` enum('ADMIN','MEDICO','PAZIENTE') NOT NULL,
  `username` varchar(50) NOT NULL,
  `medico_id` bigint DEFAULT NULL,
  `paziente_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username_utente_unique` (`username`),
  UNIQUE KEY `medico_id_unique` (`medico_id`),
  UNIQUE KEY `paziente_id_unique` (`paziente_id`),
  CONSTRAINT `fk_paziente_id` FOREIGN KEY (`paziente_id`) REFERENCES `paziente` (`id`),
  CONSTRAINT `fk_medico_id` FOREIGN KEY (`medico_id`) REFERENCES `medico` (`id`)
)


CREATE TABLE `appuntamento` (
                                `id` bigint NOT NULL AUTO_INCREMENT,
                                `creato_il` datetime(6) NOT NULL,
                                `data_ora_fine` datetime(6) NOT NULL,
                                `data_ora_inizio` datetime(6) NOT NULL,
                                `importo` decimal(8,2) NOT NULL,
                                `motivo_annullamento` varchar(300) DEFAULT NULL,
                                `note` varchar(500) DEFAULT NULL,
                                `stato` enum('ANNULLATO','COMPLETATO','CONFERMATO','PRENOTATO') NOT NULL,
                                `medico_id` bigint NOT NULL,
                                `paziente_id` bigint NOT NULL,
                                `prestazione_id` bigint NOT NULL,
                                PRIMARY KEY (`id`),
                                KEY `id_app_medico_inizio` (`medico_id`,`data_ora_inizio`),
                                KEY `id_app_paziente` (`paziente_id`),
                                KEY `prestazione_id` (`prestazione_id`),
                                CONSTRAINT `fk_paziente_id` FOREIGN KEY (`paziente_id`) REFERENCES `paziente` (`id`),
                                CONSTRAINT `fk_id_medico` FOREIGN KEY (`medico_id`) REFERENCES `medico` (`id`),
                                CONSTRAINT `fk_id_prestazione` FOREIGN KEY (`prestazione_id`) REFERENCES `prestazione` (`id`)
)
