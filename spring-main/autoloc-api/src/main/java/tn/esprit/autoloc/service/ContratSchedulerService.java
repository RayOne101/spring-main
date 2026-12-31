package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    // Tous les jours a 7h du matin
    @Scheduled(cron = "0 0 7 * * *")
    public void verifierContratsEcheance() {
        LocalDate dans48h = LocalDateTime.now().plusHours(48).toLocalDate();
        List<Contrat> contrats = contratRepository.findContratsArrivantEcheance(dans48h);

        for (Contrat contrat : contrats) {
            log.info("Contrat #" + contrat.getIdContrat() + " expire le "
                    + contrat.getReservation().getDateFin());
        }
        log.info(contrats.size() + " contrat(s) arrivent a echeance sous 48 heures");
    }
}
