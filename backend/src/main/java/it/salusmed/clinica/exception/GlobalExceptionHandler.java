package it.salusmed.clinica.exception;

import it.salusmed.clinica.dto.ErrorResponse;
import it.salusmed.clinica.security.ProtezioneLogin;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, null);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> business(BusinessException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), req, null);
    }

    @ExceptionHandler({AccessoNegatoException.class, AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> forbidden(RuntimeException ex, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "Accesso negato: " + ex.getMessage(), req, null);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> badCredentials(BadCredentialsException ex, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, "Credenziali non valide", req, null);
    }

    @ExceptionHandler(ProtezioneLogin.LoginBloccatoException.class)
    public ResponseEntity<ErrorResponse> loginBloccato(ProtezioneLogin.LoginBloccatoException ex,
                                                       HttpServletRequest req) {
        HttpStatus stato = HttpStatus.TOO_MANY_REQUESTS;
        return ResponseEntity.status(stato)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(Math.max(1, ex.getAttesa().toSeconds())))
                .body(ErrorResponse.of(stato.value(), stato.getReasonPhrase(), ex.getMessage(), req.getRequestURI(), null));
    }

    @ExceptionHandler(ValidazioneException.class)
    public ResponseEntity<ErrorResponse> validazioneApplicativa(ValidazioneException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Dati non validi", req, Map.of(ex.getCampo(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> campi = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            campi.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        return build(HttpStatus.BAD_REQUEST, "Dati non validi", req, campi);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> badRequest(RuntimeException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req, null);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String msg, HttpServletRequest req,
                                                Map<String, String> campi) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.value(), status.getReasonPhrase(), msg, req.getRequestURI(), campi));
    }
}
