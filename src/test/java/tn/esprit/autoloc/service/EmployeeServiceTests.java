package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employee;
import tn.esprit.autoloc.domain.RoleEmployee;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeeRepository;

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

class EmployeeServiceTests {
    private IEmployeeRepository repository;
    private EmployeeServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(IEmployeeRepository.class);
        service = new EmployeeServiceImpl(repository);
    }

    @Test
    void createSavesValidEmployee() {
        Employee employee = validEmployee();
        when(repository.save(employee)).thenReturn(employee);

        assertSame(employee, service.create(employee));
    }

    @Test
    void createRejectsEmployeeWithId() {
        Employee employee = validEmployee();
        employee.setIdEmployee(5L);

        assertThrows(IllegalArgumentException.class, () -> service.create(employee));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsEmployeeWithoutRole() {
        Employee employee = validEmployee();
        employee.setRole(null);

        assertThrows(IllegalArgumentException.class, () -> service.create(employee));
        verify(repository, never()).save(any());
    }

    @Test
    void checkRejectsMissingRequiredFields() {
        Employee employee = validEmployee();
        employee.setPrenom("");

        assertTrue(service.check(validEmployee(), true));
        assertFalse(service.check(employee, true));
        assertFalse(service.check(null, true));
    }

    @Test
    void findByIdReturnsEmployee() {
        Employee employee = validEmployee();
        when(repository.findById(5L)).thenReturn(Optional.of(employee));

        assertSame(employee, service.findById(5L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Employee> employees = List.of(validEmployee(), validEmployee());
        when(repository.findAll()).thenReturn(employees);

        assertEquals(employees, service.findAll());
    }

    @Test
    void updateCopiesFieldsOnExistingEmployee() {
        Employee existing = validEmployee();
        existing.setIdEmployee(5L);
        Agence agence = new Agence();
        agence.setIdAgence(2L);
        Employee changes = validEmployee();
        changes.setRole(RoleEmployee.MANAGER);
        changes.setAgence(agence);
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Employee updated = service.update(5L, changes);

        assertEquals(5L, updated.getIdEmployee());
        assertEquals(RoleEmployee.MANAGER, updated.getRole());
        assertSame(agence, updated.getAgence());
    }

    @Test
    void updateRejectsInvalidEmployee() {
        Employee changes = validEmployee();
        changes.setNom(null);
        when(repository.findById(5L)).thenReturn(Optional.of(validEmployee()));

        assertThrows(IllegalArgumentException.class, () -> service.update(5L, changes));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteByIdRemovesExistingEmployee() {
        when(repository.existsById(5L)).thenReturn(true);

        service.deleteById(5L);

        verify(repository).deleteById(5L);
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(repository.existsById(9L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(9L));
        verify(repository, never()).deleteById(any());
    }

    private Employee validEmployee() {
        Employee employee = new Employee();
        employee.setNom("Gharbi");
        employee.setPrenom("Amel");
        employee.setRole(RoleEmployee.AGENT);
        return employee;
    }
}
