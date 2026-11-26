package tn.esprit.autoloc.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;

@Service
public class ContratSchedulerService {

    @Autowired
    private IContratRepository contratRepository;

    @Scheduled(cron = "0 0 7 * * *")
    public void verifierContratsEcheance() {
        LocalDate aujourdHui = LocalDate.now();
        LocalDate dans48h = aujourdHui.plusDays(2);

        for (Contrat contrat : contratRepository.findAll()) {
            LocalDate dateFin = contrat.getReservation().getDateFin();

            if (contrat.isValide() && !dateFin.isBefore(aujourdHui) && !dateFin.isAfter(dans48h)) {
                System.out.println("Contrat #" + contrat.getIdContrat() + " expire le " + dateFin);
            }
        }
    }
}
