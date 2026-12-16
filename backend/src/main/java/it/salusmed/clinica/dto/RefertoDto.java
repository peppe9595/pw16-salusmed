package it.salusmed.clinica.dto;

import it.salusmed.clinica.model.Appuntamento;
import it.salusmed.clinica.model.Referto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class RefertoDto {

    private final Long id;
    private final String codice;
    private final LocalDateTime dataEmissione;
    private final String diagnosi;
    private final String terapia;
    private final String note;
    private final Long appuntamentoId;
    private final LocalDateTime dataVisita;
    private final String pazienteNome;
    private final String pazienteCodiceFiscale;
    private final String medicoNome;
    private final String prestazioneNome;
    private final String specialitaNome;

    public RefertoDto(Long id, String codice, LocalDateTime dataEmissione, String diagnosi,
                      String terapia, String note, Long appuntamentoId, LocalDateTime dataVisita,
                      String pazienteNome, String pazienteCodiceFiscale, String medicoNome,
                      String prestazioneNome, String specialitaNome) {
        this.id = id;
        this.codice = codice;
        this.dataEmissione = dataEmissione;
        this.diagnosi = diagnosi;
        this.terapia = terapia;
        this.note = note;
        this.appuntamentoId = appuntamentoId;
        this.dataVisita = dataVisita;
        this.pazienteNome = pazienteNome;
        this.pazienteCodiceFiscale = pazienteCodiceFiscale;
        this.medicoNome = medicoNome;
        this.prestazioneNome = prestazioneNome;
        this.specialitaNome = specialitaNome;
    }

    public static RefertoDto from(Referto referto) {
        Appuntamento app = referto.getAppuntamento();
        return new RefertoDto(referto.getId(),
                referto.getCodice(),
                referto.getDataEmissione(),
                referto.getDiagnosi(),
                referto.getTerapia(),
                referto.getNote(),
                app.getId(),
                app.getDataOraInizio(),
                app.getPaziente().getNomeCompleto(),
                app.getPaziente().getCodiceFiscale(),
                app.getMedico().getNomeVisualizzato(),
                app.getPrestazione().getNome(),
                app.getPrestazione().getSpecialita().getNome());
    }

    public Long getId() {
        return id;
    }

    public String getCodice() {
        return codice;
    }

    public LocalDateTime getDataEmissione() {
        return dataEmissione;
    }

    public String getDiagnosi() {
        return diagnosi;
    }

    public String getTerapia() {
        return terapia;
    }

    public String getNote() {
        return note;
    }

    public Long getAppuntamentoId() {
        return appuntamentoId;
    }

    public LocalDateTime getDataVisita() {
        return dataVisita;
    }

    public String getPazienteNome() {
        return pazienteNome;
    }

    public String getPazienteCodiceFiscale() {
        return pazienteCodiceFiscale;
    }

    public String getMedicoNome() {
        return medicoNome;
    }

    public String getPrestazioneNome() {
        return prestazioneNome;
    }

    public String getSpecialitaNome() {
        return specialitaNome;
    }

    public static class RefertoRequest {

        @NotNull
        private Long appuntamentoId;

        @NotBlank
        @Size(max = 4000)
        private String diagnosi;

        @Size(max = 4000)
        private String terapia;

        @Size(max = 1000)
        private String note;

        public RefertoRequest() { }

        public RefertoRequest(Long appuntamentoId, String diagnosi, String terapia, String note) {
            this.appuntamentoId = appuntamentoId;
            this.diagnosi = diagnosi;
            this.terapia = terapia;
            this.note = note;
        }

        public Long getAppuntamentoId() {
            return appuntamentoId;
        }

        public void setAppuntamentoId(Long appuntamentoId) {
            this.appuntamentoId = appuntamentoId;
        }

        public String getDiagnosi() {
            return diagnosi;
        }

        public void setDiagnosi(String diagnosi) {
            this.diagnosi = diagnosi;
        }

        public String getTerapia() {
            return terapia;
        }

        public void setTerapia(String terapia) {
            this.terapia = terapia;
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }
    }
}
