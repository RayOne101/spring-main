package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    // Tous les jours a 1h du matin
    @Scheduled(cron = "0 0 1 * * *")
    public void libererVehicules() {
        LocalDate aujourdHui = LocalDate.now();

        for (Reservation reservation : reservationRepository.findAll()) {
            if (reservation.getStatut() == StatutReservation.CONFIRMEE
                    && reservation.getDateFin().isBefore(aujourdHui)) {

                reservation.setStatut(StatutReservation.TERMINEE);
                reservationRepository.save(reservation);

                Vehicule vehicule = reservation.getVehicule();
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);

                log.info("Reservation #" + reservation.getIdReservation()
                        + " terminee, vehicule " + vehicule.getImmatriculation() + " remis DISPONIBLE");
            }
        }
    }
}
