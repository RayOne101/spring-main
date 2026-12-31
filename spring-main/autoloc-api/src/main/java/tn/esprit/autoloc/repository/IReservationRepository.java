package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findFirstByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);
    Optional<Reservation> findFirstByDateDebutAndDateFinAndContratIsNull(LocalDate dateDebut, LocalDate dateFin);

    // Keyword : reservations d'un client donne pour un vehicule donne,
    // date fin entre deux dates, ordonnees par date fin decroissant
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate dateDebut, LocalDate dateFin);
}
