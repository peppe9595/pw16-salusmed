package it.salusmed.clinica.model;

import java.util.EnumSet;
import java.util.Set;

public enum StatoAppuntamento {
    PRENOTATO,
    CONFERMATO,
    COMPLETATO,
    ANNULLATO;

    public Set<StatoAppuntamento> transizioniAmmesse() {
        return switch (this) {
            case PRENOTATO -> EnumSet.of(CONFERMATO, ANNULLATO);
            case CONFERMATO -> EnumSet.of(COMPLETATO, ANNULLATO);
            case COMPLETATO, ANNULLATO -> EnumSet.noneOf(StatoAppuntamento.class);
        };
    }

    public boolean puoTransitareA(StatoAppuntamento nuovo) {
        return transizioniAmmesse().contains(nuovo);
    }

    public boolean occupaAgenda() {
        return this != ANNULLATO;
    }
}
