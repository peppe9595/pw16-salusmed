package it.salusmed.clinica.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "prestazione")
public class Prestazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 500)
    private String descrizione;

    @Column(name = "durata_minuti", nullable = false)
    private int durataMinuti;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal prezzo;

    @Column(nullable = false)
    private boolean attiva = true;

    @ManyToOne(optional = false)
    @JoinColumn(name = "specialita_id")
    private Specialita specialita;

    protected Prestazione() { }

    public Prestazione(String nome, String descrizione, int durataMinuti, BigDecimal prezzo, Specialita specialita) {
        this.nome = nome;
        this.descrizione = descrizione;
        this.durataMinuti = durataMinuti;
        this.prezzo = prezzo;
        this.specialita = specialita;
    }

    public Long getId() {
        return id;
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

    public int getDurataMinuti() {
        return durataMinuti;
    }

    public void setDurataMinuti(int durataMinuti) {
        this.durataMinuti = durataMinuti;
    }

    public BigDecimal getPrezzo() {
        return prezzo;
    }

    public void setPrezzo(BigDecimal prezzo) {
        this.prezzo = prezzo;
    }

    public boolean isAttiva() {
        return attiva;
    }

    public void setAttiva(boolean attiva) {
        this.attiva = attiva;
    }

    public Specialita getSpecialita() {
        return specialita;
    }

    public void setSpecialita(Specialita specialita) {
        this.specialita = specialita;
    }
}
