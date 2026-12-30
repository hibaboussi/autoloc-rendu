package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

public record AgenceRevenueResponse(
        Long agenceId,
        String nom,
        String ville,
        BigDecimal chiffreAffaires
) {
    public AgenceRevenueResponse {
        chiffreAffaires = chiffreAffaires == null ? BigDecimal.ZERO : chiffreAffaires;
    }
}
