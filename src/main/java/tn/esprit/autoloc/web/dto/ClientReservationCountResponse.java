package tn.esprit.autoloc.web.dto;

public record ClientReservationCountResponse(
        Long clientId,
        String nom,
        String prenom,
        Long nombreReservations
) {
}
