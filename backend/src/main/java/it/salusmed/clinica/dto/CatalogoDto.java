package it.salusmed.clinica.dto;

import it.salusmed.clinica.model.Medico;
import it.salusmed.clinica.model.Paziente;
import it.salusmed.clinica.model.Prestazione;
import it.salusmed.clinica.model.Specialita;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class CatalogoDto {

    private CatalogoDto() { }

    public static class SpecialitaDto {

        private final Long id;
        private final String nome;
        private final String descrizione;

        public SpecialitaDto(Long id, String nome, String descrizione) {
            this.id = id;
            this.nome = nome;
            this.descrizione = descrizione;
        }

        public static SpecialitaDto from(Specialita spec) {
            return new SpecialitaDto(spec.getId(), spec.getNome(), spec.getDescrizione());
        }

        public Long getId() {
            return id;
        }

        public String getNome() {
            return nome;
        }

        public String getDescrizione() {
            return descrizione;
        }
    }

    public static class PrestazioneDto {

        private final Long id;
        private final String nome;
        private final String descrizione;
        private final int durataMinuti;
        private final BigDecimal prezzo;
        private final boolean attiva;
        private final Long specialitaId;
        private final String specialitaNome;

        public PrestazioneDto(Long id, String nome, String descrizione, int durataMinuti,
                              BigDecimal prezzo, boolean attiva, Long specialitaId, String specialitaNome) {
            this.id = id;
            this.nome = nome;
            this.descrizione = descrizione;
            this.durataMinuti = durataMinuti;
            this.prezzo = prezzo;
            this.attiva = attiva;
            this.specialitaId = specialitaId;
            this.specialitaNome = specialitaNome;
        }

        public static PrestazioneDto from(Prestazione prest) {
            return new PrestazioneDto(prest.getId(),
                    prest.getNome(),
                    prest.getDescrizione(),
                    prest.getDurataMinuti(),
                    prest.getPrezzo(),
                    prest.isAttiva(),
                    prest.getSpecialita().getId(),
                    prest.getSpecialita().getNome());
        }

        public Long getId() {
            return id;
        }

        public String getNome() {
            return nome;
        }

        public String getDescrizione() {
            return descrizione;
        }

        public int getDurataMinuti() {
            return durataMinuti;
        }

        public BigDecimal getPrezzo() {
            return prezzo;
        }

        public boolean isAttiva() {
            return attiva;
        }

        public Long getSpecialitaId() {
            return specialitaId;
        }

        public String getSpecialitaNome() {
            return specialitaNome;
        }
    }

    public static class PrestazioneRequest {

        @NotBlank
        @Size(max = 120)
        private String nome;

        @Size(max = 500)
        private String descrizione;

        @NotNull
        @Min(10)
        @Max(240)
        private Integer durataMinuti;

        @NotNull
        @DecimalMin("0.0")
        private BigDecimal prezzo;

        @NotNull
        private Long specialitaId;

        private Boolean attiva;

        public PrestazioneRequest() { }

        public PrestazioneRequest(String nome, String descrizione, Integer durataMinuti,
                                  BigDecimal prezzo, Long specialitaId, Boolean attiva) {
            this.nome = nome;
            this.descrizione = descrizione;
            this.durataMinuti = durataMinuti;
            this.prezzo = prezzo;
            this.specialitaId = specialitaId;
            this.attiva = attiva;
        }

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        public String getDescrizione() {
            return descrizione;
        }

        public void setDescrizione(String descrizione) {
            this.descrizione = descrizione;
        }

        public Integer getDurataMinuti() {
            return durataMinuti;
        }

        public void setDurataMinuti(Integer durataMinuti) {
            this.durataMinuti = durataMinuti;
        }

        public BigDecimal getPrezzo() {
            return prezzo;
        }

        public void setPrezzo(BigDecimal prezzo) {
            this.prezzo = prezzo;
        }

        public Long getSpecialitaId() {
            return specialitaId;
        }

        public void setSpecialitaId(Long specialitaId) {
            this.specialitaId = specialitaId;
        }

        public Boolean getAttiva() {
            return attiva;
        }

        public void setAttiva(Boolean attiva) {
            this.attiva = attiva;
        }
    }

    public static class MedicoDto {

        private final Long id;
        private final String nome;
        private final String cognome;
        private final String nomeVisualizzato;
        private final String email;
        private final String numeroAlbo;
        private final String biografia;
        private final Long specialitaId;
        private final String specialitaNome;

        public MedicoDto(Long id, String nome, String cognome, String nomeVisualizzato, String email,
                         String numeroAlbo, String biografia, Long specialitaId, String specialitaNome) {
            this.id = id;
            this.nome = nome;
            this.cognome = cognome;
            this.nomeVisualizzato = nomeVisualizzato;
            this.email = email;
            this.numeroAlbo = numeroAlbo;
            this.biografia = biografia;
            this.specialitaId = specialitaId;
            this.specialitaNome = specialitaNome;
        }

        public static MedicoDto from(Medico medico) {
            return new MedicoDto(medico.getId(),
                    medico.getNome(), medico.getCognome(),
                    medico.getNomeVisualizzato(),
                    medico.getEmail(),
                    medico.getNumeroAlbo(),
                    medico.getBiografia(),
                    medico.getSpecialita().getId(),
                    medico.getSpecialita().getNome());
        }

        public Long getId() {
            return id;
        }

        public String getNome() {
            return nome;
        }

        public String getCognome() {
            return cognome;
        }

        public String getNomeVisualizzato() {
            return nomeVisualizzato;
        }

        public String getEmail() {
            return email;
        }

        public String getNumeroAlbo() {
            return numeroAlbo;
        }

        public String getBiografia() {
            return biografia;
        }

        public Long getSpecialitaId() {
            return specialitaId;
        }

        public String getSpecialitaNome() {
            return specialitaNome;
        }
    }

    public static class PazienteDto {

        private final Long id;
        private final String nome;
        private final String cognome;
        private final String codiceFiscale;
        private final String email;
        private final String telefono;
        private final LocalDate dataNascita;
        private final Integer eta;

        public PazienteDto(Long id, String nome, String cognome, String codiceFiscale, String email,
                           String telefono, LocalDate dataNascita, Integer eta) {
            this.id = id;
            this.nome = nome;
            this.cognome = cognome;
            this.codiceFiscale = codiceFiscale;
            this.email = email;
            this.telefono = telefono;
            this.dataNascita = dataNascita;
            this.eta = eta;
        }

        public static PazienteDto from(Paziente paziente) {
            return new PazienteDto(paziente.getId(),
                    paziente.getNome(),
                    paziente.getCognome(),
                    paziente.getCodiceFiscale(),
                    paziente.getEmail(),
                    paziente.getTelefono(),
                    paziente.getDataNascita(),
                    paziente.getEta());
        }

        public Long getId() {
            return id;
        }

        public String getNome() {
            return nome;
        }

        public String getCognome() {
            return cognome;
        }

        public String getCodiceFiscale() {
            return codiceFiscale;
        }

        public String getEmail() {
            return email;
        }

        public String getTelefono() {
            return telefono;
        }

        public LocalDate getDataNascita() {
            return dataNascita;
        }

        public Integer getEta() {
            return eta;
        }
    }

    public static class SlotDto {

        private final LocalDateTime inizio;
        private final LocalDateTime fine;

        public SlotDto(LocalDateTime inizio, LocalDateTime fine) {
            this.inizio = inizio;
            this.fine = fine;
        }

        public LocalDateTime getInizio() {
            return inizio;
        }

        public LocalDateTime getFine() {
            return fine;
        }
    }
}
