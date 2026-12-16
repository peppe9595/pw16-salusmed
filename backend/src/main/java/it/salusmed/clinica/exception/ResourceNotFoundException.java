package it.salusmed.clinica.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String risorsa, Object id) {
        super(risorsa + " con id " + id + " non trovato");
    }
}
