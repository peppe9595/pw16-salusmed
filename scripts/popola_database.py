import argparse
import os
import random
import sys
from datetime import date, datetime, time, timedelta
from decimal import Decimal

try:
    import bcrypt
    import pymysql
except ImportError:
    print("Mancano le librerie necessarie. Installale con:")
    print("    pip install pymysql bcrypt")
    sys.exit(1)


TABELLE = [
    """
    CREATE TABLE IF NOT EXISTS specialita (
      id bigint NOT NULL AUTO_INCREMENT,
      descrizione varchar(300) DEFAULT NULL,
      nome varchar(80) NOT NULL,
      PRIMARY KEY (id),
      UNIQUE KEY nome_unique_specialita (nome)
    )
    """,
    """
    CREATE TABLE IF NOT EXISTS medico (
      id bigint NOT NULL AUTO_INCREMENT,
      cognome varchar(60) NOT NULL,
      email varchar(120) NOT NULL,
      nome varchar(60) NOT NULL,
      telefono varchar(20) DEFAULT NULL,
      biografia varchar(500) DEFAULT NULL,
      numero_albo varchar(20) NOT NULL,
      specialita_id bigint NOT NULL,
      PRIMARY KEY (id),
      UNIQUE KEY email_unique_medico (email),
      UNIQUE KEY n_albo_unique (numero_albo),
      KEY specialita_id_key_medico (specialita_id),
      CONSTRAINT fk_medico_specialita FOREIGN KEY (specialita_id) REFERENCES specialita (id)
    )
    """,
    """
    CREATE TABLE IF NOT EXISTS paziente (
      id bigint NOT NULL AUTO_INCREMENT,
      cognome varchar(60) NOT NULL,
      email varchar(120) NOT NULL,
      nome varchar(60) NOT NULL,
      telefono varchar(20) DEFAULT NULL,
      codice_fiscale varchar(16) NOT NULL,
      data_nascita date DEFAULT NULL,
      PRIMARY KEY (id),
      UNIQUE KEY email_unique_paziente (email),
      UNIQUE KEY _cod_fiscale_unique (codice_fiscale)
    )
    """,
    """
    CREATE TABLE IF NOT EXISTS prestazione (
      id bigint NOT NULL AUTO_INCREMENT,
      attiva bit(1) NOT NULL,
      descrizione varchar(500) DEFAULT NULL,
      durata_minuti int NOT NULL,
      nome varchar(120) NOT NULL,
      prezzo decimal(8,2) NOT NULL,
      specialita_id bigint NOT NULL,
      PRIMARY KEY (id),
      KEY specialita_id_key_prestazione (specialita_id),
      CONSTRAINT fk_prestazione_specialita FOREIGN KEY (specialita_id) REFERENCES specialita (id)
    )
    """,
    """
    CREATE TABLE IF NOT EXISTS utente (
      id bigint NOT NULL AUTO_INCREMENT,
      attivo bit(1) NOT NULL,
      password_hash varchar(100) NOT NULL,
      ruolo enum('ADMIN','MEDICO','PAZIENTE') NOT NULL,
      username varchar(50) NOT NULL,
      medico_id bigint DEFAULT NULL,
      paziente_id bigint DEFAULT NULL,
      PRIMARY KEY (id),
      UNIQUE KEY username_utente_unique (username),
      UNIQUE KEY medico_id_unique (medico_id),
      UNIQUE KEY paziente_id_unique (paziente_id),
      CONSTRAINT fk_utente_paziente FOREIGN KEY (paziente_id) REFERENCES paziente (id),
      CONSTRAINT fk_utente_medico FOREIGN KEY (medico_id) REFERENCES medico (id)
    )
    """,
    """
    CREATE TABLE IF NOT EXISTS appuntamento (
      id bigint NOT NULL AUTO_INCREMENT,
      creato_il datetime(6) NOT NULL,
      data_ora_fine datetime(6) NOT NULL,
      data_ora_inizio datetime(6) NOT NULL,
      importo decimal(8,2) NOT NULL,
      motivo_annullamento varchar(300) DEFAULT NULL,
      note varchar(500) DEFAULT NULL,
      stato enum('ANNULLATO','COMPLETATO','CONFERMATO','PRENOTATO') NOT NULL,
      medico_id bigint NOT NULL,
      paziente_id bigint NOT NULL,
      prestazione_id bigint NOT NULL,
      PRIMARY KEY (id),
      KEY id_app_medico_inizio (medico_id, data_ora_inizio),
      KEY id_app_paziente (paziente_id),
      KEY prestazione_id (prestazione_id),
      CONSTRAINT fk_appuntamento_paziente FOREIGN KEY (paziente_id) REFERENCES paziente (id),
      CONSTRAINT fk_appuntamento_medico FOREIGN KEY (medico_id) REFERENCES medico (id),
      CONSTRAINT fk_appuntamento_prestazione FOREIGN KEY (prestazione_id) REFERENCES prestazione (id)
    )
    """,
    """
    CREATE TABLE IF NOT EXISTS referto (
      id bigint NOT NULL AUTO_INCREMENT,
      codice varchar(20) NOT NULL,
      data_emissione datetime(6) NOT NULL,
      diagnosi varchar(4000) NOT NULL,
      note varchar(1000) DEFAULT NULL,
      terapia varchar(4000) DEFAULT NULL,
      appuntamento_id bigint NOT NULL,
      PRIMARY KEY (id),
      UNIQUE KEY codice_referto_unique (codice),
      UNIQUE KEY appuntamento_key_referto (appuntamento_id),
      CONSTRAINT fk_referto_appuntamento FOREIGN KEY (appuntamento_id) REFERENCES appuntamento (id)
    )
    """,
]

ORDINE_SVUOTAMENTO = ["referto", "appuntamento", "utente", "prestazione", "medico", "paziente", "specialita"]

SPECIALITA = [
    ("Cardiologia", "Diagnosi e cura delle malattie del cuore e dei vasi sanguigni."),
    ("Dermatologia", "Prevenzione e trattamento delle patologie della pelle, dei capelli e delle unghie."),
    ("Ortopedia", "Diagnosi e cura delle patologie dell'apparato muscolo-scheletrico."),
    ("Oculistica", "Controllo della vista e cura delle malattie dell'occhio."),
    ("Medicina dello Sport", "Valutazione dell'idoneita' all'attivita' sportiva e prevenzione degli infortuni."),
]

PRESTAZIONI = [
    ("Cardiologia", "Visita cardiologica", "Visita specialistica con valutazione dei fattori di rischio cardiovascolare.", 30, "120.00"),
    ("Cardiologia", "Elettrocardiogramma (ECG)", "Registrazione dell'attivita' elettrica del cuore a riposo.", 30, "60.00"),
    ("Cardiologia", "Ecocardiogramma color-doppler", "Ecografia del cuore per valutare struttura e funzione delle valvole.", 60, "150.00"),
    ("Dermatologia", "Visita dermatologica", "Visita specialistica della pelle con esame obiettivo completo.", 30, "100.00"),
    ("Dermatologia", "Mappatura nei (dermatoscopia)", "Controllo dei nei con dermatoscopio digitale.", 60, "130.00"),
    ("Ortopedia", "Visita ortopedica", "Valutazione di articolazioni, colonna vertebrale e apparato muscolare.", 30, "110.00"),
    ("Ortopedia", "Infiltrazione articolare", "Iniezione intra-articolare di farmaco antinfiammatorio o acido ialuronico.", 30, "90.00"),
    ("Oculistica", "Visita oculistica", "Controllo dell'acuita' visiva, del fondo oculare e della pressione dell'occhio.", 30, "100.00"),
    ("Oculistica", "Esame del campo visivo", "Valutazione computerizzata del campo visivo.", 30, "70.00"),
    ("Medicina dello Sport", "Visita medico-sportiva agonistica", "Visita per il certificato di idoneita' agonistica con ECG da sforzo.", 60, "60.00"),
    ("Medicina dello Sport", "Visita medico-sportiva non agonistica", "Visita per il certificato di idoneita' all'attivita' non agonistica.", 30, "40.00"),
]

MEDICI = [
    ("Giulia", "Conti", "F", "Cardiologia", "Specialista in cardiologia con esperienza in prevenzione cardiovascolare ed ecocardiografia."),
    ("Anna", "Ferri", "F", "Dermatologia", "Dermatologa, esperta in dermatoscopia e diagnosi precoce dei tumori cutanei."),
    ("Paolo", "Marino", "M", "Ortopedia", "Ortopedico, si occupa di traumatologia sportiva e patologie del ginocchio."),
    ("Sara", "Greco", "F", "Oculistica", "Oculista, si occupa di glaucoma e di chirurgia refrattiva."),
    ("Marco", "Gallo", "M", "Medicina dello Sport", "Medico dello sport, collabora con diverse societa' sportive del territorio."),
]

PAZIENTI = [
    ("Mario", "Esposito", "M"), ("Francesca", "Russo", "F"), ("Giuseppe", "Romano", "M"),
    ("Chiara", "Colombo", "F"), ("Antonio", "Ricci", "M"), ("Martina", "Bruno", "F"),
    ("Alessandro", "De Luca", "M"), ("Valentina", "Costa", "F"), ("Francesco", "Fontana", "M"),
    ("Elena", "Caruso", "F"), ("Davide", "Moretti", "M"), ("Sofia", "Barbieri", "F"),
    ("Lorenzo", "Lombardi", "M"), ("Giorgia", "Mancini", "F"), ("Matteo", "Rizzo", "M"),
    ("Federica", "Gentile", "F"), ("Riccardo", "Martinelli", "M"), ("Ilaria", "Vitale", "F"),
    ("Alessia", "Leone", "F"), ("Stefano", "Longo", "M"),
]

DIAGNOSI = {
    "Visita cardiologica": [
        ("Obiettivita' cardiaca nella norma. Pressione arteriosa 125/80 mmHg.", "Nessuna terapia. Mantenere attivita' fisica regolare.", "Controllo tra 12 mesi."),
        ("Ipertensione arteriosa di grado lieve.", "Ramipril 5 mg, 1 compressa al mattino. Dieta iposodica.", "Monitorare la pressione a domicilio e ricontrollo tra 3 mesi."),
    ],
    "Elettrocardiogramma (ECG)": [
        ("Ritmo sinusale, frequenza 68 bpm. Nessuna alterazione della ripolarizzazione.", None, "Tracciato nella norma."),
        ("Ritmo sinusale con rare extrasistoli sopraventricolari isolate.", "Ridurre caffeina e alcol.", "Eventuale Holter ECG se compaiono palpitazioni."),
    ],
    "Ecocardiogramma color-doppler": [
        ("Ventricolo sinistro di dimensioni e funzione conservate (FE 60%). Lieve insufficienza mitralica.", None, "Ricontrollo ecocardiografico tra 2 anni."),
        ("Esame nei limiti della norma.", None, None),
    ],
    "Visita dermatologica": [
        ("Dermatite seborroica del volto.", "Crema a base di ketoconazolo 2%, 1 applicazione al giorno per 3 settimane.", "Evitare detergenti aggressivi."),
        ("Acne papulo-pustolosa di grado moderato.", "Gel di adapalene la sera e detergente delicato.", "Controllo tra 2 mesi."),
    ],
    "Mappatura nei (dermatoscopia)": [
        ("Nevi melanocitici benigni, nessuna lesione sospetta.", None, "Controllo annuale e protezione solare elevata."),
        ("Nevo atipico in regione dorsale, da monitorare.", None, "Ricontrollo dermatoscopico tra 6 mesi."),
    ],
    "Visita ortopedica": [
        ("Lombalgia meccanica senza segni di compressione radicolare.", "Ibuprofene 600 mg al bisogno per 5 giorni. Ginnastica posturale.", "Rivalutazione se i sintomi persistono oltre 4 settimane."),
        ("Gonalgia destra da sovraccarico funzionale.", "Riposo relativo, ghiaccio e fisioterapia (10 sedute).", None),
    ],
    "Infiltrazione articolare": [
        ("Gonartrosi bilaterale di grado moderato. Eseguita infiltrazione di acido ialuronico al ginocchio destro.", "Riposo per 48 ore, evitare sforzi intensi.", "Seconda infiltrazione tra 2 settimane."),
    ],
    "Visita oculistica": [
        ("Miopia lieve bilaterale. Fondo oculare nella norma, tono oculare 15 mmHg.", "Prescrizione di lenti correttive.", "Controllo tra 12 mesi."),
        ("Congiuntivite allergica.", "Collirio antistaminico 2 volte al giorno per 10 giorni.", None),
    ],
    "Esame del campo visivo": [
        ("Campo visivo nei limiti della norma in entrambi gli occhi.", None, None),
        ("Lieve riduzione della sensibilita' nel settore nasale superiore dell'occhio sinistro.", None, "Approfondire con OCT del nervo ottico."),
    ],
    "Visita medico-sportiva agonistica": [
        ("Idoneo all'attivita' sportiva agonistica. ECG da sforzo senza alterazioni.", None, "Certificato valido 12 mesi."),
    ],
    "Visita medico-sportiva non agonistica": [
        ("Idoneo all'attivita' sportiva non agonistica.", None, "Certificato valido 12 mesi."),
    ],
}

MOTIVI_ANNULLAMENTO = [
    "Impegno lavorativo imprevisto",
    "Indisposizione del paziente",
    "Richiesta di spostamento ad altra data",
    "Assenza del medico",
]

NOTE_PRENOTAZIONE = [
    None, None, None, None,
    "Porto con me gli esami precedenti",
    "Prima visita",
    "Controllo periodico",
    "Preferirei essere avvisato in caso di ritardo",
]

MESI_CF = "ABCDEHLMPRST"
COMUNI_CF = ["F839", "H501", "F205", "L219", "A944", "G273"]
DISPARI_CF = {
    **dict(zip("0123456789", [1, 0, 5, 7, 9, 13, 15, 17, 19, 21])),
    **dict(zip("ABCDEFGHIJKLMNOPQRSTUVWXYZ",
               [1, 0, 5, 7, 9, 13, 15, 17, 19, 21, 2, 4, 18, 20, 11, 3, 6, 8, 12, 14, 16, 10, 22, 25, 24, 23])),
}


def parti_codice(testo, per_nome):
    lettere = [c for c in testo.upper() if c.isalpha()]
    consonanti = [c for c in lettere if c not in "AEIOU"]
    vocali = [c for c in lettere if c in "AEIOU"]
    if per_nome and len(consonanti) >= 4:
        consonanti = [consonanti[0], consonanti[2], consonanti[3]]
    return "".join(consonanti + vocali + ["X", "X", "X"])[:3]


def codice_fiscale(nome, cognome, sesso, nascita, comune):
    giorno = nascita.day + (40 if sesso == "F" else 0)
    parziale = (parti_codice(cognome, False) + parti_codice(nome, True)
                + f"{nascita.year % 100:02d}" + MESI_CF[nascita.month - 1] + f"{giorno:02d}" + comune)
    somma = 0
    for indice, carattere in enumerate(parziale):
        if indice % 2 == 0:
            somma += DISPARI_CF[carattere]
        elif carattere.isdigit():
            somma += int(carattere)
        else:
            somma += ord(carattere) - ord("A")
    return parziale + chr(ord("A") + somma % 26)


def username_da(nome, cognome):
    pulito = "".join(c for c in cognome.lower() if c.isalnum())
    return f"{nome.lower()}.{pulito}"


def leggi_argomenti():
    parser = argparse.ArgumentParser(description="Popola il database di SalusMed con dati dimostrativi.")
    parser.add_argument("--host", default=os.environ.get("DB_HOST", "localhost"))
    parser.add_argument("--porta", type=int, default=int(os.environ.get("DB_PORT", "3306")))
    parser.add_argument("--utente", default=os.environ.get("DB_USER", "root"))
    parser.add_argument("--password-db", default=os.environ.get("DB_PASSWORD", ""))
    parser.add_argument("--database", default=os.environ.get("DB_NAME", "salusmed"))
    parser.add_argument("--password-utenti", default="Salusmed2026!",
                        help="password assegnata a tutti gli utenti creati (default: Salusmed2026!)")
    parser.add_argument("--mesi-passati", type=int, default=2,
                        help="mesi di storico da generare (default: 2)")
    parser.add_argument("--svuota", action="store_true",
                        help="cancella i dati gia' presenti prima di inserire quelli nuovi")
    parser.add_argument("--seme", type=int, default=42,
                        help="seme casuale, per ottenere sempre gli stessi dati (default: 42)")
    return parser.parse_args()


def connetti(args):
    connessione = pymysql.connect(host=args.host, port=args.porta, user=args.utente,
                                  password=args.password_db, charset="utf8mb4", autocommit=False)
    with connessione.cursor() as cursore:
        cursore.execute(f"CREATE DATABASE IF NOT EXISTS `{args.database}`")
        cursore.execute(f"USE `{args.database}`")
    return connessione


def prepara_tabelle(cursore, svuota):
    for istruzione in TABELLE:
        cursore.execute(istruzione)
    righe = {}
    for tabella in ORDINE_SVUOTAMENTO:
        cursore.execute(f"SELECT COUNT(*) FROM {tabella}")
        righe[tabella] = cursore.fetchone()[0]
    if any(righe.values()):
        if not svuota:
            occupate = ", ".join(f"{t} ({n})" for t, n in righe.items() if n)
            print(f"Il database non e' vuoto: {occupate}.")
            print("Rilancia con --svuota per cancellare i dati esistenti e reinserirli.")
            sys.exit(1)
        for tabella in ORDINE_SVUOTAMENTO:
            cursore.execute(f"DELETE FROM {tabella}")
            cursore.execute(f"ALTER TABLE {tabella} AUTO_INCREMENT = 1")


def inserisci_catalogo(cursore):
    id_specialita = {}
    for nome, descrizione in SPECIALITA:
        cursore.execute("INSERT INTO specialita (nome, descrizione) VALUES (%s, %s)", (nome, descrizione))
        id_specialita[nome] = cursore.lastrowid
    prestazioni = []
    for specialita, nome, descrizione, durata, prezzo in PRESTAZIONI:
        cursore.execute(
            "INSERT INTO prestazione (attiva, descrizione, durata_minuti, nome, prezzo, specialita_id) "
            "VALUES (1, %s, %s, %s, %s, %s)",
            (descrizione, durata, nome, Decimal(prezzo), id_specialita[specialita]))
        prestazioni.append({"id": cursore.lastrowid, "nome": nome, "durata": durata,
                            "prezzo": Decimal(prezzo), "specialita": specialita})
    return id_specialita, prestazioni


def inserisci_persone(cursore, id_specialita, hash_password, casuale):
    cursore.execute(
        "INSERT INTO utente (attivo, password_hash, ruolo, username) VALUES (1, %s, 'ADMIN', 'admin')",
        (hash_password,))
    medici = []
    for indice, (nome, cognome, _, specialita, biografia) in enumerate(MEDICI, start=1):
        cursore.execute(
            "INSERT INTO medico (cognome, email, nome, telefono, biografia, numero_albo, specialita_id) "
            "VALUES (%s, %s, %s, %s, %s, %s, %s)",
            (cognome, f"{username_da(nome, cognome)}@salusmed.example", nome,
             f"081 55501{indice:02d}", biografia, f"NA-{24000 + indice * 137}", id_specialita[specialita]))
        id_medico = cursore.lastrowid
        cursore.execute(
            "INSERT INTO utente (attivo, password_hash, ruolo, username, medico_id) VALUES (1, %s, 'MEDICO', %s, %s)",
            (hash_password, f"dr.{username_da(nome, cognome)}", id_medico))
        medici.append({"id": id_medico, "specialita": specialita})
    pazienti = []
    for nome, cognome, sesso in PAZIENTI:
        nascita = date(casuale.randint(1950, 2004), casuale.randint(1, 12), casuale.randint(1, 28))
        cf = codice_fiscale(nome, cognome, sesso, nascita, casuale.choice(COMUNI_CF))
        username = username_da(nome, cognome)
        cursore.execute(
            "INSERT INTO paziente (cognome, email, nome, telefono, codice_fiscale, data_nascita) "
            "VALUES (%s, %s, %s, %s, %s, %s)",
            (cognome, f"{username}@email.example", nome, f"3{casuale.randint(20, 99)} {casuale.randint(1000000, 9999999)}",
             cf, nascita))
        id_paziente = cursore.lastrowid
        cursore.execute(
            "INSERT INTO utente (attivo, password_hash, ruolo, username, paziente_id) VALUES (1, %s, 'PAZIENTE', %s, %s)",
            (hash_password, username, id_paziente))
        pazienti.append(id_paziente)
    return medici, pazienti


def libero(occupati, chiave, inizio, fine):
    for altro_inizio, altra_fine in occupati.get(chiave, []):
        if inizio < altra_fine and fine > altro_inizio:
            return False
    return True


def genera_appuntamenti(medici, pazienti, prestazioni, mesi_passati, casuale):
    adesso = datetime.now().replace(second=0, microsecond=0)
    oggi = adesso.date()
    primo_giorno = oggi - timedelta(days=30 * mesi_passati)
    ultimo_giorno = oggi + timedelta(days=60)
    per_specialita = {}
    for prestazione in prestazioni:
        per_specialita.setdefault(prestazione["specialita"], []).append(prestazione)
    orari = [time(9, 0) if i == 0 else (datetime.combine(oggi, time(9, 0)) + timedelta(minutes=30 * i)).time()
             for i in range(18)]
    occupati_medico, occupati_paziente = {}, {}
    appuntamenti = []
    giorno = primo_giorno
    while giorno <= ultimo_giorno:
        if giorno.weekday() < 5:
            futuro = giorno > oggi
            for medico in medici:
                quanti = casuale.randint(0, 2) if futuro else casuale.randint(1, 3)
                for ora in casuale.sample(orari, quanti):
                    prestazione = casuale.choice(per_specialita[medico["specialita"]])
                    inizio = datetime.combine(giorno, ora)
                    fine = inizio + timedelta(minutes=prestazione["durata"])
                    if fine.time() > time(18, 0) or fine.date() != giorno:
                        continue
                    paziente = casuale.choice(pazienti)
                    if not libero(occupati_medico, medico["id"], inizio, fine):
                        continue
                    if not libero(occupati_paziente, paziente, inizio, fine):
                        continue
                    if inizio <= adesso:
                        stato = "ANNULLATO" if casuale.random() < 0.1 else "COMPLETATO"
                    else:
                        tiro = casuale.random()
                        stato = "ANNULLATO" if tiro < 0.08 else ("CONFERMATO" if tiro < 0.5 else "PRENOTATO")
                    creato = inizio - timedelta(days=casuale.randint(2, 30), hours=casuale.randint(0, 8))
                    if creato > adesso:
                        creato = adesso - timedelta(hours=casuale.randint(1, 48))
                    if stato != "ANNULLATO":
                        occupati_medico.setdefault(medico["id"], []).append((inizio, fine))
                        occupati_paziente.setdefault(paziente, []).append((inizio, fine))
                    appuntamenti.append({
                        "inizio": inizio, "fine": fine, "creato": creato, "stato": stato,
                        "importo": prestazione["prezzo"], "prestazione": prestazione,
                        "medico": medico["id"], "paziente": paziente,
                        "note": casuale.choice(NOTE_PRENOTAZIONE),
                        "motivo": casuale.choice(MOTIVI_ANNULLAMENTO) if stato == "ANNULLATO" else None,
                    })
        giorno += timedelta(days=1)
    appuntamenti.sort(key=lambda a: a["inizio"])
    return appuntamenti


def inserisci_appuntamenti(cursore, appuntamenti, casuale):
    progressivi = {}
    referti = 0
    for app in appuntamenti:
        cursore.execute(
            "INSERT INTO appuntamento (creato_il, data_ora_fine, data_ora_inizio, importo, motivo_annullamento, "
            "note, stato, medico_id, paziente_id, prestazione_id) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s)",
            (app["creato"], app["fine"], app["inizio"], app["importo"], app["motivo"], app["note"],
             app["stato"], app["medico"], app["paziente"], app["prestazione"]["id"]))
        if app["stato"] != "COMPLETATO":
            continue
        emissione = app["fine"] + timedelta(minutes=casuale.randint(5, 40))
        anno = emissione.year
        progressivi[anno] = progressivi.get(anno, 0) + 1
        diagnosi, terapia, note = casuale.choice(DIAGNOSI[app["prestazione"]["nome"]])
        cursore.execute(
            "INSERT INTO referto (codice, data_emissione, diagnosi, note, terapia, appuntamento_id) "
            "VALUES (%s, %s, %s, %s, %s, %s)",
            (f"REF-{anno}-{progressivi[anno]:06d}", emissione, diagnosi, note, terapia, cursore.lastrowid))
        referti += 1
    return referti


def main():
    args = leggi_argomenti()
    casuale = random.Random(args.seme)
    try:
        connessione = connetti(args)
    except pymysql.err.OperationalError as errore:
        print(f"Connessione a MySQL non riuscita ({args.host}:{args.porta}): {errore.args[1]}")
        sys.exit(1)
    hash_password = bcrypt.hashpw(args.password_utenti.encode(), bcrypt.gensalt(rounds=10)).decode()
    try:
        with connessione.cursor() as cursore:
            prepara_tabelle(cursore, args.svuota)
            id_specialita, prestazioni = inserisci_catalogo(cursore)
            medici, pazienti = inserisci_persone(cursore, id_specialita, hash_password, casuale)
            appuntamenti = genera_appuntamenti(medici, pazienti, prestazioni, args.mesi_passati, casuale)
            referti = inserisci_appuntamenti(cursore, appuntamenti, casuale)
        connessione.commit()
    except Exception:
        connessione.rollback()
        raise
    finally:
        connessione.close()

    stati = {}
    for app in appuntamenti:
        stati[app["stato"]] = stati.get(app["stato"], 0) + 1
    print(f"Database '{args.database}' popolato:")
    print(f"  {len(SPECIALITA)} specialita', {len(PRESTAZIONI)} prestazioni, {len(MEDICI)} medici, {len(PAZIENTI)} pazienti")
    print(f"  {len(appuntamenti)} appuntamenti " + ", ".join(f"{s.lower()} {n}" for s, n in sorted(stati.items())))
    print(f"  {referti} referti")
    print()
    print(f"Credenziali (password per tutti: {args.password_utenti}):")
    print("  amministratore: admin")
    print("  medico:         " + f"dr.{username_da(MEDICI[0][0], MEDICI[0][1])}")
    print("  paziente:       " + username_da(PAZIENTI[0][0], PAZIENTI[0][1]))


if __name__ == "__main__":
    main()
