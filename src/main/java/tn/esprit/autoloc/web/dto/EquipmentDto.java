package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** DTO de l'équipement. */
public record EquipmentDto(
        Long idEquipment,

        @NotBlank(message = "Le libellé de l'équipement est obligatoire.")
        @Size(max = 100, message = "Le libellé ne doit pas dépasser 100 caractères.")
        String libelle) {
}
