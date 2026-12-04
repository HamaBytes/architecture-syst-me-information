package tn.esprit.autoloc.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** DTO de la maintenance ; le véhicule est référencé par son identifiant. */
public record MaintenanceDto(
        Long idMaintenance,

        @NotNull(message = "La date de début est obligatoire.")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire.")
        LocalDate dateFin,

        @NotBlank(message = "La description est obligatoire.")
        @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères.")
        String description,

        Long idVehicule) {

    @JsonIgnore
    @AssertTrue(message = "La date de fin doit être égale ou postérieure à la date de début.")
    public boolean isPeriodeValide() {
        return dateDebut == null || dateFin == null || !dateFin.isBefore(dateDebut);
    }
}
