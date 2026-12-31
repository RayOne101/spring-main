package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.AgenceDTO;
import tn.esprit.autoloc.dto.ChiffreAffairesDTO;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ReservationDTO;
import tn.esprit.autoloc.dto.TopClientDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RequeteServiceImpl implements IRequeteService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public List<ContratDTO> findContratsByClient(String nom, String prenom) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prenom du client sont obligatoires");
        }
        return contratRepository.findByReservationClientNomAndReservationClientPrenom(nom.trim(), prenom.trim())
                .stream()
                .map(contratMapper::toDto)
                .toList();
    }

    @Override
    public List<ReservationDTO> findReservationsByClientAndVehicule(Long idClient, Long idVehicule,
                                                                    LocalDate dateDebut, LocalDate dateFin) {
        if (idClient == null || idVehicule == null) {
            throw new IllegalArgumentException("L'identifiant du client et du vehicule sont obligatoires");
        }
        checkPeriode(dateDebut, dateFin);
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, dateDebut, dateFin)
                .stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    public List<AgenceDTO> findAgencesByMontantContrat(BigDecimal montant) {
        if (montant == null) {
            throw new IllegalArgumentException("Le montant est obligatoire");
        }
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)
                .stream()
                .map(agenceMapper::toDto)
                .toList();
    }

    @Override
    public List<VehiculeDTO> findVehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                      LocalDate dateDebut, LocalDate dateFin) {
        if (ville == null || ville.isBlank()) {
            throw new IllegalArgumentException("La ville est obligatoire");
        }
        if (categorie == null) {
            throw new IllegalArgumentException("La categorie est obligatoire");
        }
        checkPeriode(dateDebut, dateFin);
        return vehiculeRepository.findVehiculesDisponibles(ville.trim(), categorie, dateDebut, dateFin)
                .stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    public List<ChiffreAffairesDTO> chiffreAffairesParAgence() {
        return contratRepository.calculerChiffreAffairesParAgence();
    }

    @Override
    public List<ContratDTO> contratsEcheanceSousHeures(long heures) {
        if (heures <= 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit etre positif");
        }
        LocalDate dateLimite = LocalDateTime.now().plusHours(heures).toLocalDate();
        return contratRepository.findContratsArrivantEcheance(dateLimite)
                .stream()
                .map(contratMapper::toDto)
                .toList();
    }

    @Override
    public List<TopClientDTO> top5ClientsParReservations() {
        return clientRepository.findTopClientsParReservations(PageRequest.of(0, 5));
    }

    private void checkPeriode(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de debut et de fin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit etre posterieure ou egale a la date de debut");
        }
    }
}
