package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceRevenueResponse;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceService {

    Agence create(Agence agence);

    List<Agence> findAll();

    Agence findById(Long id);

    Agence update(Long id, Agence agence);

    void deleteById(Long id);

    List<Agence> findWithContractsAbove(BigDecimal montant);

    List<AgenceRevenueResponse> findRevenueByAgency();
}
