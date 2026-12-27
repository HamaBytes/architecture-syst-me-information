package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipment;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipmentRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.strategy.LongueDureeOffreStrategy;
import tn.esprit.autoloc.service.strategy.StandardOffreStrategy;
import tn.esprit.autoloc.service.strategy.WeekendOffreStrategy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VehiculeServiceTests {
    private VehiculeServiceImpl service;
    private IVehiculeRepository vehiculeRepository;
    private IAgenceRepository agenceRepository;
    private IEquipmentRepository equipmentRepository;

    @BeforeEach
    void setUp() {
        vehiculeRepository = mock(IVehiculeRepository.class);
        agenceRepository = mock(IAgenceRepository.class);
        equipmentRepository = mock(IEquipmentRepository.class);
        // Même Map que celle construite par Spring à partir des @Component("nom")
        service = new VehiculeServiceImpl(
                vehiculeRepository,
                Map.of("standard", new StandardOffreStrategy(),
                        "weekend", new WeekendOffreStrategy(),
                        "longueDuree", new LongueDureeOffreStrategy()),
                agenceRepository,
                equipmentRepository);
    }

    @Test
    void calculTarifUsesBaseDailyPrice() {
        assertEquals(300.0, service.calculTarif(vehicule(100), 3, VehiculeOffre.STANDARD));
    }

    @Test
    void calculTarifAppliesWeekendDiscount() {
        assertEquals(240.0, service.calculTarif(vehicule(100), 3, VehiculeOffre.WEEKEND));
    }

    @Test
    void calculTarifAppliesLongTermDiscountAndThresholdDiscount() {
        assertEquals(2137.5, service.calculTarif(vehicule(1000), 3, VehiculeOffre.LONGUE_DUREE));
    }

    @Test
    void calculTarifDoesNotApplyThresholdDiscountBelowTwoThousand() {
        assertEquals(1500.0, service.calculTarif(vehicule(1000), 2, VehiculeOffre.LONGUE_DUREE));
    }

    @Test
    void calculTarifRejectsInvalidDayCount() {
        Vehicule vehicule = vehicule(100);
        assertThrows(IllegalArgumentException.class,
                () -> service.calculTarif(vehicule, 0, VehiculeOffre.STANDARD));
    }

    @Test
    void desaffecterAgenceKeepsVehicleWithoutParent() {
        Vehicule vehicule = vehicule(100);
        vehicule.setAgence(new Agence());
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));

        service.desaffecterAgence(1L);

        assertNull(vehicule.getAgence());
    }

    @Test
    void affecterAgenceSetsAgencyOnOwningSide() {
        Vehicule vehicule = vehicule(100);
        Agence agence = new Agence();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));

        assertSame(agence, service.affecterAgence(1L, 2L).getAgence());
    }

    @Test
    void affecterAgenceRejectsUnknownAgency() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule(100)));
        when(agenceRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.affecterAgence(1L, 9L));
    }

    @Test
    void affecterEquipementAddsEquipmentToVehicle() {
        Vehicule vehicule = vehicule(100);
        Equipment gps = new Equipment();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipmentRepository.findById(3L)).thenReturn(Optional.of(gps));

        assertTrue(service.affecterEquipement(1L, 3L).getEquipments().contains(gps));
    }

    // Question 10
    @Test
    void findByImmatriculationReturnsVehicle() {
        Vehicule vehicule = vehicule(100);
        when(vehiculeRepository.findByImmatriculation("123TU4567")).thenReturn(Optional.of(vehicule));

        assertSame(vehicule, service.findByImmatriculation("123TU4567"));
    }

    // Question 10
    @Test
    void findByImmatriculationThrowsWhenMissing() {
        when(vehiculeRepository.findByImmatriculation("000TU0000")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findByImmatriculation("000TU0000"));
    }

    // Question 11
    @Test
    void findByEffectifAgenceMinDelegatesToRepository() {
        Vehicule vehicule = vehicule(100);
        when(vehiculeRepository.findByEffectifAgenceMin(5)).thenReturn(List.of(vehicule));

        assertEquals(List.of(vehicule), service.findByEffectifAgenceMin(5));
    }

    // Question 12
    @Test
    void findMarquesDelegatesToRepository() {
        when(vehiculeRepository.findMarques()).thenReturn(List.of("Kia", "Peugeot"));

        assertEquals(List.of("Kia", "Peugeot"), service.findMarques());
    }

    // Question 13
    @Test
    void findTarifSuperieurMoyenneDelegatesToRepository() {
        List<Vehicule> vehicules = List.of(vehicule(200), vehicule(150));
        when(vehiculeRepository.findTarifSuperieurMoyenne()).thenReturn(vehicules);

        assertEquals(vehicules, service.findTarifSuperieurMoyenne());
    }

    private static Vehicule vehicule(double tarifJournalier) {
        Vehicule vehicule = new Vehicule();
        vehicule.setTarifJournalier(BigDecimal.valueOf(tarifJournalier));
        return vehicule;
    }
}
