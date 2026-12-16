package it.salusmed.clinica.service;

import it.salusmed.clinica.exception.AccessoNegatoException;
import it.salusmed.clinica.model.Appuntamento;
import it.salusmed.clinica.model.Utente;
import org.springframework.stereotype.Component;

@Component
public class PoliticaAccesso {

    public boolean puoVedere(Utente utente, Appuntamento app) {
        return switch (utente.getRuolo()) {
            case ADMIN -> true;
            case PAZIENTE -> utente.getPaziente() != null && utente.getPaziente().getId().equals(app.getPaziente().getId());
            case MEDICO -> utente.getMedico() != null && utente.getMedico().getId().equals(app.getMedico().getId());
        };
    }

    public void verifica(Utente utente, Appuntamento app) {
        if (!puoVedere(utente, app)) {
            throw new AccessoNegatoException("la risorsa non appartiene all'utente " + utente.getUsername());
        }
    }
}
