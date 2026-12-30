package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientReservationCountResponse;

import java.util.List;

public interface IClientRepository extends JpaRepository<Client, Long> {

    List<Client> findAllByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    @Query("""
            select new tn.esprit.autoloc.web.dto.ClientReservationCountResponse(
                c.idClient, c.nom, c.prenom, count(r))
            from Client c join c.reservations r
            group by c.idClient, c.nom, c.prenom
            order by count(r) desc, c.idClient asc
            """)
    List<ClientReservationCountResponse> findTopClientsByReservationCount(Pageable pageable);
}
