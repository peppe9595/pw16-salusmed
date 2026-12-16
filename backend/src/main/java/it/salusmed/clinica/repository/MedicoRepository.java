package it.salusmed.clinica.repository;

import it.salusmed.clinica.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicoRepository extends JpaRepository<Medico, Long> {
    List<Medico> findAllByOrderByCognomeAsc();
    List<Medico> findBySpecialitaIdOrderByCognomeAsc(Long specialitaId);
}
