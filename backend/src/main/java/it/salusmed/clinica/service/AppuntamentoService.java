package it.salusmed.clinica.service;

import it.salusmed.clinica.config.OrarioAmbulatorio;
import it.salusmed.clinica.dto.AppuntamentoDto;
import it.salusmed.clinica.dto.AppuntamentoDto.CambioStatoRequest;
import it.salusmed.clinica.dto.AppuntamentoDto.PrenotazioneRequest;
import it.salusmed.clinica.exception.AccessoNegatoException;
import it.salusmed.clinica.exception.BusinessException;
import it.salusmed.clinica.exception.ResourceNotFoundException;
import it.salusmed.clinica.model.Appuntamento;
import it.salusmed.clinica.model.Medico;
import it.salusmed.clinica.model.Paziente;
import it.salusmed.clinica.model.Prestazione;
import it.salusmed.clinica.model.Ruolo;
import it.salusmed.clinica.model.StatoAppuntamento;
import it.salusmed.clinica.model.Utente;
import it.salusmed.clinica.repository.AppuntamentoRepository;
import it.salusmed.clinica.repository.MedicoRepository;
import it.salusmed.clinica.repository.PazienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AppuntamentoService {

    static final Duration PREAVVISO_ANNULLAMENTO = Duration.ofHours(24);

    private final AppuntamentoRepository appuntamenti;
    private final MedicoRepository medici;
    private final PazienteRepository pazienti;
    private final CatalogoService catalogo;
    private final PoliticaAccesso accesso;
    private final OrarioAmbulatorio orario;
    private final Clock clock;

    public AppuntamentoService(AppuntamentoRepository appuntamenti, MedicoRepository medici,
                               PazienteRepository pazienti, CatalogoService catalogo, PoliticaAccesso accesso,
                               OrarioAmbulatorio orario, Clock clock) {
        this.appuntamenti = appuntamenti;
        this.medici = medici;
        this.pazienti = pazienti;
        this.catalogo = catalogo;
        this.accesso = accesso;
        this.orario = orario;
        this.clock = clock;
    }

    public List<AppuntamentoDto> elenco(Utente utente, StatoAppuntamento stato) {
        List<Appuntamento> lista;

        switch (utente.getRuolo()) {
            case PAZIENTE:
                lista = appuntamenti.findByPazienteIdOrderByDataOraInizioDesc(
                        utente.getPaziente().getId());
                break;

            case MEDICO:
                lista = appuntamenti.findByMedicoIdOrderByDataOraInizioAsc(
                        utente.getMedico().getId());
                break;

            case ADMIN:
                lista = appuntamenti.findAllByOrderByDataOraInizioDesc();
                break;

            default:
                throw new IllegalStateException("Ruolo non gestito");
        }
        return lista.stream()
                .filter(app -> stato == null || app.getStato() == stato)
                .map(AppuntamentoDto::from)
                .toList();
    }

    public AppuntamentoDto dettaglio(Utente utente, Long id) {
        Appuntamento app = trova(id);
        accesso.verifica(utente, app);
        return AppuntamentoDto.from(app);
    }

    @Transactional
    public AppuntamentoDto prenota(Utente utente, PrenotazioneRequest req) {
        Paziente paziente = risolviPaziente(utente, req.getPazienteId());
        Medico medico = medici.findById(req.getMedicoId())
                .orElseThrow(() -> new ResourceNotFoundException("Medico", req.getMedicoId()));
        Prestazione prestazione = catalogo.trovaPrestazione(req.getPrestazioneId());
        if (!prestazione.isAttiva()) {
            throw new BusinessException("La prestazione non e' piu' disponibile a listino");
        }

        LocalDateTime inizio = req.getDataOraInizio().withSecond(0).withNano(0);
        LocalDateTime fine = inizio.plusMinutes(prestazione.getDurataMinuti());
        verificaOrario(inizio, prestazione.getDurataMinuti());

        if (!appuntamenti.lockSovrapposizioniMedico(medico.getId(), inizio, fine).isEmpty()) {
            throw new BusinessException("Lo slot selezionato non e' piu' disponibile per " + medico.getNomeVisualizzato());
        }
        if (appuntamenti.pazienteOccupato(paziente.getId(), inizio, fine)) {
            throw new BusinessException("Il paziente ha gia' un altro appuntamento in questo orario");
        }

        Appuntamento nuovo = new Appuntamento(paziente, medico, prestazione, inizio, req.getNote());
        return AppuntamentoDto.from(appuntamenti.save(nuovo));
    }

    @Transactional
    public AppuntamentoDto cambiaStato(Utente utente, Long id, CambioStatoRequest req) {
        Appuntamento app = trova(id);
        accesso.verifica(utente, app);

        if (utente.is(Ruolo.PAZIENTE)) {
            if (req.getStato() != StatoAppuntamento.ANNULLATO) {
                throw new AccessoNegatoException("il paziente puo' solo annullare i propri appuntamenti");
            }
            if (Duration.between(LocalDateTime.now(clock), app.getDataOraInizio()).compareTo(PREAVVISO_ANNULLAMENTO) < 0) {
                throw new BusinessException("Annullamento online consentito fino a 24 ore prima della visita: "
                        + "contattare la segreteria");
            }
        }
        app.cambiaStato(req.getStato(), req.getMotivo());
        return AppuntamentoDto.from(app);
    }

    private void verificaOrario(LocalDateTime inizio, int durata) {
        LocalDateTime adesso = LocalDateTime.now(clock);
        if (!inizio.isAfter(adesso)) {
            throw new BusinessException("Non e' possibile prenotare nel passato");
        }
        if (inizio.toLocalDate().isAfter(adesso.toLocalDate().plusDays(orario.getGiorniMaxAnticipo()))) {
            throw new BusinessException("Le prenotazioni sono aperte fino a " + orario.getGiorniMaxAnticipo() + " giorni");
        }
        if (!orario.isGiornoLavorativo(inizio.toLocalDate()) || !orario.contiene(inizio.toLocalTime(), durata)) {
            throw new BusinessException("Orario fuori dall'apertura dell'ambulatorio ("
                    + orario.getApertura() + "-" + orario.getChiusura() + ", lun-ven)");
        }
    }

    private Paziente risolviPaziente(Utente utente, Long pazienteIdRichiesto) {
        return switch (utente.getRuolo()) {
            case PAZIENTE : {
                utente.getPaziente();
            }
            case ADMIN : {
                if (pazienteIdRichiesto == null) {
                    throw new BusinessException("Indicare il paziente (pazienteId)");
                }
                yield pazienti.findById(pazienteIdRichiesto)
                        .orElseThrow(() -> new ResourceNotFoundException("Paziente", pazienteIdRichiesto));
            }
            case MEDICO : {
                throw new AccessoNegatoException("i medici non effettuano prenotazioni");
            }
        };
    }

    private Appuntamento trova(Long id) {
        return appuntamenti.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appuntamento", id));
    }
}
