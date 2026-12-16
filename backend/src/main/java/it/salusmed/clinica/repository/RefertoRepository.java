package it.salusmed.clinica.repository;

import it.salusmed.clinica.model.Referto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefertoRepository extends JpaRepository<Referto, Long> {
    List<Referto> findByAppuntamentoPazienteIdOrderByDataEmissioneDesc(Long pazienteId);
    List<Referto> findByAppuntamentoMedicoIdOrderByDataEmissioneDesc(Long medicoId);
    List<Referto> findAllByOrderByDataEmissioneDesc();
    long countByCodiceStartingWith(String prefisso);
}
