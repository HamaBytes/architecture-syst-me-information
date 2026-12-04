package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.PaiementDto;
import tn.esprit.autoloc.web.mapper.PaiementMapper;

import java.util.List;

@RestController
@RequestMapping("/paiements")
@Tag(name = "Paiements", description = "Consultation en lecture seule des paiements")
public class PaiementController {
    private final IPaiementService service;
    private final PaiementMapper mapper;

    public PaiementController(IPaiementService service, PaiementMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Lister les paiements")
    public List<PaiementDto> findAll() {
        return mapper.toDtoList(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un paiement")
    public PaiementDto findById(@PathVariable Long id) {
        return mapper.toDto(service.findById(id));
    }
}
