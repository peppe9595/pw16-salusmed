
backend/   API REST Spring Boot (controller, service, model, repository, dto, security)
frontend/  SPA Angular (core, shared, pages: ogni componente in una cartella con .ts/.html/.css)
docs/      diagrammi UML/ER, openapi.json, schema-mysql.sql, screenshots
scripts/   popola_database.py: dati dimostrativi per un database vuoto

## Avvio rapido

Prerequisiti: JDK 21, Maven 3.9, Node.js 20+, MySQL 8 in esecuzione.

1. Apri MySQL:

net start MySQL80 (shell da amministratore)

2. Avvia il backend:

Imposta la password del db locale con $env:DB_PASSWORD = "[password dell'account MySQL]"
cd backend
mvn spring-boot:run

3. Popola il DB 

pip install pymysql bcrypt
python scripts/popola_database.py --password-db [password dell'account MySQL]
Per cancellare i dati esistenti e reinserirli si aggiunge --svuota.

4. Avvia il frontend:

cd frontend
npm install
npm start
L'applicazione si avvia su http://localhost:4200.

### Dati dimostrativi

Credenziali create (password per tutti: `Salusmed2026!`):

Ruolo  Username  Nome 

Amministratore  `admin` 
Medico  `dr.giulia.conti`  Giulia Conti
Medico  `dr.anna.ferri`  Anna Ferri
Medico  `dr.paolo.marino`  Paolo Marino
Medico  `dr.marco.gallo`  Marco Gallo
Paziente  `mario.esposito`  Mario Esposito
Paziente  `francesca.russo`  Francesca Russo
Paziente  `giuseppe.romano`  Giuseppe Romano
Paziente  `chiara.colombo`  Chiara Colombo
Paziente  `antonio.ricci`  Antonio Ricci
Paziente  `martina.bruno`  Martina Bruno
Paziente  `alessandro.deluca`  Alessandro De Luca
Paziente  `valentina.costa`  Valentina Costa
Paziente  `francesco.fontana`  Francesco Fontana
Paziente  `elena.caruso`  Elena Caruso
Paziente  `davide.moretti`  Davide Moretti
Paziente  `sofia.barbieri`  Sofia Barbieri
Paziente  `lorenzo.lombardi`  Lorenzo Lombardi
Paziente  `giorgia.mancini`  Giorgia Mancini
Paziente  `matteo.rizzo`  Matteo Rizzo
Paziente  `federica.gentile`  Federica Gentile
Paziente  `riccardo.martinelli`  Riccardo Martinelli
Paziente  `ilaria.vitale`  Ilaria Vitale
Paziente  `alessia.leone`  Alessia Leone
Paziente  `stefano.longo`  Stefano Longo

