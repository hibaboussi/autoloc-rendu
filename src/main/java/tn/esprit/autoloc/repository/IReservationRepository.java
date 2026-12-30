package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findAllByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> findAllByDateFinLessThanEqualAndStatut(LocalDate dateFin, StatutReservation statut);

    List<Reservation> findAllByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin);
}
