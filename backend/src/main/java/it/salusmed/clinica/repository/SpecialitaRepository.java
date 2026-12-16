package it.salusmed.clinica.repository;

import it.salusmed.clinica.model.Specialita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpecialitaRepository extends JpaRepository<Specialita, Long> {
    List<Specialita> findAllByOrderByNomeAsc();
}
