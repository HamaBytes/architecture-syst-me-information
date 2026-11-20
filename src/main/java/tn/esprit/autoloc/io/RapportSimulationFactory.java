package tn.esprit.autoloc.io;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Factory : centralise le choix du rapport. Le service ne connaît que
 * l'interface RapportSimulation, jamais les classes concrètes.
 */
@Component
public class RapportSimulationFactory {
    private final RapportSimulation rapport;

    public RapportSimulationFactory(@Qualifier("rapportSimulationEnteteDecorator") RapportSimulation rapport) {
        this.rapport = rapport;
    }

    public RapportSimulation creer() {
        return rapport;
    }
}
