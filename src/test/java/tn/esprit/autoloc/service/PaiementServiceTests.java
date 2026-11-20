package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PaiementServiceTests {
    private IPaiementRepository repository;
    private PaiementServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(IPaiementRepository.class);
        service = new PaiementServiceImpl(repository);
    }

    @Test
    void findByIdReturnsPaiement() {
        Paiement paiement = paiement(new BigDecimal("120.00"), ModePaiement.CARTE);
        when(repository.findById(2L)).thenReturn(Optional.of(paiement));

        assertSame(paiement, service.findById(2L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
        assertTrue(exception.getMessage().contains("Paiement"));
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Paiement> paiements = List.of(
                paiement(new BigDecimal("120.00"), ModePaiement.CARTE),
                paiement(new BigDecimal("80.00"), ModePaiement.ESPECES));
        when(repository.findAll()).thenReturn(paiements);

        assertEquals(paiements, service.findAll());
    }

    @Test
    void findAllReturnsEmptyListWhenNoPaiement() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.findAll().isEmpty());
    }

    private Paiement paiement(BigDecimal montant, ModePaiement mode) {
        Paiement paiement = new Paiement();
        paiement.setMontant(montant);
        paiement.setModePaiement(mode);
        paiement.setDatePaiement(LocalDate.of(2026, 5, 2));
        return paiement;
    }
}
