package it.salusmed.clinica.security;

import it.salusmed.clinica.repository.UtenteRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String PREFISSO = "Bearer ";

    private final JwtService jwtService;
    private final UtenteRepository utenti;

    public JwtAuthFilter(JwtService jwtService, UtenteRepository utenti) {
        this.jwtService = jwtService;
        this.utenti = utenti;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFISSO)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            jwtService.estraiUsername(header.substring(PREFISSO.length()))
                    .flatMap(utenti::findByUsername)
                    .filter(utente -> utente.isEnabled())
                    .ifPresent(utente -> {
                        var auth = new UsernamePasswordAuthenticationToken(utente, null, utente.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    });
        }
        chain.doFilter(request, response);
    }
}
