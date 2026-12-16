package it.salusmed.clinica.model;

import it.salusmed.clinica.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "appuntamento", indexes = {
        @Index(name = "idx_app_medico_inizio", columnList = "medico_id, data_ora_inizio"),
        @Index(name = "idx_app_paziente", columnList = "paziente_id")
})
public class Appuntamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paziente_id")
    private Paziente paziente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "medico_id")
    private Medico medico;

    @ManyToOne(optional = false)
    @JoinColumn(name = "prestazione_id")
    private Prestazione prestazione;

    @Column(name = "data_ora_inizio", nullable = false)
    private LocalDateTime dataOraInizio;

    @Column(name = "data_ora_fine", nullable = false)
    private LocalDateTime dataOraFine;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatoAppuntamento stato = StatoAppuntamento.PRENOTATO;

    @Column(name = "importo", nullable = false, precision = 8, scale = 2)
    private BigDecimal importo;

    @Column(length = 500)
    private String note;

    @Column(name = "motivo_annullamento", length = 300)
    private String motivoAnnullamento;

    @Column(name = "creato_il", nullable = false)
    private LocalDateTime creatoIl = LocalDateTime.now();

    @OneToOne(mappedBy = "appuntamento", fetch = FetchType.LAZY)
    private Referto referto;

    protected Appuntamento() { }

    public Appuntamento(Paziente paziente, Medico medico, Prestazione prestazione,
                        LocalDateTime dataOraInizio, String note) {
        if (!medico.puoErogare(prestazione)) {
            throw new BusinessException("Il medico " + medico.getNomeVisualizzato()
                    + " non eroga la prestazione '" + prestazione.getNome() + "'");
        }
        this.paziente = paziente;
        this.medico = medico;
        this.prestazione = prestazione;
        this.dataOraInizio = dataOraInizio;
        this.dataOraFine = dataOraInizio.plusMinutes(prestazione.getDurataMinuti());
        this.importo = prestazione.getPrezzo();
        this.note = note;
    }

    public void cambiaStato(StatoAppuntamento nuovo, String motivo) {
        if (!stato.puoTransitareA(nuovo)) {
            throw new BusinessException("Transizione non ammessa: " + stato + " -> " + nuovo);
        }
        if (nuovo == StatoAppuntamento.COMPLETATO && dataOraInizio.isAfter(LocalDateTime.now())) {
            throw new BusinessException("Non e' possibile completare una visita non ancora iniziata");
        }
        if (nuovo == StatoAppuntamento.ANNULLATO) {
            this.motivoAnnullamento = motivo;
        }
        this.stato = nuovo;
    }

    public void conferma() {
        cambiaStato(StatoAppuntamento.CONFERMATO, null);
    }

    public void completa() {
        cambiaStato(StatoAppuntamento.COMPLETATO, null);
    }

    public void annulla(String motivo) {
        cambiaStato(StatoAppuntamento.ANNULLATO, motivo);
    }

    public boolean siSovrapponeA(LocalDateTime inizio, LocalDateTime fine) {
        return stato.occupaAgenda() && dataOraInizio.isBefore(fine) && inizio.isBefore(dataOraFine);
    }

    public boolean haReferto() {
        return referto != null;
    }

    public Long getId() {
        return id;
    }

    public Paziente getPaziente() {
        return paziente;
    }

    public Medico getMedico() {
        return medico;
    }

    public Prestazione getPrestazione() {
        return prestazione;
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

    public BigDecimal getImporto() {
        return importo;
    }

    public String getNote() {
        return note;
    }

    public String getMotivoAnnullamento() {
        return motivoAnnullamento;
    }

    public LocalDateTime getCreatoIl() {
        return creatoIl;
    }

    public Referto getReferto() {
        return referto;
    }

    void setReferto(Referto referto) {
        this.referto = referto;
    }
}
