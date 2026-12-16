package it.salusmed.clinica.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.salusmed.clinica.dto.AppuntamentoDto;
import it.salusmed.clinica.dto.AppuntamentoDto.CambioStatoRequest;
import it.salusmed.clinica.dto.AppuntamentoDto.PrenotazioneRequest;
import it.salusmed.clinica.model.StatoAppuntamento;
import it.salusmed.clinica.model.Utente;
import it.salusmed.clinica.service.AppuntamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/appuntamenti")
@Tag(name = "Appuntamenti")
public class AppuntamentoController {

    private final AppuntamentoService service;

    public AppuntamentoController(AppuntamentoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Elenco appuntamenti visibili all'utente")
    public List<AppuntamentoDto> elenco(@AuthenticationPrincipal Utente utente,
                                        @RequestParam(required = false) StatoAppuntamento stato) {
        return service.elenco(utente, stato);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Dettaglio appuntamento")
    @ApiResponse(responseCode = "403", description = "Appuntamento di un altro utente")
    @ApiResponse(responseCode = "404", description = "Inesistente")
    public AppuntamentoDto dettaglio(@AuthenticationPrincipal Utente utente, @PathVariable Long id) {
        return service.dettaglio(utente, id);
    }

    @PostMapping
    @Operation(summary = "Prenota una visita")
    @ApiResponse(responseCode = "201", description = "Prenotazione creata (stato PRENOTATO)")
    @ApiResponse(responseCode = "409", description = "Slot occupato o regola di business violata")
    public ResponseEntity<AppuntamentoDto> prenota(@AuthenticationPrincipal Utente utente,
                                                   @Valid @RequestBody PrenotazioneRequest req) {
        AppuntamentoDto creato = service.prenota(utente, req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creato.getId()).toUri();
        return ResponseEntity.created(location).body(creato);
    }

    @PatchMapping("/{id}/stato")
    @Operation(summary = "Cambia lo stato (conferma, completa, annulla)")
    @ApiResponse(responseCode = "409", description = "Transizione non ammessa")
    public AppuntamentoDto cambiaStato(@AuthenticationPrincipal Utente utente, @PathVariable Long id,
                                       @Valid @RequestBody CambioStatoRequest req) {
        return service.cambiaStato(utente, id, req);
    }
}
