package it.salusmed.clinica.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.salusmed.clinica.dto.AuthDto.LoginRequest;
import it.salusmed.clinica.dto.AuthDto.LoginResponse;
import it.salusmed.clinica.dto.AuthDto.ProfiloUtente;
import it.salusmed.clinica.dto.AuthDto.RegistrazioneRequest;
import it.salusmed.clinica.model.Utente;
import it.salusmed.clinica.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticazione")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Login")
    @ApiResponse(responseCode = "200", description = "Autenticazione riuscita")
    @ApiResponse(responseCode = "401", description = "Credenziali non valide")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/registrazione")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Registrazione paziente")
    @ApiResponse(responseCode = "201", description = "Paziente registrato")
    @ApiResponse(responseCode = "400", description = "Dati non validi")
    @ApiResponse(responseCode = "409", description = "Username, email o codice fiscale gia' presenti")
    public LoginResponse registrazione(@Valid @RequestBody RegistrazioneRequest req) {
        return authService.registraPaziente(req);
    }

    @GetMapping("/me")
    @Operation(summary = "Profilo dell'utente autenticato")
    public ProfiloUtente me(@AuthenticationPrincipal Utente utente) {
        return ProfiloUtente.from(utente);
    }
}
