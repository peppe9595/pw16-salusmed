package it.salusmed.clinica.exception;

public class AccessoNegatoException extends RuntimeException {
    public AccessoNegatoException(String message) {
        super(message);
    }
}
