package it.salusmed.clinica.exception;

public class ValidazioneException extends RuntimeException {
    private final String campo;

    public ValidazioneException(String campo, String message) {
        super(message);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
