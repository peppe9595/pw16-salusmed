package it.salusmed.clinica.model;

import it.salusmed.clinica.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "referto")
public class Referto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codice;

    @OneToOne(optional = false)
    @JoinColumn(name = "appuntamento_id", unique = true)
    private Appuntamento appuntamento;

    @Column(nullable = false, length = 4000)
    private String diagnosi;

    @Column(length = 4000)
    private String terapia;

    @Column(length = 1000)
    private String note;

    @Column(name = "data_emissione", nullable = false)
    private LocalDateTime dataEmissione = LocalDateTime.now();

    protected Referto() { }

    public Referto(Appuntamento appuntamento, String codice, String diagnosi, String terapia, String note) {
        if (appuntamento.getStato() != StatoAppuntamento.COMPLETATO) {
            throw new BusinessException("Il referto puo' essere emesso solo per visite completate");
        }
        if (appuntamento.haReferto()) {
            throw new BusinessException("Per questa visita e' gia' stato emesso un referto");
        }
        this.appuntamento = appuntamento;
        this.codice = codice;
        this.diagnosi = diagnosi;
        this.terapia = terapia;
        this.note = note;
        appuntamento.setReferto(this);
    }

    public Long getId() {
        return id;
    }

    public String getCodice() {
        return codice;
    }

    public Appuntamento getAppuntamento() {
        return appuntamento;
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

    public LocalDateTime getDataEmissione() {
        return dataEmissione;
    }
}
