package it.salusmed.clinica.repository;

import it.salusmed.clinica.model.Prestazione;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestazioneRepository extends JpaRepository<Prestazione, Long> {
    List<Prestazione> findByAttivaTrueOrderByNomeAsc();
    List<Prestazione> findBySpecialitaIdAndAttivaTrueOrderByNomeAsc(Long specialitaId);
}
