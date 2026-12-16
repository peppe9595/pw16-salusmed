package it.salusmed.clinica.service;

import it.salusmed.clinica.dto.AuthDto.LoginRequest;
import it.salusmed.clinica.dto.AuthDto.LoginResponse;
import it.salusmed.clinica.dto.AuthDto.ProfiloUtente;
import it.salusmed.clinica.dto.AuthDto.RegistrazioneRequest;
import it.salusmed.clinica.exception.BusinessException;
import it.salusmed.clinica.exception.ValidazioneException;
import java.util.List;
import java.util.Locale;
import it.salusmed.clinica.model.Paziente;
import it.salusmed.clinica.model.Utente;
import it.salusmed.clinica.repository.PazienteRepository;
import it.salusmed.clinica.repository.UtenteRepository;
import it.salusmed.clinica.security.JwtService;
import it.salusmed.clinica.security.ProtezioneLogin;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UtenteRepository utenti;
    private final PazienteRepository pazienti;
    private final PasswordEncoder encoder;
    private final ProtezioneLogin protezioneLogin;

    public AuthService(AuthenticationManager authManager, JwtService jwtService, UtenteRepository utenti,
                       PazienteRepository pazienti, PasswordEncoder encoder, ProtezioneLogin protezioneLogin) {
        this.protezioneLogin = protezioneLogin;
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.utenti = utenti;
        this.pazienti = pazienti;
        this.encoder = encoder;
    }

    public LoginResponse login(LoginRequest req) {
        protezioneLogin.verificaNonBloccato(req.getUsername());
        try {
            var auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
            protezioneLogin.registraSuccesso(req.getUsername());
            return risposta((Utente) auth.getPrincipal());
        } catch (AuthenticationException ex) {
            protezioneLogin.registraFallimento(req.getUsername());
            throw new BadCredentialsException("Credenziali non valide");
        }
    }

    @Transactional
    public LoginResponse registraPaziente(RegistrazioneRequest req) {
        if (utenti.existsByUsername(req.getUsername())) {
            throw new BusinessException("Username gia' in uso");
        }
        String cf = req.getCodiceFiscale().toUpperCase();
        if (pazienti.existsByCodiceFiscale(cf)) {
            throw new BusinessException("Esiste gia' un paziente con questo codice fiscale");
        }
        if (pazienti.existsByEmail(req.getEmail())) {
            throw new BusinessException("Email gia' registrata");
        }
        Paziente paziente = pazienti.save(new Paziente(req.getNome().trim(), req.getCognome().trim(), req.getEmail().trim(),
                req.getTelefono(), cf, req.getDataNascita()));
        Utente utente = utenti.save(Utente.perPaziente(req.getUsername(), encoder.encode(req.getPassword()), paziente));
        return risposta(utente);
    }

    private LoginResponse risposta(Utente utente) {
        return new LoginResponse(jwtService.generaToken(utente), "Bearer", jwtService.getDurataSecondi(),
                ProfiloUtente.from(utente));
    }
}
