package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    public ContratDTO create(ContratDTO contrat) {
        requireNew(contrat.getIdContrat());
        return contratMapper.toDto(contratRepository.save(
                contratMapper.toEntity(contrat, getReservation(contrat.getReservationId()))));
    }

    @Override
    public ContratDTO findById(Long id) {
        return contratMapper.toDto(getEntity(id));
    }

    @Override
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream()
                .map(contratMapper::toDto)
                .toList();
    }

    @Override
    public ContratDTO update(Long id, ContratDTO contrat) {
        Contrat existing = getEntity(id);
        existing.setDateSignature(contrat.getDateSignature());
        existing.setMontantTotal(contrat.getMontantTotal());
        existing.setValide(contrat.isValide());
        existing.setReservation(getReservation(contrat.getReservationId()));
        return contratMapper.toDto(contratRepository.save(existing));
    }

    @Override
    public void deleteById(Long id) {
        requireExisting(id);
        contratRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateSignature == null) {
            throw new IllegalArgumentException("La date de signature est obligatoire");
        }
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de debut et de fin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit etre posterieure ou egale a la date de debut");
        }

        Reservation reservation = reservationRepository.findFirstByDateDebutAndDateFinAndContratIsNull(dateDebut, dateFin)
                .or(() -> reservationRepository.findFirstByDateDebutAndDateFin(dateDebut, dateFin))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation introuvable pour la periode du " + dateDebut + " au " + dateFin));

        Contrat contrat = reservation.getContrat();
        if (contrat == null) {
            contrat = new Contrat();
            contrat.setValide(true);
            long days = ChronoUnit.DAYS.between(dateDebut, dateFin);
            if (days <= 0) {
                days = 1;
            }
            BigDecimal dailyRate = (reservation.getVehicule() != null && reservation.getVehicule().getTarifJournalier() != null)
                    ? reservation.getVehicule().getTarifJournalier()
                    : BigDecimal.valueOf(50);
            contrat.setMontantTotal(dailyRate.multiply(BigDecimal.valueOf(days)));
            contrat.setReservation(reservation);
        }
        contrat.setDateSignature(dateSignature);
        Contrat saved = contratRepository.save(contrat);
        reservation.setContrat(saved);
        return contratMapper.toDto(saved);
    }

    private Contrat getEntity(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    private Reservation getReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private void requireNew(Long id) {
        if (id != null) {
            throw new IllegalArgumentException("Un nouveau contrat ne doit pas avoir d'identifiant");
        }
    }

    private void requireExisting(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
    }
}

