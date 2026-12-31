package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.AgenceDTO;
import tn.esprit.autoloc.dto.ChiffreAffairesDTO;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ReservationDTO;
import tn.esprit.autoloc.dto.TopClientDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.service.IRequeteService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/requetes")
@RequiredArgsConstructor
@Tag(name = "Requetes", description = "Requetes metier : Keywords et JPQL")
public class RequeteController {

    private final IRequeteService requeteService;

    @GetMapping("/keywords/contrats-client")
    @Operation(summary = "Keyword : contrats d'un client par nom et prenom")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrats trouves"),
            @ApiResponse(responseCode = "400", description = "Parametres invalides")
    })
    public List<ContratDTO> contratsClient(@RequestParam String nom, @RequestParam String prenom) {
        return requeteService.findContratsByClient(nom, prenom);
    }

    @GetMapping("/keywords/reservations-client-vehicule")
    @Operation(summary = "Keyword : reservations d'un client pour un vehicule entre deux dates, triees par date fin decroissant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reservations trouvees"),
            @ApiResponse(responseCode = "400", description = "Parametres invalides")
    })
    public List<ReservationDTO> reservationsClientVehicule(
            @RequestParam Long idClient,
            @RequestParam Long idVehicule,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return requeteService.findReservationsByClientAndVehicule(idClient, idVehicule, dateDebut, dateFin);
    }

    @GetMapping("/keywords/agences-montant")
    @Operation(summary = "Keyword : agences ayant un contrat de montant total superieur a un montant donne")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agences trouvees"),
            @ApiResponse(responseCode = "400", description = "Montant invalide")
    })
    public List<AgenceDTO> agencesMontant(@RequestParam BigDecimal montant) {
        return requeteService.findAgencesByMontantContrat(montant);
    }

    @GetMapping("/jpql/vehicules-disponibles")
    @Operation(summary = "JPQL : vehicules disponibles pour une ville, une categorie et une periode")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicules disponibles"),
            @ApiResponse(responseCode = "400", description = "Parametres invalides")
    })
    public List<VehiculeDTO> vehiculesDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return requeteService.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin);
    }

    @GetMapping("/jpql/chiffre-affaires")
    @Operation(summary = "JPQL : chiffre d'affaires par agence")
    @ApiResponse(responseCode = "200", description = "Chiffre d'affaires par agence")
    public List<ChiffreAffairesDTO> chiffreAffairesParAgence() {
        return requeteService.chiffreAffairesParAgence();
    }

    @GetMapping("/jpql/contrats-echeance")
    @Operation(summary = "JPQL : contrats arrivant a echeance sous N heures")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrats a echeance"),
            @ApiResponse(responseCode = "400", description = "Nombre d'heures invalide")
    })
    public List<ContratDTO> contratsEcheance(@RequestParam(defaultValue = "48") long heures) {
        return requeteService.contratsEcheanceSousHeures(heures);
    }

    @GetMapping("/jpql/top5-clients")
    @Operation(summary = "JPQL : top 5 des clients par nombre de reservations")
    @ApiResponse(responseCode = "200", description = "Top 5 clients")
    public List<TopClientDTO> top5Clients() {
        return requeteService.top5ClientsParReservations();
    }
}
