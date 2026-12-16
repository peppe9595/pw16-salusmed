package it.salusmed.clinica.service;

import it.salusmed.clinica.dto.DashboardDto;
import it.salusmed.clinica.dto.DashboardDto.Statistiche;
import it.salusmed.clinica.dto.DashboardDto.Voce;
import it.salusmed.clinica.model.Appuntamento;
import it.salusmed.clinica.model.StatoAppuntamento;
import it.salusmed.clinica.repository.AppuntamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final DateTimeFormatter MESE = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ITALIAN);

    private final AppuntamentoRepository appuntamenti;
    private final Clock clock;

    public DashboardService(AppuntamentoRepository appuntamenti, Clock clock) {
        this.appuntamenti = appuntamenti;
        this.clock = clock;
    }

    public DashboardDto calcola(LocalDate da, LocalDate al) {
        LocalDate oggi = LocalDate.now(clock);
        if (al == null) {
            al = oggi.plusMonths(1);
        }
        if (da == null) {
            da = oggi.minusMonths(6).withDayOfMonth(1);
        }
        if (da.isAfter(al)) {
            throw new IllegalArgumentException("La data iniziale deve precedere quella finale");
        }

        List<Appuntamento> periodo = appuntamenti.findByDataOraInizioBetween(da.atStartOfDay(), al.plusDays(1).atStartOfDay());
        List<Appuntamento> completati = periodo.stream()
                .filter(app -> app.getStato() == StatoAppuntamento.COMPLETATO).toList();

        return new DashboardDto(da, al,
                statistiche(periodo, completati),
                ricaviMensili(completati, YearMonth.from(da), YearMonth.from(al)),
                raggruppa(completati, app -> app.getPrestazione().getSpecialita().getNome()),
                topN(raggruppa(completati, app -> app.getPrestazione().getNome()), 5),
                perStato(periodo),
                raggruppa(completati, app -> app.getMedico().getNomeVisualizzato()));
    }

    private Statistiche statistiche(List<Appuntamento> periodo, List<Appuntamento> completati) {
        long totali = periodo.size();
        long annullati = periodo.stream().filter(app -> app.getStato() == StatoAppuntamento.ANNULLATO).count();
        BigDecimal ricavi = somma(completati);
        BigDecimal medio = completati.isEmpty() ? BigDecimal.ZERO
                : ricavi.divide(BigDecimal.valueOf(completati.size()), 2, RoundingMode.HALF_UP);
        LocalDateTime adesso = LocalDateTime.now(clock);
        BigDecimal previsti = somma(periodo.stream()
                .filter(app -> app.getStato() == StatoAppuntamento.PRENOTATO || app.getStato() == StatoAppuntamento.CONFERMATO)
                .filter(app -> app.getDataOraInizio().isAfter(adesso)).toList());
        double tasso = totali == 0 ? 0 : Math.round(annullati * 1000.0 / totali) / 10.0;
        long pazienti = completati.stream().map(app -> app.getPaziente().getId()).distinct().count();
        return new Statistiche(totali, completati.size(), annullati, tasso, ricavi, medio, previsti, pazienti);
    }

    private List<Voce> ricaviMensili(List<Appuntamento> completati, YearMonth da, YearMonth al) {
        Map<YearMonth, List<Appuntamento>> perMese = completati.stream()
                .collect(Collectors.groupingBy(app -> YearMonth.from(app.getDataOraInizio()), TreeMap::new, Collectors.toList()));
        return Stream.iterate(da, mese -> !mese.isAfter(al), mese -> mese.plusMonths(1))
                .map(mese -> {
                    List<Appuntamento> delMese = perMese.getOrDefault(mese, List.of());
                    return new Voce(mese.format(MESE), somma(delMese), delMese.size());
                }).toList();
    }

    private List<Voce> raggruppa(List<Appuntamento> lista, Function<Appuntamento, String> chiave) {
        return lista.stream()
                .collect(Collectors.groupingBy(chiave))
                .entrySet().stream()
                .map(gruppo -> new Voce(gruppo.getKey(), somma(gruppo.getValue()), gruppo.getValue().size()))
                .sorted(Comparator.comparing(Voce::getValore).reversed())
                .toList();
    }

    private List<Voce> perStato(List<Appuntamento> lista) {
        Map<StatoAppuntamento, Long> conteggi = new EnumMap<>(StatoAppuntamento.class);
        for (StatoAppuntamento stato : StatoAppuntamento.values()) {
            conteggi.put(stato, 0L);
        }
        lista.forEach(app -> conteggi.merge(app.getStato(), 1L, Long::sum));
        return conteggi.entrySet().stream()
                .map(conteggio -> new Voce(conteggio.getKey().name(), BigDecimal.valueOf(conteggio.getValue()), conteggio.getValue()))
                .toList();
    }

    private static List<Voce> topN(List<Voce> voci, int limite) {
        return voci.stream().sorted(Comparator.comparingLong(Voce::getConteggio).reversed()).limit(limite).toList();
    }

    private static BigDecimal somma(List<Appuntamento> lista) {
        return lista.stream().map(Appuntamento::getImporto).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
