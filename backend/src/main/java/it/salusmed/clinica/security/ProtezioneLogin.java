package it.salusmed.clinica.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProtezioneLogin {

    private static class Stato {

        private final int falliti;
        private final Instant primoFallimento;
        private final Instant bloccatoFinoA;

        Stato(int falliti, Instant primoFallimento, Instant bloccatoFinoA) {
            this.falliti = falliti;
            this.primoFallimento = primoFallimento;
            this.bloccatoFinoA = bloccatoFinoA;
        }

        int getFalliti() {
            return falliti;
        }

        Instant getPrimoFallimento() {
            return primoFallimento;
        }

        Instant getBloccatoFinoA() {
            return bloccatoFinoA;
        }
    }

    private final Map<String, Stato> tentativi = new ConcurrentHashMap<>();
    private final int maxTentativi;
    private final Duration finestra;
    private final Duration durataBlocco;
    private final Clock clock;

    public ProtezioneLogin(@Value("${salusmed.login.max-tentativi:5}") int maxTentativi,
                           @Value("${salusmed.login.finestra-minuti:15}") long finestraMinuti,
                           @Value("${salusmed.login.blocco-minuti:15}") long bloccoMinuti,
                           Clock clock) {
        this.maxTentativi = maxTentativi;
        this.finestra = Duration.ofMinutes(finestraMinuti);
        this.durataBlocco = Duration.ofMinutes(bloccoMinuti);
        this.clock = clock;
    }

    public void verificaNonBloccato(String username) {
        Stato stato = tentativi.get(chiave(username));
        Instant ora = clock.instant();
        if (stato != null && stato.getBloccatoFinoA() != null && ora.isBefore(stato.getBloccatoFinoA())) {
            throw new LoginBloccatoException(Duration.between(ora, stato.getBloccatoFinoA()));
        }
    }

    public void registraFallimento(String username) {
        Instant ora = clock.instant();
        tentativi.compute(chiave(username), (chiaveUtente, stato) -> {
            if (stato == null || stato.getPrimoFallimento().plus(finestra).isBefore(ora)
                    || (stato.getBloccatoFinoA() != null && !ora.isBefore(stato.getBloccatoFinoA()))) {
                stato = new Stato(0, ora, null);
            }
            int falliti = stato.getFalliti() + 1;
            return new Stato(falliti, stato.getPrimoFallimento(), falliti >= maxTentativi ? ora.plus(durataBlocco) : null);
        });
    }

    public void registraSuccesso(String username) {
        tentativi.remove(chiave(username));
    }

    private static String chiave(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    public static class LoginBloccatoException extends RuntimeException {
        private final Duration attesa;

        public LoginBloccatoException(Duration attesa) {
            super("Troppi tentativi di accesso falliti. Riprova tra " + Math.max(1, attesa.toMinutes() + 1) + " minuti");
            this.attesa = attesa;
        }

        public Duration getAttesa() {
            return attesa;
        }
    }
}
