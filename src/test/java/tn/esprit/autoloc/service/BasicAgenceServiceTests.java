package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BasicAgenceServiceTests {
    private IAgenceRepository repository;
    private BasicAgenceServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(IAgenceRepository.class);
        service = new BasicAgenceServiceImpl(repository);
    }

    @Test
    void basicServiceNoLongerExposesSimulation() {
        // ISP / LSP : l'implémentation basique n'est plus contrainte d'implémenter simuler()
        assertFalse(IAgenceSimulation.class.isAssignableFrom(BasicAgenceServiceImpl.class));
    }

    @Test
    void createOnlyRequiresNameAndPhone() {
        Agence agence = new Agence();
        agence.setNom("Agence Tunis");
        agence.setTelephone("71000000");
        when(repository.save(agence)).thenReturn(agence);

        assertSame(agence, service.create(agence));
    }

    @Test
    void createRejectsAnExistingId() {
        Agence agence = new Agence();
        agence.setIdAgence(5L);
        agence.setNom("Agence Tunis");
        agence.setTelephone("71000000");

        assertThrows(IllegalArgumentException.class, () -> service.create(agence));
        verify(repository, never()).save(any(Agence.class));
    }

    @Test
    void checkRejectsNullAgencyWithoutNullPointerException() {
        assertFalse(service.check(null, true));
    }

    @Test
    void deleteDoesNotLoadAgencyAndFailsWhenMissing() {
        when(repository.existsById(7L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(7L));
        verify(repository, never()).findById(7L);
    }
}
