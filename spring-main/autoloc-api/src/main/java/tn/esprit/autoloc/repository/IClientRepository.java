package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.TopClientDTO;

import java.util.List;
import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findFirstByNomAndPrenom(String nom, String prenom);
    Optional<Client> findByNomAndPrenom(String nom, String prenom);

    // JPQL : top 5 des clients par nombre de reservations
    @Query("SELECT new tn.esprit.autoloc.dto.TopClientDTO(c.idClient, c.nom, c.prenom, COUNT(r)) " +
            "FROM Client c JOIN c.reservations r " +
            "GROUP BY c.idClient, c.nom, c.prenom " +
            "ORDER BY COUNT(r) DESC")
    List<TopClientDTO> findTopClientsParReservations(Pageable pageable);
}
