package tn.esprit.autoloc.io;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;

/**
 * Décorateur concret : affiche l'entête de l'agence (id, nom, téléphone) sur la console
 * puis délègue au rapport décoré qui retourne le total.
 */
@Component
public class RapportSimulationEnteteDecorator extends RapportSimulationDecorator {

    public RapportSimulationEnteteDecorator(@Qualifier("rapportSimulationTotal") RapportSimulation rapport) {
        super(rapport);
    }

    @Override
    public String generer(Agence agence, int nombreJours, VehiculeOffre offre, double total) {
        System.out.println("Agence " + agence.getIdAgence() + " | " + agence.getNom()
                + " | " + agence.getTelephone());
        return super.generer(agence, nombreJours, offre, total);
    }
}
