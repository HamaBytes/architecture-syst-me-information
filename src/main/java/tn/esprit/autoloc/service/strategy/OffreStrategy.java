package tn.esprit.autoloc.service.strategy;

import tn.esprit.autoloc.domain.Vehicule;

/**
 * Chaque implémentation est déclarée avec @Component("NOM_DE_L_OFFRE") :
 * Spring injecte alors toutes les stratégies dans une Map indexée par ce nom.
 */
public interface OffreStrategy {
    double calculer(Vehicule vehicule, int nombreJours);
}
