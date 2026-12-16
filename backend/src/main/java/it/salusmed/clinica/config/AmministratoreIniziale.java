package it.salusmed.clinica.config;

import it.salusmed.clinica.model.Ruolo;
import it.salusmed.clinica.model.Utente;
import it.salusmed.clinica.repository.UtenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AmministratoreIniziale implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AmministratoreIniziale.class);

    private final UtenteRepository utenti;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public AmministratoreIniziale(UtenteRepository utenti, PasswordEncoder encoder,
                                  @Value("${salusmed.admin.username:}") String username,
                                  @Value("${salusmed.admin.password:}") String password) {
        this.utenti = utenti;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (username.isBlank() || password.isBlank()) {
            log.warn("ADMIN_USERNAME o ADMIN_PASSWORD non impostate: nessun amministratore creato");
            return;
        }
        if (utenti.existsByUsername(username)) {
            log.info("Utente '{}' gia' presente: amministratore non modificato", username);
            return;
        }
        utenti.save(new Utente(username, encoder.encode(password), Ruolo.ADMIN));
        log.info("Creato l'amministratore '{}'", username);
    }
}
