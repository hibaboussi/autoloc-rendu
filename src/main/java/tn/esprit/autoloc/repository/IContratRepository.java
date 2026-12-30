package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    List<Contrat> findAllByReservation_DateFinBetween(LocalDate dateDebut, LocalDate dateFin);

    List<Contrat> findAllByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
            String nom, String prenom);

    @Query("""
            select c from Contrat c
            where c.reservation.dateFin >= :dateDebut
              and c.reservation.dateFin <= :dateFin
            order by c.reservation.dateFin asc
            """)
    List<Contrat> findExpiringBetween(@Param("dateDebut") LocalDate dateDebut,
                                      @Param("dateFin") LocalDate dateFin);
}
