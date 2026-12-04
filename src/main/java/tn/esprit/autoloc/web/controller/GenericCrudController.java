package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tn.esprit.autoloc.service.IGenericService;
import tn.esprit.autoloc.web.mapper.GenericMapper;

import java.util.List;

/**
 * CRUD générique : l'API reçoit et renvoie des DTO validés (@Valid), jamais les entités JPA.
 *
 * @param <E> entité JPA
 * @param <D> DTO exposé
 */
public abstract class GenericCrudController<E, D> {
    private final IGenericService<E, Long> service;
    private final GenericMapper<E, D> mapper;

    protected GenericCrudController(IGenericService<E, Long> service, GenericMapper<E, D> mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List all resources")
    public List<D> findAll() {
        return mapper.toDtoList(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a resource by its identifier")
    public D findById(@PathVariable Long id) {
        return mapper.toDto(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create a resource")
    public ResponseEntity<D> create(@Valid @RequestBody D dto) {
        E created = service.create(mapper.toEntity(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a resource")
    public D update(@PathVariable Long id, @Valid @RequestBody D dto) {
        return mapper.toDto(service.update(id, mapper.toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a resource")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
