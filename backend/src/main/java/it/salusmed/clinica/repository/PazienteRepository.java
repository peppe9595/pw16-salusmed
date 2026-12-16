package it.salusmed.clinica.repository;

import it.salusmed.clinica.model.Paziente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PazienteRepository extends JpaRepository<Paziente, Long> {
    boolean existsByCodiceFiscale(String codiceFiscale);
    boolean existsByEmail(String email);
    List<Paziente> findAllByOrderByCognomeAscNomeAsc();
}
