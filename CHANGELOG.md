# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.10.1] - 2026-12-11
### Changed
 - Passaggio a Java 25: compilazione, build di CI e immagine Docker (eclipse-temurin:25-jre)

### Fixed
 - StackOverflowError nella generazione della documentazione OpenAPI (/v3/api-docs):
   stack dei thread portato a 2 MB nell'immagine Docker e nei test

## [0.10.0] - 2026-12-11
### Changed
 - Migrazione a Spring Boot 4.2 (Spring Framework 7.1, Spring Security 7.2, Hibernate 7.4,
   Jackson 3.1, JUnit 6) e springdoc-openapi 3.2
 - Jackson 3 configurato con le impostazioni predefinite di Jackson 2: il JSON delle API REST
   non cambia
 - EntityManager iniettato con @PersistenceContext invece che tramite ObjectProvider

### Fixed
 - Avvio con Tomcat: con Spring 7 i DAO creati durante l'inizializzazione del web server non
   trovavano l'EntityManager

## [0.9.0] - 2026-12-10
### Changed
 - Preparazione alla migrazione a Spring Boot 4: sostituito javax.inject con jakarta.inject,
   aggiornamento a Spring Boot 3.5.16 e Lombok 1.18.48, rimosse dipendenze non più usate
   (jadira usertype, springdoc-openapi-security, junit 4, guice)
 - Migrazione a QueryDSL OpenFeign 7.8.2, compatibile con Hibernate 6 e 7
 - Uguaglianza delle entity basata solo sull'id anche per quelle che usano Lombok
 - La versione esposta nella documentazione OpenAPI è presa dalla build (pom.xml),
   rimosso il file VERSION

### Fixed
 - Corrette le query con transform/groupBy che fallivano con NoSuchMethodError
   (es. tipi di assenza nel mese, conteggio buoni pasto maturati)

## [0.8.1] - 2025-12-01
### Changed
 - Rimossa la dipendenza da flyway non utilizzata

## [0.8.0] - 2025-11-19
## Added
  - Aggiunto EpasParam.HANDLE_OVERTIME per ripristinare deserializzazione parametri

### Changed
 - Aggiornamento a Spring boot 3.5.7

## [0.7.1] - 2025-09-08
## Changed
  - Corretta creazione contratti via REST in caso di altri contratti già presenti

## [0.7.0] - 2025-08-13
## Added
  - Aggiunto campo contractType necessario per compatiblità con evoluzioni di ePAS.
    Possibili valori: structured_public_administration, interim, unstructured.

## Changed
  - Corretta la creazione dei PersonReperibilityDao via REST

## [0.6.1] - 2025-06-20
## Changed
  - Corretta la creazione e la modifica dei contratti che non gestica correttamente
    gli oggetti correlati (come il tipo Orario differenziato per periodo)
  - Aggiornate le dipendenze per far funzionare la swagger ui

## [0.6.0] - 2025-06-06
### Changed
 - Migrazione a Spring boot 3.5.0

## [0.5.1] - 2025-05-06
### Added
 - Aggiunti i nuovi parametri di configurazione in EpasParam per compabilità con nuove
   versioni di ePAS

### Changed
 - Correzioni varie di stile

## [0.5.0] - 2024-11-28
### Added
 - Aggiunti historyDao mancanti
 - API Rest per inserimento, modifica e cancellazione timbrature via interfaccia web
 - API Rest per inserimento, modifica e cancellazione  timbrature Fuori Sede via interfaccia web
 - Creazione dei DTO e mapper per la gestione delle request/response per le timbrature
 - Sistemato problema su recupero Owner in StampingHistoryDao
 - Aggiunto from userRolesOffices in alcune drools con target Stamping
 - API Rest per la gestione dei PersonMonths hourRecap (Riepilogo Ore)
 - API Rest per la gestione dei PersonMonths trainingHours (Ore Formazione)
 - Aggiunte drools per il funzionamento delle API Rest delle timbrature e delle ore di formazione
 - Aggiunta gestione e configurabilità CORS

### Changed
  - Corretto controllo canEditStamping nella restituzione del PersonMonthRecap
  - Corretta drools per /rest/v4/absencesGroups/simulateInsert

## [0.4.2] - 2024-09-11
###Changed
  - Corretta gestione merge e persist nell'aggiornamento contratti.

## [0.4.1] - 2024-07-05
### Added
- API Rest per il controllo della secure.check

## [0.4.0] - 2024-06-04
### Added
 - API Rest per inserimento delle assenze

## [0.3.0] - 2024-04-09
### Added
 - Aggiunta gestione e visualizzazione data di nascita e residenza delle persone
 - Inserita la possibilità di disattivare il calcolo automatica del permesso breve in un giorno
 - Introdotta gestione missioni nel comune di residenza già presente su ePAS
 - Aggiunti parametri di configurazione per flussi straordinari
 - Implementate api per gestione calendario reperibilità
 
### Changed
 - Corretta gestione missioni ricevute via REST con date sovrapposte
 - Evitati di caricare tutti i contratti presenti nel sistema nel dao che fa la fetch
   dei contratti
 - Corretto HistoricalDao e sistemato dto per aggiungre eventi di reperibilità e modificarli
 - Aggiunti campi subDayPostPartumProgression e accruedDay ai dto delle api di vacationsummary
 - Corretta svista in API doc dei contratti

## [0.2.0] - 2023-09-04
### Added
 - Completata la configurabilità tramite docker-compose e la relativa documentazione

### Changed
 - passaggio allo spring 2.7.15
 - REST per assenze valorizzato justifiedTime anche per giornaliere.


## [0.1] - 2023-07-06
### Added
 - Aggiunti i principali metodi REST utilizzabili in produzione per:
    - la ricezione delle timbrature
    - la gestione degli uffici
    - la gestione dei dipendenti
    - la gestione dei contratti
    - l'esportazione della situazione mensile di un dipendente
