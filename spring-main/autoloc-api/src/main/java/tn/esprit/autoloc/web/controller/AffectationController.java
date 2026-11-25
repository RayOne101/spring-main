package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.service.IAffectationService;

import java.time.LocalDate;

@RestController
@RequestMapping("/affectations")
@RequiredArgsConstructor
@Tag(name = "Affectations", description = "Services d'affectation et règles métier complexes")
public class AffectationController {

    private final IAffectationService affectationService;

    @PutMapping("/reservation-client")
    @Operation(summary = "1. Affecter une réservation à un client par nom et prénom")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation affectée au client avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides"),
            @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable")
    })
    public ReservationResponseDTO affecterReservationAClient(
            @RequestParam Long idReservation,
            @RequestParam String nom,
            @RequestParam String prenom) {
        return affectationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @PutMapping("/vehicule-equipement")
    @Operation(summary = "2. Affecter un équipement à un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule et équipement associés avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    })
    public VehiculeDTO affecterVehiculeAEquipement(
            @RequestParam Long idVehicule,
            @RequestParam Long idEquipement) {
        return affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @PutMapping("/maintenance-vehicule")
    @Operation(summary = "3. Affecter une maintenance à un véhicule par immatriculation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance affectée au véhicule avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    public VehiculeDTO affecterMaintenanceAvehicule(
            @RequestParam String description,
            @RequestParam String immatriculation) {
        return affectationService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @PostMapping("/contrat-reservation")
    @Operation(summary = "4. Affecter un contrat à une réservation par dates")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat affecté à la réservation avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    public ContratDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @PostMapping("/reservation-avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "5. Créer une réservation et son contrat associé en une seule opération")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation et contrat associés créés avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable")
    })
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return affectationService.creerReservationEtContratAssocie(requestDTO);
    }
}
