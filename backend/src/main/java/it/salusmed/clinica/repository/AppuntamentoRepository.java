package it.salusmed.clinica.repository;

import it.salusmed.clinica.model.Appuntamento;
import it.salusmed.clinica.model.StatoAppuntamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.List;

public interface AppuntamentoRepository extends JpaRepository<Appuntamento, Long> {

    List<Appuntamento> findByPazienteIdOrderByDataOraInizioDesc(Long pazienteId);

    List<Appuntamento> findByMedicoIdOrderByDataOraInizioAsc(Long medicoId);

    List<Appuntamento> findAllByOrderByDataOraInizioDesc();

    @Query("""
           select app from Appuntamento app
           where app.medico.id = :medicoId
             and app.stato <> it.salusmed.clinica.model.StatoAppuntamento.ANNULLATO
             and app.dataOraInizio < :fine and app.dataOraFine > :inizio
           order by app.dataOraInizio
           """)
    List<Appuntamento> findOccupatiMedico(@Param("medicoId") Long medicoId,
                                          @Param("inizio") LocalDateTime inizio,
                                          @Param("fine") LocalDateTime fine);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           select app from Appuntamento app
           where app.medico.id = :medicoId
             and app.stato <> it.salusmed.clinica.model.StatoAppuntamento.ANNULLATO
             and app.dataOraInizio < :fine and app.dataOraFine > :inizio
           """)
    List<Appuntamento> lockSovrapposizioniMedico(@Param("medicoId") Long medicoId,
                                                 @Param("inizio") LocalDateTime inizio,
                                                 @Param("fine") LocalDateTime fine);

    @Query("""
           select count(app) > 0 from Appuntamento app
           where app.paziente.id = :pazienteId
             and app.stato <> it.salusmed.clinica.model.StatoAppuntamento.ANNULLATO
             and app.dataOraInizio < :fine and app.dataOraFine > :inizio
           """)
    boolean pazienteOccupato(@Param("pazienteId") Long pazienteId,
                             @Param("inizio") LocalDateTime inizio,
                             @Param("fine") LocalDateTime fine);

    List<Appuntamento> findByDataOraInizioBetween(LocalDateTime da, LocalDateTime al);

    long countByStato(StatoAppuntamento stato);
}
