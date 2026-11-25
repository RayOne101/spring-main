package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.ReservationDTO;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;

    @Override
    public ReservationDTO create(ReservationDTO reservation) {
        requireNew(reservation.getIdReservation());
        validateDates(reservation);
        return reservationMapper.toDto(reservationRepository.save(
                reservationMapper.toEntity(
                        reservation,
                        getClient(reservation.getClientId()),
                        getVehicule(reservation.getVehiculeId()))));
    }

    @Override
    public ReservationDTO findById(Long id) {
        return reservationMapper.toDto(getEntity(id));
    }

    @Override
    public List<ReservationDTO> findAll() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    public ReservationDTO update(Long id, ReservationDTO reservation) {
        Reservation existing = getEntity(id);
        validateDates(reservation);
        existing.setDateDebut(reservation.getDateDebut());
        existing.setDateFin(reservation.getDateFin());
        existing.setStatut(reservation.getStatut());
        existing.setClient(getClient(reservation.getClientId()));
        existing.setVehicule(getVehicule(reservation.getVehiculeId()));
        return reservationMapper.toDto(reservationRepository.save(existing));
    }

    @Override
    public void deleteById(Long id) {
        requireExisting(id);
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        if (idReservation == null) {
            throw new IllegalArgumentException("L'identifiant de la reservation est obligatoire");
        }
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prenom du client sont obligatoires");
        }
        Reservation reservation = getEntity(idReservation);
        Client client = clientRepository.findFirstByNomAndPrenom(nom.trim(), prenom.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client introuvable avec le nom " + nom + " et le prenom " + prenom));
        reservation.setClient(client);
        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Les donnees de la reservation et du contrat sont obligatoires");
        }
        if (requestDTO.getDateDebut() == null || requestDTO.getDateFin() == null) {
            throw new IllegalArgumentException("Les dates de debut et de fin sont obligatoires");
        }
        if (requestDTO.getDateFin().isBefore(requestDTO.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit etre posterieure ou egale a la date de debut");
        }
        if (requestDTO.getDateSignature() == null) {
            throw new IllegalArgumentException("La date de signature du contrat est obligatoire");
        }
        if (requestDTO.getClientId() == null) {
            throw new IllegalArgumentException("L'identifiant du client est obligatoire");
        }
        if (requestDTO.getVehiculeId() == null) {
            throw new IllegalArgumentException("L'identifiant du vehicule est obligatoire");
        }

        Client client = getClient(requestDTO.getClientId());
        Vehicule vehicule = getVehicule(requestDTO.getVehiculeId());

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(requestDTO.getStatut() != null ? requestDTO.getStatut() : StatutReservation.CONFIRMEE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        Reservation savedReservation = reservationRepository.save(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.getDateSignature());
        contrat.setValide(requestDTO.getValide() != null ? requestDTO.getValide() : true);
        if (requestDTO.getMontantTotal() != null) {
            contrat.setMontantTotal(requestDTO.getMontantTotal());
        } else {
            long days = ChronoUnit.DAYS.between(requestDTO.getDateDebut(), requestDTO.getDateFin());
            if (days <= 0) {
                days = 1;
            }
            BigDecimal dailyRate = vehicule.getTarifJournalier() != null ? vehicule.getTarifJournalier() : BigDecimal.valueOf(50);
            contrat.setMontantTotal(dailyRate.multiply(BigDecimal.valueOf(days)));
        }
        contrat.setReservation(savedReservation);
        Contrat savedContrat = contratRepository.save(contrat);
        savedReservation.setContrat(savedContrat);

        return reservationMapper.toResponseDto(savedReservation);
    }

    private Reservation getEntity(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private Client getClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    private Vehicule getVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private void validateDates(ReservationDTO reservation) {
        if (reservation.getDateDebut() != null && reservation.getDateFin() != null
                && reservation.getDateFin().isBefore(reservation.getDateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin doit etre posterieure ou egale a la date de debut");
        }
    }

    private void requireNew(Long id) {
        if (id != null) {
            throw new IllegalArgumentException("Une nouvelle reservation ne doit pas avoir d'identifiant");
        }
    }

    private void requireExisting(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
    }
}

