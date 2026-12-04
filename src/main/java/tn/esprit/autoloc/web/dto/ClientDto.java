package tn.esprit.autoloc.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/** DTO du client ; ses réservations sont en lecture seule. */
public record ClientDto(
        Long idClient,

        @NotBlank(message = "Le nom du client est obligatoire.")
        @Size(max = 100, message = "Le nom du client ne doit pas dépasser 100 caractères.")
        String nom,

        @NotBlank(message = "Le prénom du client est obligatoire.")
        @Size(max = 100, message = "Le prénom du client ne doit pas dépasser 100 caractères.")
        String prenom,

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email n'est pas valide.")
        @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères.")
        String email,

        @NotBlank(message = "Le téléphone est obligatoire.")
        @Pattern(regexp = ValidationPatterns.TELEPHONE,
                message = "Le téléphone doit contenir entre 8 et 20 chiffres (un + initial et des espaces sont permis).")
        String telephone,

        @NotBlank(message = "Le numéro de permis est obligatoire.")
        @Size(max = 20, message = "Le numéro de permis ne doit pas dépasser 20 caractères.")
        String numPermis,

        @NotNull(message = "La date d'inscription est obligatoire.")
        @PastOrPresent(message = "La date d'inscription ne peut pas être dans le futur.")
        LocalDate dateInscription,

        @Schema(accessMode = Schema.AccessMode.READ_ONLY)
        List<ReservationDto> reservations) {
}
