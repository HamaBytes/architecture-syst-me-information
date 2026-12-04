package tn.esprit.autoloc.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * DTO de l'agence : le contrôleur n'expose plus l'entité JPA (Sonar java:S4684).
 * {@code idAgence} est conservé pour que le service puisse refuser une création avec identifiant (400).
 */
public record AgenceDto(
        Long idAgence,

        @NotBlank(message = "Le nom de l'agence est obligatoire.")
        @Size(max = 100, message = "Le nom de l'agence ne doit pas dépasser 100 caractères.")
        String nom,

        @NotBlank(message = "La ville est obligatoire.")
        @Size(max = 100, message = "La ville ne doit pas dépasser 100 caractères.")
        String ville,

        @NotBlank(message = "L'adresse est obligatoire.")
        @Size(max = 150, message = "L'adresse ne doit pas dépasser 150 caractères.")
        String adresse,

        @NotBlank(message = "Le téléphone est obligatoire.")
        @Pattern(regexp = ValidationPatterns.TELEPHONE,
                message = "Le téléphone doit contenir entre 8 et 20 chiffres (un + initial et des espaces sont permis).")
        String telephone,

        @Schema(accessMode = Schema.AccessMode.READ_ONLY)
        Integer effectif,

        List<@Valid EmployeeDto> employes,

        @Schema(accessMode = Schema.AccessMode.READ_ONLY)
        List<VehiculeDto> vehicules) {
}
