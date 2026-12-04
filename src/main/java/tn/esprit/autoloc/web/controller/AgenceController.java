package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.IAgenceEmployeService;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IAgenceSimulation;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("/agences")
@Tag(name = "Agences", description = "Gestion des agences de location")
public class AgenceController {
    private final IAgenceService agenceService;
    private final IAgenceSimulation agenceSimulation;
    private final IAgenceEmployeService agenceEmployeService;
    private final AgenceMapper agenceMapper;

    // ISP / DIP : le contrôleur dépend d'abstractions ciblées ; il n'échange que des DTO (MapStruct).
    public AgenceController(IAgenceService agenceService,
                            IAgenceSimulation agenceSimulation,
                            IAgenceEmployeService agenceEmployeService,
                            AgenceMapper agenceMapper) {
        this.agenceService = agenceService;
        this.agenceSimulation = agenceSimulation;
        this.agenceEmployeService = agenceEmployeService;
        this.agenceMapper = agenceMapper;
    }

    @GetMapping
    @Operation(summary = "Lister les agences", description = "Retourne toutes les agences.")
    public List<AgenceDto> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une agence", description = "Retourne une agence à partir de son identifiant.")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    public AgenceDto findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Ajouter une agence", description = "Crée une agence sans identifiant fourni.")
    @ApiResponse(responseCode = "201", description = "Agence créée")
    @ApiResponse(responseCode = "400", description = "Agence invalide")
    public ResponseEntity<AgenceDto> create(@Valid @RequestBody AgenceDto agence) {
        Agence created = agenceService.create(agenceMapper.toEntity(agence));
        return ResponseEntity.status(HttpStatus.CREATED).body(agenceMapper.toDto(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une agence", description = "Met à jour les informations de l'agence.")
    @ApiResponse(responseCode = "200", description = "Agence modifiée")
    @ApiResponse(responseCode = "400", description = "Agence invalide")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    public AgenceDto update(@PathVariable Long id, @Valid @RequestBody AgenceDto agence) {
        return agenceMapper.toDto(agenceService.update(id, agenceMapper.toEntity(agence)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une agence", description = "Supprime l'agence après désaffectation de ses véhicules.")
    @ApiResponse(responseCode = "204", description = "Agence supprimée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        agenceService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/simuler")
    @Operation(summary = "Simuler le coût des véhicules d'une agence")
    public String simuler(
            @PathVariable Long id,
            @Parameter(description = "Nombre de jours de location") @RequestParam int nombreJours,
            @Parameter(description = "Type d'offre") @RequestParam VehiculeOffre offre) {
        Agence agence = agenceService.findById(id);
        return agenceSimulation.simuler(agence, nombreJours, offre);
    }

    @PutMapping("/{id}/employes")
    @Operation(summary = "Mettre à jour une agence et lui ajouter des employés",
            description = "Met à jour l'agence, insère les employés imbriqués puis met à jour l'effectif (transactionnel).")
    @ApiResponse(responseCode = "200", description = "Agence et employés enregistrés")
    @ApiResponse(responseCode = "400", description = "Agence ou employé invalide : rien n'est enregistré")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    public AgenceDto ajouterEmployes(@PathVariable Long id, @Valid @RequestBody AgenceDto agence) {
        return agenceMapper.toDto(agenceEmployeService.ajouterEmployes(id, agenceMapper.toEntity(agence)));
    }

    // GET /api/agences/adresse?adresse=Tunis
    @GetMapping("/adresse")
    @Operation(summary = "Rechercher les agences par une partie de l'adresse")
    public List<AgenceDto> findByAdresse(@RequestParam String adresse) {
        return agenceMapper.toDtoList(agenceService.findByAdresse(adresse));
    }

    @PostMapping("/FindByNom")
    @Operation(summary = "Simuler le coût des véhicules d'une agence")
    public AgenceDto simuler(@RequestParam String nom) {
        return agenceMapper.toDto(agenceService.findByNom(nom));

    }
}
