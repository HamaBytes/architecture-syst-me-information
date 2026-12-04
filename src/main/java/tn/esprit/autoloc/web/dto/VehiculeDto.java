package tn.esprit.autoloc.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO du véhicule. L'agence est référencée par son identifiant ; les équipements sont en lecture seule
 * (ils s'affectent avec l'API dédiée du Chap. 9).
 */
public record VehiculeDto(
        Long idVehicule,

        @NotBlank(message = "L'immatriculation est obligatoire.")
        @Pattern(regexp = ValidationPatterns.IMMATRICULATION,
                message = "L'immatriculation doit contenir de 4 à 20 caractères : lettres majuscules, chiffres, espaces ou tirets (ex. 123 TU 4567).")
        String immatriculation,

        @NotBlank(message = "La marque est obligatoire.")
        @Size(max = 50, message = "La marque ne doit pas dépasser 50 caractères.")
        String marque,

        @NotBlank(message = "Le modèle est obligatoire.")
        @Size(max = 50, message = "Le modèle ne doit pas dépasser 50 caractères.")
        String modele,

        @NotNull(message = "La catégorie est obligatoire (CITADINE, BERLINE, SUV ou UTILITAIRE).")
        CategorieVehicule categorie,

        @NotNull(message = "Le tarif journalier est obligatoire.")
        @Positive(message = "Le tarif journalier doit être strictement positif.")
        @Digits(integer = 8, fraction = 2, message = "Le tarif journalier accepte au plus 8 chiffres et 2 décimales.")
        BigDecimal tarifJournalier,

        @NotNull(message = "Le statut est obligatoire (DISPONIBLE, LOUE ou MAINTENANCE).")
        StatutVehicule statut,

        Long idAgence,

        @Schema(accessMode = Schema.AccessMode.READ_ONLY)
        List<EquipmentDto> equipments) {
}
