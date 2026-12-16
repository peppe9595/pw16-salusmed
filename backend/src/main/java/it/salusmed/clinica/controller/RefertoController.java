package it.salusmed.clinica.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.salusmed.clinica.dto.RefertoDto;
import it.salusmed.clinica.dto.RefertoDto.RefertoRequest;
import it.salusmed.clinica.model.Utente;
import it.salusmed.clinica.service.RefertoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/referti")
@Tag(name = "Referti", description = "Emissione e consultazione dei referti")
public class RefertoController {

    private final RefertoService service;

    public RefertoController(RefertoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Referti visibili all'utente")
    public List<RefertoDto> elenco(@AuthenticationPrincipal Utente utente) {
        return service.elenco(utente);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Dettaglio referto")
    @ApiResponse(responseCode = "403")
    public RefertoDto dettaglio(@AuthenticationPrincipal Utente utente, @PathVariable Long id) {
        return service.dettaglio(utente, id);
    }

    @PostMapping
    @PreAuthorize("hasRole('MEDICO')")
    @Operation(summary = "Completa la visita ed emette il referto")
    @ApiResponse(responseCode = "201", description = "Referto emesso")
    @ApiResponse(responseCode = "409", description = "Visita non ancora iniziata, non confermata o referto gia' presente")
    public ResponseEntity<RefertoDto> emetti(@AuthenticationPrincipal Utente utente,
                                             @Valid @RequestBody RefertoRequest req) {
        RefertoDto referto = service.emetti(utente, req);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(referto.getId()).toUri();
        return ResponseEntity.created(location).body(referto);
    }
}
