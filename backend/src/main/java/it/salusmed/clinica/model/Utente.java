package it.salusmed.clinica.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "utente")
public class Utente implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Ruolo ruolo;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "paziente_id", unique = true)
    private Paziente paziente;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "medico_id", unique = true)
    private Medico medico;

    @Column(nullable = false)
    private boolean attivo = true;

    protected Utente() { }

    public Utente(String username, String passwordHash, Ruolo ruolo) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.ruolo = ruolo;
    }
    public static Utente perPaziente(String username, String hash, Paziente paziente) {
        Utente utente = new Utente(username, hash, Ruolo.PAZIENTE);
        utente.paziente = paziente;
        return utente;
    }

    public static Utente perMedico(String username, String hash, Medico medico) {
        Utente utente = new Utente(username, hash, Ruolo.MEDICO);
        utente.medico = medico;
        return utente;
    }

    public String getNomeCompleto() {
        if (paziente != null) {
            return paziente.getNomeCompleto();
        }
        if (medico != null) {
            return medico.getNomeVisualizzato();
        }
        return "Amministrazione";
    }

    public boolean is(Ruolo richiesto) {
        return ruolo == richiesto;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + ruolo.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return attivo;
    }

    public Long getId() {
        return id;
    }

    public Ruolo getRuolo() {
        return ruolo;
    }

    public Paziente getPaziente() {
        return paziente;
    }

    public Medico getMedico() {
        return medico;
    }
}
