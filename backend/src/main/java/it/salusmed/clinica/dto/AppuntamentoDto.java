package it.salusmed.clinica.dto;

import it.salusmed.clinica.model.Appuntamento;
import it.salusmed.clinica.model.StatoAppuntamento;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

public class AppuntamentoDto {

    private final Long id;
    private final LocalDateTime dataOraInizio;
    private final LocalDateTime dataOraFine;
    private final StatoAppuntamento stato;
    private final Set<StatoAppuntamento> transizioniAmmesse;
    private final BigDecimal importo;
    private final String note;
    private final String motivoAnnullamento;
    private final Long pazienteId;
    private final String pazienteNome;
    private final String pazienteCodiceFiscale;
    private final Long medicoId;
    private final String medicoNome;
    private final Long prestazioneId;
    private final String prestazioneNome;
    private final String specialitaNome;
    private final Long refertoId;

    public AppuntamentoDto(Long id, LocalDateTime dataOraInizio, LocalDateTime dataOraFine,
                           StatoAppuntamento stato, Set<StatoAppuntamento> transizioniAmmesse,
                           BigDecimal importo, String note, String motivoAnnullamento,
                           Long pazienteId, String pazienteNome, String pazienteCodiceFiscale,
                           Long medicoId, String medicoNome,
                           Long prestazioneId, String prestazioneNome, String specialitaNome,
                           Long refertoId) {
        this.id = id;
        this.dataOraInizio = dataOraInizio;
        this.dataOraFine = dataOraFine;
        this.stato = stato;
        this.transizioniAmmesse = transizioniAmmesse;
        this.importo = importo;
        this.note = note;
        this.motivoAnnullamento = motivoAnnullamento;
        this.pazienteId = pazienteId;
        this.pazienteNome = pazienteNome;
        this.pazienteCodiceFiscale = pazienteCodiceFiscale;
        this.medicoId = medicoId;
        this.medicoNome = medicoNome;
        this.prestazioneId = prestazioneId;
        this.prestazioneNome = prestazioneNome;
        this.specialitaNome = specialitaNome;
        this.refertoId = refertoId;
    }

    public static AppuntamentoDto from(Appuntamento app) {
        return new AppuntamentoDto(
               app.getId(),
               app.getDataOraInizio(),
               app.getDataOraFine(),
               app.getStato(),
               app.getStato().transizioniAmmesse(),
               app.getImporto(),
               app.getNote(),
               app.getMotivoAnnullamento(),
               app.getPaziente().getId(),
               app.getPaziente().getNomeCompleto(),
               app.getPaziente().getCodiceFiscale(),
               app.getMedico().getId(),
               app.getMedico().getNomeVisualizzato(),
               app.getPrestazione().getId(),
               app.getPrestazione().getNome(),
               app.getPrestazione().getSpecialita().getNome(),
               app.haReferto() ? app.getReferto().getId() : null);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDataOraInizio() {
        return dataOraInizio;
    }

    public LocalDateTime getDataOraFine() {
        return dataOraFine;
    }

    public StatoAppuntamento getStato() {
        return stato;
    }

    public Set<StatoAppuntamento> getTransizioniAmmesse() {
        return transizioniAmmesse;
    }

    public BigDecimal getImporto() {
        return importo;
    }

    public String getNote() {
        return note;
    }

    public String getMotivoAnnullamento() {
        return motivoAnnullamento;
    }

    public Long getPazienteId() {
        return pazienteId;
    }

    public String getPazienteNome() {
        return pazienteNome;
    }

    public String getPazienteCodiceFiscale() {
        return pazienteCodiceFiscale;
    }

    public Long getMedicoId() {
        return medicoId;
    }

    public String getMedicoNome() {
        return medicoNome;
    }

    public Long getPrestazioneId() {
        return prestazioneId;
    }

    public String getPrestazioneNome() {
        return prestazioneNome;
    }

    public String getSpecialitaNome() {
        return specialitaNome;
    }

    public Long getRefertoId() {
        return refertoId;
    }

    public static class PrenotazioneRequest {

        @NotNull
        private Long medicoId;

        @NotNull
        private Long prestazioneId;

        @NotNull
        @Future
        private LocalDateTime dataOraInizio;

        private Long pazienteId;

        @Size(max = 500)
        private String note;

        public PrenotazioneRequest() { }

        public PrenotazioneRequest(Long medicoId, Long prestazioneId, LocalDateTime dataOraInizio,
                                   Long pazienteId, String note) {
            this.medicoId = medicoId;
            this.prestazioneId = prestazioneId;
            this.dataOraInizio = dataOraInizio;
            this.pazienteId = pazienteId;
            this.note = note;
        }

        public Long getMedicoId() {
            return medicoId;
        }

        public void setMedicoId(Long medicoId) {
            this.medicoId = medicoId;
        }

        public Long getPrestazioneId() {
            return prestazioneId;
        }

        public void setPrestazioneId(Long prestazioneId) {
            this.prestazioneId = prestazioneId;
        }

        public LocalDateTime getDataOraInizio() {
            return dataOraInizio;
        }

        public void setDataOraInizio(LocalDateTime dataOraInizio) {
            this.dataOraInizio = dataOraInizio;
        }

        public Long getPazienteId() {
            return pazienteId;
        }

        public void setPazienteId(Long pazienteId) {
            this.pazienteId = pazienteId;
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }
    }

    public static class CambioStatoRequest {

        @NotNull
        private StatoAppuntamento stato;

        @Size(max = 300)
        private String motivo;

        public CambioStatoRequest() { }

        public CambioStatoRequest(StatoAppuntamento stato, String motivo) {
            this.stato = stato;
            this.motivo = motivo;
        }

        public StatoAppuntamento getStato() {
            return stato;
        }

        public void setStato(StatoAppuntamento stato) {
            this.stato = stato;
        }

        public String getMotivo() {
            return motivo;
        }

        public void setMotivo(String motivo) {
            this.motivo = motivo;
        }
    }
}
