package tn.esprit.autoloc.service.strategy;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component("weekend")
public class WeekendOffreStrategy implements OffreStrategy {
    private static final double TAUX_WEEKEND = 0.80; // -20 %

    @Override
    public double calculer(Vehicule vehicule, int nombreJours) {
        return vehicule.getTarifJournalier().doubleValue() * nombreJours * TAUX_WEEKEND;
    }
}
