package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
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

class ContratServiceTests {
    private IContratRepository repository;
    private ContratServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(IContratRepository.class);
        service = new ContratServiceImpl(repository);
    }

    @Test
    void createSavesValidContrat() {
        Contrat contrat = validContrat();
        when(repository.save(contrat)).thenReturn(contrat);

        assertSame(contrat, service.create(contrat));
    }

    @Test
    void createRejectsContratWithId() {
        Contrat contrat = validContrat();
        contrat.setIdContrat(3L);

        assertThrows(IllegalArgumentException.class, () -> service.create(contrat));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsContratWithoutAmount() {
        Contrat contrat = validContrat();
        contrat.setMontantTotal(null);

        assertThrows(IllegalArgumentException.class, () -> service.create(contrat));
        verify(repository, never()).save(any());
    }

    @Test
    void checkRejectsMissingRequiredFields() {
        Contrat contrat = validContrat();
        contrat.setValide(null);

        assertTrue(service.check(validContrat(), true));
        assertFalse(service.check(contrat, true));
        assertFalse(service.check(null, true));
    }

    @Test
    void findByIdReturnsContrat() {
        Contrat contrat = validContrat();
        when(repository.findById(3L)).thenReturn(Optional.of(contrat));

        assertSame(contrat, service.findById(3L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Contrat> contrats = List.of(validContrat());
        when(repository.findAll()).thenReturn(contrats);

        assertEquals(contrats, service.findAll());
    }

    @Test
    void updateCopiesFieldsOnExistingContrat() {
        Contrat existing = validContrat();
        existing.setIdContrat(3L);
        Contrat changes = validContrat();
        changes.setMontantTotal(new BigDecimal("750.00"));
        changes.setValide(false);
        when(repository.findById(3L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Contrat updated = service.update(3L, changes);

        assertEquals(3L, updated.getIdContrat());
        assertEquals(new BigDecimal("750.00"), updated.getMontantTotal());
        assertFalse(updated.getValide());
    }

    @Test
    void updateThrowsWhenMissing() {
        Contrat changes = validContrat();
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.update(9L, changes));
    }

    @Test
    void deleteByIdRemovesExistingContrat() {
        when(repository.existsById(3L)).thenReturn(true);

        service.deleteById(3L);

        verify(repository).deleteById(3L);
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(repository.existsById(9L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(9L));
        verify(repository, never()).deleteById(any());
    }

    private Contrat validContrat() {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(LocalDate.of(2026, 3, 1));
        contrat.setMontantTotal(new BigDecimal("500.00"));
        contrat.setValide(true);
        return contrat;
    }
}
