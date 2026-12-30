package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.ApiError;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(name = "Réservations", description = "Gestion des réservations de véhicules")
public class ReservationController {

    private final IReservationService reservationService;
    private final IVehiculeService vehiculeService;
    private final IClientService clientService;
    private final ReservationMapper reservationMapper;

    @PostMapping
    @Operation(summary = "Créer une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou dates incohérentes",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        return reservationMapper.toResponse(reservationService.create(
                reservationMapper.toEntity(request,
                        vehiculeService.findById(request.vehiculeId()),
                        clientService.findById(request.clientId()))));
    }

    @GetMapping
    @Operation(summary = "Lister les réservations")
    @ApiResponse(responseCode = "200", description = "Liste des réservations")
    public List<ReservationResponse> findAll() {
        return reservationService.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    @GetMapping("/par-client-vehicule")
    @Operation(summary = "Rechercher les réservations d'un client et véhicule par date de fin")
    public List<ReservationResponse> findByClientVehiculeAndEndDateRange(
            @RequestParam Long clientId,
            @RequestParam Long vehiculeId,
            @Parameter(description = "Date de début incluse, format yyyy-MM-dd") @RequestParam LocalDate dateDebut,
            @Parameter(description = "Date de fin incluse, format yyyy-MM-dd") @RequestParam LocalDate dateFin) {
        return reservationService.findByClientVehiculeAndEndDateRange(clientId, vehiculeId, dateDebut, dateFin)
                .stream().map(reservationMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ReservationResponse findById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        return reservationMapper.toResponse(reservationService.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation modifiée"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou dates incohérentes",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Réservation, client ou véhicule introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ReservationResponse update(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id,
                                      @Valid @RequestBody ReservationRequest request) {
        return reservationMapper.toResponse(reservationService.update(
                id, reservationMapper.toEntity(request,
                        vehiculeService.findById(request.vehiculeId()),
                        clientService.findById(request.clientId()))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Réservation supprimée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        reservationService.deleteById(id);
    }

    @PostMapping("/{id}/affecter-client")
    @Operation(summary = "Affecter un client à une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client affecté à la réservation"),
            @ApiResponse(responseCode = "400", description = "Plusieurs clients correspondent au nom fourni",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ReservationResponseDTO affecterReservationAClient(
            @Parameter(description = "Identifiant de la réservation") @PathVariable Long id,
            @RequestParam String nom,
            @RequestParam String prenom) {
        return reservationService.affecterReservationAClient(id, nom, prenom);
    }

    @PostMapping("/avec-contrat")
    @Operation(summary = "Créer une réservation et son contrat associé")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation et contrat créés"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return reservationService.creerReservationEtContratAssocie(requestDTO);
    }
}
