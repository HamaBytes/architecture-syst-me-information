package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Agence;

import java.util.List;

/**
 * Corps de requête pour créer ou modifier une agence : le contrôleur ne reçoit plus l'entité JPA.
 * {@code idAgence} est conservé pour que le service puisse refuser une création avec identifiant (400).
 */
public record AgenceRequest(
        Long idAgence,
        String nom,
        String ville,
        String adresse,
        String telephone,
        List<EmployeRequest> employes) {

    public Agence toEntity() {
        Agence agence = new Agence();
        agence.setIdAgence(idAgence);
        agence.setNom(nom);
        agence.setVille(ville);
        agence.setAdresse(adresse);
        agence.setTelephone(telephone);
        if (employes != null) {
            employes.forEach(employe -> agence.getEmployes().add(employe.toEntity()));
        }
        return agence;
    }
}
