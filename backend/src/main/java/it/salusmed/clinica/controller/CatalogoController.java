package it.salusmed.clinica.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.salusmed.clinica.dto.CatalogoDto.MedicoDto;
import it.salusmed.clinica.dto.CatalogoDto.PazienteDto;
import it.salusmed.clinica.dto.CatalogoDto.PrestazioneDto;
import it.salusmed.clinica.dto.CatalogoDto.PrestazioneRequest;
import it.salusmed.clinica.dto.CatalogoDto.SlotDto;
import it.salusmed.clinica.dto.CatalogoDto.SpecialitaDto;
import it.salusmed.clinica.service.CatalogoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Catalogo")
public class CatalogoController {

    private final CatalogoService catalogo;

    public CatalogoController(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/specialita")
    @Operation(summary = "Elenco delle specialita'")
    public List<SpecialitaDto> specialita() {
        return catalogo.elencoSpecialita();
    }

    @GetMapping("/prestazioni")
    @Operation(summary = "Listino prestazioni attive")
    public List<PrestazioneDto> prestazioni(@RequestParam(required = false) Long specialitaId) {
        return catalogo.elencoPrestazioni(specialitaId);
    }

    @GetMapping("/prestazioni/{id}")
    @Operation(summary = "Dettaglio prestazione")
    @ApiResponse(responseCode = "404")
    public PrestazioneDto prestazione(@PathVariable Long id) {
        return catalogo.prestazione(id);
    }

    @PostMapping("/prestazioni")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crea una prestazione a listino")
    @ApiResponse(responseCode = "201", description = "Creata")
    public ResponseEntity<PrestazioneDto> creaPrestazione(@Valid @RequestBody PrestazioneRequest req) {
        PrestazioneDto creata = catalogo.creaPrestazione(req);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creata.getId()).toUri();
        return ResponseEntity.created(location).body(creata);
    }

    @PutMapping("/prestazioni/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifica una prestazione")
    public PrestazioneDto aggiornaPrestazione(@PathVariable Long id, @Valid @RequestBody PrestazioneRequest req) {
        return catalogo.aggiornaPrestazione(id, req);
    }

    @DeleteMapping("/prestazioni/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Rimuove una prestazione dal listino")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> eliminaPrestazione(@PathVariable Long id) {
        catalogo.disattivaPrestazione(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/medici")
    @Operation(summary = "Elenco medici")
    public List<MedicoDto> medici(@RequestParam(required = false) Long specialitaId) {
        return catalogo.elencoMedici(specialitaId);
    }

    @GetMapping("/medici/{id}")
    @Operation(summary = "Dettaglio medico")
    public MedicoDto medico(@PathVariable Long id) {
        return catalogo.medico(id);
    }

    @GetMapping("/medici/{id}/disponibilita")
    @Operation(summary = "Slot liberi del medico")
    public List<SlotDto> disponibilita(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam Long prestazioneId) {
        return catalogo.disponibilita(id, prestazioneId, data);
    }

    @GetMapping("/pazienti")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @Operation(summary = "Anagrafica pazienti")
    public List<PazienteDto> pazienti() {
        return catalogo.elencoPazienti();
    }
}
