package it.salusmed.clinica.service;

import it.salusmed.clinica.dto.RefertoDto;
import it.salusmed.clinica.dto.RefertoDto.RefertoRequest;
import it.salusmed.clinica.exception.AccessoNegatoException;
import it.salusmed.clinica.exception.ResourceNotFoundException;
import it.salusmed.clinica.model.Appuntamento;
import it.salusmed.clinica.model.Referto;
import it.salusmed.clinica.model.Ruolo;
import it.salusmed.clinica.model.StatoAppuntamento;
import it.salusmed.clinica.model.Utente;
import it.salusmed.clinica.repository.AppuntamentoRepository;
import it.salusmed.clinica.repository.RefertoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Year;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RefertoService {

    private final RefertoRepository referti;
    private final AppuntamentoRepository appuntamenti;
    private final PoliticaAccesso accesso;
    private final Clock clock;

    public RefertoService(RefertoRepository referti, AppuntamentoRepository appuntamenti,
                          PoliticaAccesso accesso, Clock clock) {
        this.referti = referti;
        this.appuntamenti = appuntamenti;
        this.accesso = accesso;
        this.clock = clock;
    }

    public List<RefertoDto> elenco(Utente utente) {
        List<Referto> lista = switch (utente.getRuolo()) {
            case PAZIENTE -> referti.findByAppuntamentoPazienteIdOrderByDataEmissioneDesc(utente.getPaziente().getId());
            case MEDICO -> referti.findByAppuntamentoMedicoIdOrderByDataEmissioneDesc(utente.getMedico().getId());
            case ADMIN -> referti.findAllByOrderByDataEmissioneDesc();
        };
        return lista.stream().map(RefertoDto::from).toList();
    }

    public RefertoDto dettaglio(Utente utente, Long id) {
        Referto ref = referti.findById(id).orElseThrow(() -> new ResourceNotFoundException("Referto", id));
        accesso.verifica(utente, ref.getAppuntamento());
        return RefertoDto.from(ref);
    }

    @Transactional
    public RefertoDto emetti(Utente utente, RefertoRequest req) {
        Appuntamento app = appuntamenti.findById(req.getAppuntamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Appuntamento", req.getAppuntamentoId()));
        if (!utente.is(Ruolo.MEDICO) || !app.getMedico().getId().equals(utente.getMedico().getId())) {
            throw new AccessoNegatoException("solo il medico che ha eseguito la visita puo' emettere il referto");
        }
        if (app.getStato() == StatoAppuntamento.CONFERMATO) {
            app.completa();
        }
        Referto ref = new Referto(app, prossimoCodice(), req.getDiagnosi(), req.getTerapia(), req.getNote());
        return RefertoDto.from(referti.save(ref));
    }

    String prossimoCodice() {
        String prefisso = "REF-" + Year.now(clock).getValue() + "-";
        long progressivo = referti.countByCodiceStartingWith(prefisso) + 1;
        return prefisso + String.format("%06d", progressivo);
    }
}
