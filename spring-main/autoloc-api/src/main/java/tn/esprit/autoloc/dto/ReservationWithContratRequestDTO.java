package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationWithContratRequestDTO {

    @NotNull(message = "La date de debut de la reservation est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin de la reservation est obligatoire")
    private LocalDate dateFin;

    private StatutReservation statut;

    @NotNull(message = "L'identifiant du client est obligatoire")
    private Long clientId;

    @NotNull(message = "L'identifiant du vehicule est obligatoire")
    private Long vehiculeId;

    @NotNull(message = "La date de signature du contrat est obligatoire")
    private LocalDate dateSignature;

    private BigDecimal montantTotal;

    private Boolean valide;
}
