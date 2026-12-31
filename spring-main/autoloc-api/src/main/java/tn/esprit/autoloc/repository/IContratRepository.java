package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.ChiffreAffairesDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // Keyword : liste des contrats d'un client ayant comme parametres son nom et son prenom
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    // JPQL : chiffre d'affaires (somme des montants de contrats) par agence
    @Query("SELECT new tn.esprit.autoloc.dto.ChiffreAffairesDTO(a.nom, a.ville, SUM(c.montantTotal)) " +
            "FROM Contrat c JOIN c.reservation r JOIN r.vehicule v JOIN v.agence a " +
            "GROUP BY a.idAgence, a.nom, a.ville")
    List<ChiffreAffairesDTO> calculerChiffreAffairesParAgence();

    // JPQL : contrats arrivant a echeance sous N heures
    @Query("SELECT c FROM Contrat c WHERE c.valide = true " +
            "AND c.reservation.dateFin BETWEEN CURRENT_DATE AND :dateLimite")
    List<Contrat> findContratsArrivantEcheance(@Param("dateLimite") LocalDate dateLimite);
}
