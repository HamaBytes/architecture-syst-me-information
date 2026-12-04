package tn.esprit.autoloc.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** DTO du contrat ; ses paiements sont en lecture seule. */
public record ContratDto(
        Long idContrat,

        @NotNull(message = "La date de signature est obligatoire.")
        @PastOrPresent(message = "La date de signature ne peut pas être dans le futur.")
        LocalDate dateSignature,

        @NotNull(message = "Le montant total est obligatoire.")
        @PositiveOrZero(message = "Le montant total ne peut pas être négatif.")
        @Digits(integer = 8, fraction = 2, message = "Le montant total accepte au plus 8 chiffres et 2 décimales.")
        BigDecimal montantTotal,

        @NotNull(message = "L'indicateur de validité est obligatoire.")
        Boolean valide,

        @Schema(accessMode = Schema.AccessMode.READ_ONLY)
        List<PaiementDto> paiements) {
}
