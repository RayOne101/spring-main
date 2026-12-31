package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.AgenceDTO;
import tn.esprit.autoloc.dto.ChiffreAffairesDTO;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ReservationDTO;
import tn.esprit.autoloc.dto.TopClientDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IRequeteService {

    // Keywords
    List<ContratDTO> findContratsByClient(String nom, String prenom);

    List<ReservationDTO> findReservationsByClientAndVehicule(Long idClient, Long idVehicule,
                                                             LocalDate dateDebut, LocalDate dateFin);

    List<AgenceDTO> findAgencesByMontantContrat(BigDecimal montant);

    // JPQL
    List<VehiculeDTO> findVehiculesDisponibles(String ville, CategorieVehicule categorie,
                                               LocalDate dateDebut, LocalDate dateFin);

    List<ChiffreAffairesDTO> chiffreAffairesParAgence();

    List<ContratDTO> contratsEcheanceSousHeures(long heures);

    List<TopClientDTO> top5ClientsParReservations();
}
