package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MaintenanceServiceTests {
    private IMaintenanceRepository repository;
    private MaintenanceServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(IMaintenanceRepository.class);
        service = new MaintenanceServiceImpl(repository);
    }

    @Test
    void createSavesValidMaintenance() {
        Maintenance maintenance = validMaintenance();
        when(repository.save(maintenance)).thenReturn(maintenance);

        assertSame(maintenance, service.create(maintenance));
    }

    @Test
    void createRejectsMaintenanceWithId() {
        Maintenance maintenance = validMaintenance();
        maintenance.setIdMaintenance(4L);

        assertThrows(IllegalArgumentException.class, () -> service.create(maintenance));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsMaintenanceWithoutDescription() {
        Maintenance maintenance = validMaintenance();
        maintenance.setDescription("");

        assertThrows(IllegalArgumentException.class, () -> service.create(maintenance));
        verify(repository, never()).save(any());
    }

    @Test
    void checkRejectsMissingDates() {
        Maintenance withoutStart = validMaintenance();
        withoutStart.setDateDebut(null);
        Maintenance withoutEnd = validMaintenance();
        withoutEnd.setDateFin(null);

        assertTrue(service.check(validMaintenance(), true));
        assertFalse(service.check(withoutStart, true));
        assertFalse(service.check(withoutEnd, true));
        assertFalse(service.check(null, true));
    }

    @Test
    void findByIdReturnsMaintenance() {
        Maintenance maintenance = validMaintenance();
        when(repository.findById(4L)).thenReturn(Optional.of(maintenance));

        assertSame(maintenance, service.findById(4L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Maintenance> maintenances = List.of(validMaintenance());
        when(repository.findAll()).thenReturn(maintenances);

        assertEquals(maintenances, service.findAll());
    }

    @Test
    void updateCopiesFieldsOnExistingMaintenance() {
        Maintenance existing = validMaintenance();
        existing.setIdMaintenance(4L);
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(8L);
        Maintenance changes = validMaintenance();
        changes.setDescription("Changement des pneus");
        changes.setDateFin(LocalDate.of(2026, 4, 20));
        changes.setVehicule(vehicule);
        when(repository.findById(4L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Maintenance updated = service.update(4L, changes);

        assertEquals(4L, updated.getIdMaintenance());
        assertEquals("Changement des pneus", updated.getDescription());
        assertEquals(LocalDate.of(2026, 4, 20), updated.getDateFin());
        assertSame(vehicule, updated.getVehicule());
    }

    @Test
    void deleteByIdRemovesExistingMaintenance() {
        when(repository.existsById(4L)).thenReturn(true);

        service.deleteById(4L);

        verify(repository).deleteById(4L);
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(repository.existsById(9L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(9L));
        verify(repository, never()).deleteById(any());
    }

    private Maintenance validMaintenance() {
        Maintenance maintenance = new Maintenance();
        maintenance.setDateDebut(LocalDate.of(2026, 4, 10));
        maintenance.setDateFin(LocalDate.of(2026, 4, 12));
        maintenance.setDescription("Vidange");
        return maintenance;
    }
}
