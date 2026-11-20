package tn.esprit.autoloc.service.strategy;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component("LONGUE_DUREE")
public class LongueDureeOffreStrategy implements OffreStrategy {
    private static final double TAUX_LONGUE_DUREE = 0.75;          // -25 %
    private static final double SEUIL_REMISE_SUPPLEMENTAIRE = 2000;
    private static final double TAUX_REMISE_SUPPLEMENTAIRE = 0.95; // -5 % au-delà du seuil

    @Override
    public double calculer(Vehicule vehicule, int nombreJours) {
        double total = vehicule.getTarifJournalier().doubleValue() * nombreJours * TAUX_LONGUE_DUREE;
        return total > SEUIL_REMISE_SUPPLEMENTAIRE ? total * TAUX_REMISE_SUPPLEMENTAIRE : total;
    }
}
