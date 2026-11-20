package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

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

class ReservationServiceTests {
    private IReservationRepository repository;
    private ReservationServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(IReservationRepository.class);
        service = new ReservationServiceImpl(repository);
    }

    @Test
    void createSavesValidReservation() {
        Reservation reservation = validReservation();
        when(repository.save(reservation)).thenReturn(reservation);

        assertSame(reservation, service.create(reservation));
    }

    @Test
    void createRejectsReservationWithId() {
        Reservation reservation = validReservation();
        reservation.setIdReservation(6L);

        assertThrows(IllegalArgumentException.class, () -> service.create(reservation));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsReservationWithoutStatus() {
        Reservation reservation = validReservation();
        reservation.setStatut(null);

        assertThrows(IllegalArgumentException.class, () -> service.create(reservation));
        verify(repository, never()).save(any());
    }

    @Test
    void checkRejectsMissingDates() {
        Reservation withoutStart = validReservation();
        withoutStart.setDateDebut(null);
        Reservation withoutEnd = validReservation();
        withoutEnd.setDateFin(null);

        assertTrue(service.check(validReservation(), true));
        assertFalse(service.check(withoutStart, true));
        assertFalse(service.check(withoutEnd, true));
        assertFalse(service.check(null, true));
    }

    @Test
    void findByIdReturnsReservation() {
        Reservation reservation = validReservation();
        when(repository.findById(6L)).thenReturn(Optional.of(reservation));

        assertSame(reservation, service.findById(6L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Reservation> reservations = List.of(validReservation(), validReservation());
        when(repository.findAll()).thenReturn(reservations);

        assertEquals(reservations, service.findAll());
    }

    @Test
    void updateCopiesFieldsAndRelationsOnExistingReservation() {
        Reservation existing = validReservation();
        existing.setIdReservation(6L);
        Client client = new Client();
        Vehicule vehicule = new Vehicule();
        Contrat contrat = new Contrat();
        Reservation changes = validReservation();
        changes.setStatut(StatutReservation.CONFIRMEE);
        changes.setClient(client);
        changes.setVehicule(vehicule);
        changes.setContrat(contrat);
        when(repository.findById(6L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Reservation updated = service.update(6L, changes);

        assertEquals(6L, updated.getIdReservation());
        assertEquals(StatutReservation.CONFIRMEE, updated.getStatut());
        assertSame(client, updated.getClient());
        assertSame(vehicule, updated.getVehicule());
        assertSame(contrat, updated.getContrat());
    }

    @Test
    void updateRejectsInvalidReservation() {
        Reservation changes = validReservation();
        changes.setDateFin(null);
        when(repository.findById(6L)).thenReturn(Optional.of(validReservation()));

        assertThrows(IllegalArgumentException.class, () -> service.update(6L, changes));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteByIdRemovesExistingReservation() {
        when(repository.existsById(6L)).thenReturn(true);

        service.deleteById(6L);

        verify(repository).deleteById(6L);
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(repository.existsById(9L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(9L));
        verify(repository, never()).deleteById(any());
    }

    private Reservation validReservation() {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.of(2026, 6, 1));
        reservation.setDateFin(LocalDate.of(2026, 6, 5));
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        return reservation;
    }
}
