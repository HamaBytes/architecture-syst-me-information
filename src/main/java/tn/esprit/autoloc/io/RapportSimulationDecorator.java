package tn.esprit.autoloc.io;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;

/**
 * Décorateur abstrait (comme OrderDecorator dans le cours) : il enveloppe
 * n'importe quel RapportSimulation et lui délègue la génération.
 */
public abstract class RapportSimulationDecorator implements RapportSimulation {
    private final RapportSimulation rapport;

    protected RapportSimulationDecorator(RapportSimulation rapport) {
        this.rapport = rapport;
    }

    @Override
    public String generer(Agence agence, int nombreJours, VehiculeOffre offre, double total) {
        return rapport.generer(agence, nombreJours, offre, total);
    }
}
