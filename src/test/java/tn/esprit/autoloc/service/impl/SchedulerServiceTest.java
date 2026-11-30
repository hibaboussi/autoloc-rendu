package tn.esprit.autoloc.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchedulerServiceTest {

    @Mock
    private IContratRepository contratRepository;
    @Mock
    private IReservationRepository reservationRepository;

    @InjectMocks
    private ContratSchedulerService contratSchedulerService;
    @InjectMocks
    private VehiculeSchedulerService vehiculeSchedulerService;

    @Test
    void identifierContratsProchesDeLEcheanceSearchesTheNextTwoCalendarDays() {
        LocalDate aujourdHui = LocalDate.now();

        contratSchedulerService.identifierContratsProchesDeLEcheance();

        verify(contratRepository).findAllByReservation_DateFinBetween(aujourdHui, aujourdHui.plusDays(2));
    }

    @Test
    void terminerLocationsEtLibererVehiculesClosesReservationsAndMakesVehiclesAvailable() {
        Vehicule vehicule = new Vehicule();
        vehicule.setStatut(StatutVehicule.LOUE);
        Reservation reservation = new Reservation();
        reservation.setDateFin(LocalDate.now());
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehicule);
        when(reservationRepository.findAllByDateFinLessThanEqualAndStatut(
                LocalDate.now(), StatutReservation.CONFIRMEE)).thenReturn(List.of(reservation));

        vehiculeSchedulerService.terminerLocationsEtLibererVehicules();

        assertEquals(StatutReservation.TERMINEE, reservation.getStatut());
        assertEquals(StatutVehicule.DISPONIBLE, vehicule.getStatut());
        verify(reservationRepository).saveAll(List.of(reservation));
    }
}
