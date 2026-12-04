package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.RoleEmployee;

/** DTO de l'employé ; l'agence est référencée par son identifiant. */
public record EmployeeDto(
        Long idEmployee,

        @NotBlank(message = "Le nom de l'employé est obligatoire.")
        @Size(max = 100, message = "Le nom de l'employé ne doit pas dépasser 100 caractères.")
        String nom,

        @NotBlank(message = "Le prénom de l'employé est obligatoire.")
        @Size(max = 100, message = "Le prénom de l'employé ne doit pas dépasser 100 caractères.")
        String prenom,

        @NotNull(message = "Le rôle de l'employé est obligatoire (AGENT ou MANAGER).")
        RoleEmployee role,

        Long idAgence) {
}
