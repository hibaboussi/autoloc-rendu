package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    @Scheduled(cron = "0 0 7 * * MON-FRI")
    public void identifierContratsProchesDeLEcheance() {
        LocalDate aujourdHui = LocalDate.now();
        List<Contrat> contrats = contratRepository.findAllByReservation_DateFinBetween(
                aujourdHui, aujourdHui.plusDays(2));

        contrats.forEach(contrat -> log.info(
                "Le contrat {} arrive à échéance le {} (réservation {}).",
                contrat.getIdContrat(),
                contrat.getReservation().getDateFin(),
                contrat.getReservation().getIdReservation()));
    }
}
