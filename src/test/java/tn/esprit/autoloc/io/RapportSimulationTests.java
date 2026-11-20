package tn.esprit.autoloc.io;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RapportSimulationTests {
    private final Logger logger = (Logger) LoggerFactory.getLogger(RapportSimulationEnteteDecorator.class);
    private final ListAppender<ILoggingEvent> logs = new ListAppender<>();

    @BeforeEach
    void captureLogs() {
        logs.start();
        logger.addAppender(logs);
    }

    @AfterEach
    void releaseLogs() {
        logger.detachAppender(logs);
    }

    @Test
    void decoratorLogsAgencyHeaderAndReturnsTotalWithOffer() {
        Agence agence = new Agence();
        agence.setIdAgence(4L);
        agence.setNom("Agence Ariana");
        agence.setTelephone("71000000");

        RapportSimulation rapport = new RapportSimulationEnteteDecorator(new RapportSimulationTotal());
        String report = rapport.generer(agence, 2, VehiculeOffre.WEEKEND, 160.0);

        assertEquals("Total des tarifs (2 jours, WEEKEND) : 160.00", report);
        assertTrue(logs.list.stream()
                .anyMatch(event -> event.getFormattedMessage().equals("Agence 4 | Agence Ariana | 71000000")));
    }
}
