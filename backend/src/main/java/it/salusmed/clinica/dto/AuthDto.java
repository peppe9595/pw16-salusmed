package it.salusmed.clinica.dto;

import it.salusmed.clinica.model.Ruolo;
import it.salusmed.clinica.model.Utente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class AuthDto {

    private AuthDto() { }

    public static class LoginRequest {

        @NotBlank
        private String username;

        @NotBlank
        private String password;

        public LoginRequest() { }

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        @Override
        public String toString() {
            return "LoginRequest[username=" + username + ", password=***]";
        }
    }

    public static class LoginResponse {

        private final String token;
        private final String tipo;
        private final long scadeTraSecondi;
        private final ProfiloUtente utente;

        public LoginResponse(String token, String tipo, long scadeTraSecondi, ProfiloUtente utente) {
            this.token = token;
            this.tipo = tipo;
            this.scadeTraSecondi = scadeTraSecondi;
            this.utente = utente;
        }

        public String getToken() {
            return token;
        }

        public String getTipo() {
            return tipo;
        }

        public long getScadeTraSecondi() {
            return scadeTraSecondi;
        }

        public ProfiloUtente getUtente() {
            return utente;
        }
    }

    public static class ProfiloUtente {

        private final Long id;
        private final String username;
        private final Ruolo ruolo;
        private final String nomeCompleto;
        private final Long pazienteId;
        private final Long medicoId;

        public ProfiloUtente(Long id, String username, Ruolo ruolo, String nomeCompleto,
                             Long pazienteId, Long medicoId) {
            this.id = id;
            this.username = username;
            this.ruolo = ruolo;
            this.nomeCompleto = nomeCompleto;
            this.pazienteId = pazienteId;
            this.medicoId = medicoId;
        }

        public static ProfiloUtente from(Utente utente) {
            return new ProfiloUtente(utente.getId(),
                    utente.getUsername(), utente.getRuolo(),
                    utente.getNomeCompleto(),
                    utente.getPaziente() != null ? utente.getPaziente().getId() : null,
                    utente.getMedico() != null ? utente.getMedico().getId() : null);
        }

        public Long getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public Ruolo getRuolo() {
            return ruolo;
        }

        public String getNomeCompleto() {
            return nomeCompleto;
        }

        public Long getPazienteId() {
            return pazienteId;
        }

        public Long getMedicoId() {
            return medicoId;
        }
    }

    public static class RegistrazioneRequest {

        @NotBlank
        @Size(min = 4, max = 50)
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$")
        private String username;

        @NotBlank
        private String password;

        @NotBlank
        @Size(max = 60)
        private String nome;

        @NotBlank
        @Size(max = 60)
        private String cognome;

        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{6}[0-9LMNPQRSTUVlmnpqrstuv]{2}[A-Za-z][0-9LMNPQRSTUVlmnpqrstuv]{2}[A-Za-z][0-9LMNPQRSTUVlmnpqrstuv]{3}[A-Za-z]$")
        private String codiceFiscale;

        @NotBlank
        @Email
        private String email;

        @Size(max = 20)
        private String telefono;

        @Past
        private LocalDate dataNascita;

        public RegistrazioneRequest() { }

        public RegistrazioneRequest(String username, String password, String nome, String cognome,
                                    String codiceFiscale, String email, String telefono,
                                    LocalDate dataNascita) {
            this.username = username;
            this.password = password;
            this.nome = nome;
            this.cognome = cognome;
            this.codiceFiscale = codiceFiscale;
            this.email = email;
            this.telefono = telefono;
            this.dataNascita = dataNascita;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        public String getCognome() {
            return cognome;
        }

        public void setCognome(String cognome) {
            this.cognome = cognome;
        }

        public String getCodiceFiscale() {
            return codiceFiscale;
        }

        public void setCodiceFiscale(String codiceFiscale) {
            this.codiceFiscale = codiceFiscale;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getTelefono() {
            return telefono;
        }

        public void setTelefono(String telefono) {
            this.telefono = telefono;
        }

        public LocalDate getDataNascita() {
            return dataNascita;
        }

        public void setDataNascita(LocalDate dataNascita) {
            this.dataNascita = dataNascita;
        }

        @Override
        public String toString() {
            return "RegistrazioneRequest[username=" + username + ", password=***]";
        }
    }
}
