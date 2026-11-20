package tn.esprit.autoloc.service.strategy;

import tn.esprit.autoloc.domain.Vehicule;

/**
 * Chaque implémentation est déclarée avec @Component("nomDeLOffre") :
 * Spring injecte alors toutes les stratégies dans une Map indexée par ce nom,
 * qui correspond à {@link tn.esprit.autoloc.calcul.VehiculeOffre#getBeanName()}.
 */
public interface OffreStrategy {
    double calculer(Vehicule vehicule, int nombreJours);
}
