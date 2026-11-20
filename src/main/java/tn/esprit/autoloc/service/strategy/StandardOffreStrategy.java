package tn.esprit.autoloc.service.strategy;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component("STANDARD")
public class StandardOffreStrategy implements OffreStrategy {
    @Override
    public double calculer(Vehicule vehicule, int nombreJours) {
        return vehicule.getTarifJournalier().doubleValue() * nombreJours;
    }
}
