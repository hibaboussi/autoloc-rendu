package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.exception.ResourceNotFoundException;
import tn.esprit.autoloc.web.dto.AgenceRevenueResponse;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

    @Override
    public Agence create(Agence agence) {
        agence.setIdAgence(null);
        return agenceRepository.save(agence);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agence> findAll() {
        return agenceRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Agence findById(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : " + id));
    }

    @Override
    public Agence update(Long id, Agence agence) {
        findById(id);
        agence.setIdAgence(id);
        return agenceRepository.save(agence);
    }

    @Override
    public void deleteById(Long id) {
        agenceRepository.delete(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agence> findWithContractsAbove(BigDecimal montant) {
        return agenceRepository.findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceRevenueResponse> findRevenueByAgency() {
        return agenceRepository.findRevenueByAgency();
    }
}
