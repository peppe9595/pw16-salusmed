package it.salusmed.clinica.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DashboardDto {

    private final LocalDate da;
    private final LocalDate al;
    private final Statistiche statistiche;
    private final List<Voce> ricaviMensili;
    private final List<Voce> ricaviPerSpecialita;
    private final List<Voce> prestazioniPiuRichieste;
    private final List<Voce> appuntamentiPerStato;
    private final List<Voce> saturazioneMedici;

    public DashboardDto(LocalDate da, LocalDate al, Statistiche statistiche,
                        List<Voce> ricaviMensili,
                        List<Voce> ricaviPerSpecialita,
                        List<Voce> prestazioniPiuRichieste,
                        List<Voce> appuntamentiPerStato,
                        List<Voce> saturazioneMedici) {
        this.da = da;
        this.al = al;
        this.statistiche = statistiche;
        this.ricaviMensili = ricaviMensili;
        this.ricaviPerSpecialita = ricaviPerSpecialita;
        this.prestazioniPiuRichieste = prestazioniPiuRichieste;
        this.appuntamentiPerStato = appuntamentiPerStato;
        this.saturazioneMedici = saturazioneMedici;
    }

    public LocalDate getDa() {
        return da;
    }

    @JsonProperty("a")
    public LocalDate getAl() {
        return al;
    }

    public Statistiche getStatistiche() {
        return statistiche;
    }

    public List<Voce> getRicaviMensili() {
        return ricaviMensili;
    }

    public List<Voce> getRicaviPerSpecialita() {
        return ricaviPerSpecialita;
    }

    public List<Voce> getPrestazioniPiuRichieste() {
        return prestazioniPiuRichieste;
    }

    public List<Voce> getAppuntamentiPerStato() {
        return appuntamentiPerStato;
    }

    public List<Voce> getSaturazioneMedici() {
        return saturazioneMedici;
    }

    public static class Statistiche {

        private final long appuntamentiTotali;
        private final long visiteCompletate;
        private final long appuntamentiAnnullati;
        private final double tassoAnnullamento;
        private final BigDecimal ricavi;
        private final BigDecimal ricavoMedio;
        private final BigDecimal ricaviPrevisti;
        private final long pazientiServiti;

        public Statistiche(long appuntamentiTotali, long visiteCompletate, long appuntamentiAnnullati,
                   double tassoAnnullamento, BigDecimal ricavi, BigDecimal ricavoMedio,
                   BigDecimal ricaviPrevisti, long pazientiServiti) {
            this.appuntamentiTotali = appuntamentiTotali;
            this.visiteCompletate = visiteCompletate;
            this.appuntamentiAnnullati = appuntamentiAnnullati;
            this.tassoAnnullamento = tassoAnnullamento;
            this.ricavi = ricavi;
            this.ricavoMedio = ricavoMedio;
            this.ricaviPrevisti = ricaviPrevisti;
            this.pazientiServiti = pazientiServiti;
        }

        public long getAppuntamentiTotali() {
            return appuntamentiTotali;
        }

        public long getVisiteCompletate() {
            return visiteCompletate;
        }

        public long getAppuntamentiAnnullati() {
            return appuntamentiAnnullati;
        }

        public double getTassoAnnullamento() {
            return tassoAnnullamento;
        }

        public BigDecimal getRicavi() {
            return ricavi;
        }

        public BigDecimal getRicavoMedio() {
            return ricavoMedio;
        }

        public BigDecimal getRicaviPrevisti() {
            return ricaviPrevisti;
        }

        public long getPazientiServiti() {
            return pazientiServiti;
        }
    }

    public static class Voce {

        private final String etichetta;
        private final BigDecimal valore;
        private final long conteggio;

        public Voce(String etichetta, BigDecimal valore, long conteggio) {
            this.etichetta = etichetta;
            this.valore = valore;
            this.conteggio = conteggio;
        }

        public String getEtichetta() {
            return etichetta;
        }

        public BigDecimal getValore() {
            return valore;
        }

        public long getConteggio() {
            return conteggio;
        }
    }
}
