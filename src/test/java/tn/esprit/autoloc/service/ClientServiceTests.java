package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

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

class ClientServiceTests {
    private IClientRepository repository;
    private ClientServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(IClientRepository.class);
        service = new ClientServiceImpl(repository);
    }

    @Test
    void createSavesValidClient() {
        Client client = validClient();
        when(repository.save(client)).thenReturn(client);

        assertSame(client, service.create(client));
        verify(repository).save(client);
    }

    @Test
    void createRejectsClientWithId() {
        Client client = validClient();
        client.setIdClient(1L);

        assertThrows(IllegalArgumentException.class, () -> service.create(client));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsClientWithoutEmail() {
        Client client = validClient();
        client.setEmail(" ");

        assertThrows(IllegalArgumentException.class, () -> service.create(client));
        verify(repository, never()).save(any());
    }

    @Test
    void checkRejectsMissingRequiredFields() {
        Client client = validClient();
        client.setDateInscription(null);

        assertTrue(service.check(validClient(), true));
        assertFalse(service.check(client, true));
        assertFalse(service.check(null, true));
    }

    @Test
    void findByIdReturnsClient() {
        Client client = validClient();
        when(repository.findById(1L)).thenReturn(Optional.of(client));

        assertSame(client, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Client> clients = List.of(validClient(), validClient());
        when(repository.findAll()).thenReturn(clients);

        assertEquals(clients, service.findAll());
    }

    @Test
    void updateCopiesFieldsOnExistingClient() {
        Client existing = validClient();
        existing.setIdClient(1L);
        Client changes = validClient();
        changes.setNom("Trabelsi");
        changes.setEmail("trabelsi@mail.tn");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Client updated = service.update(1L, changes);

        assertEquals(1L, updated.getIdClient());
        assertEquals("Trabelsi", updated.getNom());
        assertEquals("trabelsi@mail.tn", updated.getEmail());
    }

    @Test
    void updateRejectsInvalidClient() {
        Client changes = validClient();
        changes.setNom(null);
        when(repository.findById(1L)).thenReturn(Optional.of(validClient()));

        assertThrows(IllegalArgumentException.class, () -> service.update(1L, changes));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteByIdRemovesExistingClient() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(repository.existsById(9L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(9L));
        verify(repository, never()).deleteById(any());
    }

    private Client validClient() {
        Client client = new Client();
        client.setNom("Ben Ali");
        client.setPrenom("Sami");
        client.setEmail("sami@mail.tn");
        client.setTelephone("22000000");
        client.setNumPermis("P-12345");
        client.setDateInscription(LocalDate.of(2026, 1, 15));
        return client;
    }
}
