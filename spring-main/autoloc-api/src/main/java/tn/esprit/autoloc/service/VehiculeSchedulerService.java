package tn.esprit.autoloc.service;

import org.springframework.beans.factory.annotation.Autowired;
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
public class VehiculeSchedulerService {

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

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
            }
        }
    }
}
