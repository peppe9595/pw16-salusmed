package it.salusmed.clinica.service;

import it.salusmed.clinica.config.OrarioAmbulatorio;
import it.salusmed.clinica.dto.CatalogoDto.MedicoDto;
import it.salusmed.clinica.dto.CatalogoDto.PazienteDto;
import it.salusmed.clinica.dto.CatalogoDto.PrestazioneDto;
import it.salusmed.clinica.dto.CatalogoDto.PrestazioneRequest;
import it.salusmed.clinica.dto.CatalogoDto.SlotDto;
import it.salusmed.clinica.dto.CatalogoDto.SpecialitaDto;
import it.salusmed.clinica.exception.BusinessException;
import it.salusmed.clinica.exception.ResourceNotFoundException;
import it.salusmed.clinica.model.Appuntamento;
import it.salusmed.clinica.model.Medico;
import it.salusmed.clinica.model.Prestazione;
import it.salusmed.clinica.model.Specialita;
import it.salusmed.clinica.repository.AppuntamentoRepository;
import it.salusmed.clinica.repository.MedicoRepository;
import it.salusmed.clinica.repository.PazienteRepository;
import it.salusmed.clinica.repository.PrestazioneRepository;
import it.salusmed.clinica.repository.SpecialitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final SpecialitaRepository specialita;
    private final PrestazioneRepository prestazioni;
    private final MedicoRepository medici;
    private final PazienteRepository pazienti;
    private final AppuntamentoRepository appuntamenti;
    private final OrarioAmbulatorio orario;
    private final Clock clock;

    public CatalogoService(SpecialitaRepository specialita, PrestazioneRepository prestazioni, MedicoRepository medici,
                           PazienteRepository pazienti, AppuntamentoRepository appuntamenti,
                           OrarioAmbulatorio orario, Clock clock) {
        this.specialita = specialita;
        this.prestazioni = prestazioni;
        this.medici = medici;
        this.pazienti = pazienti;
        this.appuntamenti = appuntamenti;
        this.orario = orario;
        this.clock = clock;
    }

    public List<SpecialitaDto> elencoSpecialita() {
        return specialita.findAllByOrderByNomeAsc().stream().map(SpecialitaDto::from).toList();
    }

    public List<PrestazioneDto> elencoPrestazioni(Long specialitaId) {
        List<Prestazione> lista = specialitaId == null
                ? prestazioni.findByAttivaTrueOrderByNomeAsc()
                : prestazioni.findBySpecialitaIdAndAttivaTrueOrderByNomeAsc(specialitaId);
        return lista.stream().map(PrestazioneDto::from).toList();
    }

    public PrestazioneDto prestazione(Long id) {
        return PrestazioneDto.from(trovaPrestazione(id));
    }

    @Transactional
    public PrestazioneDto creaPrestazione(PrestazioneRequest req) {
        Prestazione prest = new Prestazione(req.getNome(), req.getDescrizione(), req.getDurataMinuti(), req.getPrezzo(), trovaSpecialita(req.getSpecialitaId()));
        return PrestazioneDto.from(prestazioni.save(prest));
    }

    @Transactional
    public PrestazioneDto aggiornaPrestazione(Long id, PrestazioneRequest req) {
        Prestazione prest = trovaPrestazione(id);
        prest.setNome(req.getNome());
        prest.setDescrizione(req.getDescrizione());
        prest.setDurataMinuti(req.getDurataMinuti());
        prest.setPrezzo(req.getPrezzo());
        prest.setSpecialita(trovaSpecialita(req.getSpecialitaId()));
        if (req.getAttiva() != null) {
            prest.setAttiva(req.getAttiva());
        }
        return PrestazioneDto.from(prest);
    }

    @Transactional
    public void disattivaPrestazione(Long id) {
        trovaPrestazione(id).setAttiva(false);
    }

    public List<MedicoDto> elencoMedici(Long specialitaId) {
        List<Medico> lista = specialitaId == null
                ? medici.findAllByOrderByCognomeAsc()
                : medici.findBySpecialitaIdOrderByCognomeAsc(specialitaId);
        return lista.stream().map(MedicoDto::from).toList();
    }

    public MedicoDto medico(Long id) {
        return MedicoDto.from(medici.findById(id).orElseThrow(() -> new ResourceNotFoundException("Medico", id)));
    }

    public List<PazienteDto> elencoPazienti() {
        return pazienti.findAllByOrderByCognomeAscNomeAsc().stream().map(PazienteDto::from).toList();
    }

    public List<SlotDto> disponibilita(Long medicoId, Long prestazioneId, LocalDate data) {
        Medico medico = medici.findById(medicoId).orElseThrow(() -> new ResourceNotFoundException("Medico", medicoId));
        Prestazione prestazione = trovaPrestazione(prestazioneId);
        if (!medico.puoErogare(prestazione)) {
            throw new BusinessException("Il medico non eroga la prestazione selezionata");
        }
        LocalDateTime adesso = LocalDateTime.now(clock);
        if (!orario.isGiornoLavorativo(data) || data.isBefore(adesso.toLocalDate())
                || data.isAfter(adesso.toLocalDate().plusDays(orario.getGiorniMaxAnticipo()))) {
            return List.of();
        }
        List<Appuntamento> occupati = appuntamenti.findOccupatiMedico(medicoId,
                data.atTime(orario.getApertura()), data.atTime(orario.getChiusura()));

        int durata = prestazione.getDurataMinuti();
        List<SlotDto> liberi = new ArrayList<>();
        for (LocalTime ora = orario.getApertura(); orario.contiene(ora, durata); ora = ora.plusMinutes(orario.getPassoSlotMinuti())) {
            LocalDateTime inizio = data.atTime(ora);
            LocalDateTime fine = inizio.plusMinutes(durata);
            boolean libero = inizio.isAfter(adesso)
                    && occupati.stream().noneMatch(app -> app.siSovrapponeA(inizio, fine));
            if (libero) {
                liberi.add(new SlotDto(inizio, fine));
            }
        }
        return liberi;
    }

    Prestazione trovaPrestazione(Long id) {
        return prestazioni.findById(id).orElseThrow(() -> new ResourceNotFoundException("Prestazione", id));
    }

    private Specialita trovaSpecialita(Long id) {
        return specialita.findById(id).orElseThrow(() -> new ResourceNotFoundException("Specialita", id));
    }
}
