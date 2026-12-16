package it.salusmed.clinica.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.Period;

@Entity
@Table(name = "paziente")
public class Paziente extends Persona {

    @Column(name = "codice_fiscale", nullable = false, unique = true, length = 16)
    private String codiceFiscale;

    @Column(name = "data_nascita")
    private LocalDate dataNascita;

    protected Paziente() { }

    public Paziente(String nome, String cognome, String email, String telefono,
                    String codiceFiscale, LocalDate dataNascita) {
        super(nome, cognome, email, telefono);
        this.codiceFiscale = codiceFiscale.toUpperCase();
        this.dataNascita = dataNascita;
    }

    @Override
    public String getNomeVisualizzato() {
        return getCognome() + " " + getNome();
    }

    public Integer getEta() {
        return dataNascita == null ? null : Period.between(dataNascita, LocalDate.now()).getYears();
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public void setCodiceFiscale(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public void setDataNascita(LocalDate dataNascita) {
        this.dataNascita = dataNascita;
    }
}
