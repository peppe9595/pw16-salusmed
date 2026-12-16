package it.salusmed.clinica.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@ConfigurationProperties(prefix = "salusmed.agenda")
public class OrarioAmbulatorio {

    private final LocalTime apertura;
    private final LocalTime chiusura;
    private final int passoSlotMinuti;
    private final Set<DayOfWeek> giorniApertura;
    private final int giorniMaxAnticipo;

    public OrarioAmbulatorio(LocalTime apertura, LocalTime chiusura, int passoSlotMinuti,
                             Set<DayOfWeek> giorniApertura, int giorniMaxAnticipo) {
        this.apertura = apertura != null ? apertura : LocalTime.of(9, 0);
        this.chiusura = chiusura != null ? chiusura : LocalTime.of(18, 0);
        this.passoSlotMinuti = passoSlotMinuti > 0 ? passoSlotMinuti : 30;
        this.giorniApertura = giorniApertura != null && !giorniApertura.isEmpty()
                ? Set.copyOf(giorniApertura)
                : Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
        this.giorniMaxAnticipo = giorniMaxAnticipo > 0 ? giorniMaxAnticipo : 90;
    }

    public LocalTime getApertura() {
        return apertura;
    }

    public LocalTime getChiusura() {
        return chiusura;
    }

    public int getPassoSlotMinuti() {
        return passoSlotMinuti;
    }

    public Set<DayOfWeek> getGiorniApertura() {
        return giorniApertura;
    }

    public int getGiorniMaxAnticipo() {
        return giorniMaxAnticipo;
    }

    public boolean isGiornoLavorativo(LocalDate data) {
        return giorniApertura.contains(data.getDayOfWeek());
    }

    public boolean contiene(LocalTime inizio, int durataMinuti) {
        LocalTime fine = inizio.plusMinutes(durataMinuti);
        return !inizio.isBefore(apertura) && !fine.isAfter(chiusura) && fine.isAfter(inizio);
    }
}
