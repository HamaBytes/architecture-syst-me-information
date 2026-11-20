package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;

/**
 * Interface spécialisée (ISP) : seule l'implémentation complète du service des agences
 * sait simuler. L'implémentation basique n'est plus obligée de lever une exception (LSP).
 */
public interface IAgenceSimulation {
    String simuler(Agence agence, int nombreJours, VehiculeOffre offre);
}
