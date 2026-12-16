package it.salusmed.clinica.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import it.salusmed.clinica.model.Utente;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;


@Service
public class JwtService {

    private final SecretKey chiave;
    private final long durataSecondi;

    public JwtService(@Value("${salusmed.jwt.secret}") String secretBase64,
                      @Value("${salusmed.jwt.durata-secondi:28800}") long durataSecondi) {
        this.chiave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64));
        this.durataSecondi = durataSecondi;
    }

    public String generaToken(Utente utente) {
        Instant ora = Instant.now();
        return Jwts.builder()
                .subject(utente.getUsername())
                .claim("ruolo", utente.getRuolo().name())
                .claim("nome", utente.getNomeCompleto())
                .issuer("salusmed-api")
                .issuedAt(Date.from(ora))
                .expiration(Date.from(ora.plusSeconds(durataSecondi)))
                .signWith(chiave)
                .compact();
    }

    public Optional<String> estraiUsername(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(chiave).build()
                    .parseSignedClaims(token).getPayload();
            return Optional.ofNullable(claims.getSubject());
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public long getDurataSecondi() {
        return durataSecondi;
    }
}
