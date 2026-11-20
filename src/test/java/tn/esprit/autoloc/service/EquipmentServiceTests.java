package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Equipment;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipmentRepository;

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

class EquipmentServiceTests {
    private IEquipmentRepository repository;
    private EquipmentServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(IEquipmentRepository.class);
        service = new EquipmentServiceImpl(repository);
    }

    @Test
    void createSavesValidEquipment() {
        Equipment equipment = equipment("GPS");
        when(repository.save(equipment)).thenReturn(equipment);

        assertSame(equipment, service.create(equipment));
    }

    @Test
    void createRejectsEquipmentWithId() {
        Equipment equipment = equipment("GPS");
        equipment.setIdEquipment(7L);

        assertThrows(IllegalArgumentException.class, () -> service.create(equipment));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsEquipmentWithoutLabel() {
        Equipment equipment = equipment(" ");

        assertThrows(IllegalArgumentException.class, () -> service.create(equipment));
        verify(repository, never()).save(any());
    }

    @Test
    void checkRequiresLabel() {
        assertTrue(service.check(equipment("Siège bébé"), true));
        assertFalse(service.check(equipment(null), true));
        assertFalse(service.check(null, true));
    }

    @Test
    void findByIdReturnsEquipment() {
        Equipment equipment = equipment("GPS");
        when(repository.findById(7L)).thenReturn(Optional.of(equipment));

        assertSame(equipment, service.findById(7L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Equipment> equipments = List.of(equipment("GPS"), equipment("Wifi"));
        when(repository.findAll()).thenReturn(equipments);

        assertEquals(equipments, service.findAll());
    }

    @Test
    void updateCopiesLabelOnExistingEquipment() {
        Equipment existing = equipment("GPS");
        existing.setIdEquipment(7L);
        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Equipment updated = service.update(7L, equipment("GPS intégré"));

        assertEquals(7L, updated.getIdEquipment());
        assertEquals("GPS intégré", updated.getLibelle());
    }

    @Test
    void deleteByIdRemovesExistingEquipment() {
        when(repository.existsById(7L)).thenReturn(true);

        service.deleteById(7L);

        verify(repository).deleteById(7L);
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(repository.existsById(9L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(9L));
        verify(repository, never()).deleteById(any());
    }

    private Equipment equipment(String libelle) {
        Equipment equipment = new Equipment();
        equipment.setLibelle(libelle);
        return equipment;
    }
}
