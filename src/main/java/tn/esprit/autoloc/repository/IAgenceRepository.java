package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.web.dto.AgenceRevenueResponse;
import tn.esprit.autoloc.domain.Agence;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(BigDecimal montant);

    @Query("""
            select new tn.esprit.autoloc.web.dto.AgenceRevenueResponse(
                a.idAgence, a.nom, a.ville, sum(c.montantTotal))
            from Agence a
            left join a.vehicules v
            left join v.reservations r
            left join r.contrat c
            group by a.idAgence, a.nom, a.ville
            order by a.idAgence
            """)
    List<AgenceRevenueResponse> findRevenueByAgency();
}
