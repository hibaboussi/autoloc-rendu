package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void terminerLocationsEtLibererVehicules() {
        List<Reservation> reservations = reservationRepository.findAllByDateFinLessThanEqualAndStatut(
                LocalDate.now(), StatutReservation.CONFIRMEE);

        reservations.forEach(reservation -> {
            reservation.setStatut(StatutReservation.TERMINEE);
            reservation.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
        });
        reservationRepository.saveAll(reservations);

        if (!reservations.isEmpty()) {
            log.info("{} location(s) terminée(s); véhicules remis disponibles.", reservations.size());
        }
    }
}
