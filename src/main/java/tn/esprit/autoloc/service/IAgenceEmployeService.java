package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;

/**
 * Interface spécialisée (ISP) pour l'affectation d'employés à une agence (Chap. 9).
 */
public interface IAgenceEmployeService {
    Agence ajouterEmployes(Long id, Agence agence);
}
