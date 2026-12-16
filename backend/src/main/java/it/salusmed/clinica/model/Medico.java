package it.salusmed.clinica.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "medico")
public class Medico extends Persona {

    @Column(name = "numero_albo", nullable = false, unique = true, length = 20)
    private String numeroAlbo;

    @Column(length = 500)
    private String biografia;

    @ManyToOne(optional = false)
    @JoinColumn(name = "specialita_id")
    private Specialita specialita;

    protected Medico() { }

    public Medico(String nome, String cognome, String email, String telefono,
                  String numeroAlbo, Specialita specialita, String biografia) {
        super(nome, cognome, email, telefono);
        this.numeroAlbo = numeroAlbo;
        this.specialita = specialita;
        this.biografia = biografia;
    }

    @Override
    public String getNomeVisualizzato() {
        return "Dott. " + getNomeCompleto();
    }

    public boolean puoErogare(Prestazione prestazione) {
        return specialita.getId().equals(prestazione.getSpecialita().getId());
    }

    public String getNumeroAlbo() {
        return numeroAlbo;
    }

    public void setNumeroAlbo(String numeroAlbo) {
        this.numeroAlbo = numeroAlbo;
    }

    public String getBiografia() {
        return biografia;
    }

    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }

    public Specialita getSpecialita() {
        return specialita;
    }

    public void setSpecialita(Specialita specialita) {
        this.specialita = specialita;
    }
}
