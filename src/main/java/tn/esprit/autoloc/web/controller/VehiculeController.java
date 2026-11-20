package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;

@RestController
@RequestMapping("/vehicules")
@Tag(name = "Vehicules")
public class VehiculeController extends GenericCrudController<Vehicule> {
    private final IVehiculeService vehiculeService;

    public VehiculeController(IVehiculeService service) {
        super(service);
        this.vehiculeService = service;
    }

    @PutMapping("/{id}/desaffecter-agence")
    @Operation(summary = "Désaffecter un véhicule de son agence",
            description = "Le véhicule est conservé, sans agence parente.")
    public ResponseEntity<Void> desaffecterAgence(@PathVariable Long id) {
        vehiculeService.desaffecterAgence(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{idVehicule}/agences/{idAgence}")
    @Operation(summary = "Affecter une agence à un véhicule")
    public Vehicule affecterAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        return vehiculeService.affecterAgence(idVehicule, idAgence);
    }

    @PutMapping("/{idVehicule}/equipments/{idEquipment}")
    @Operation(summary = "Affecter un équipement à un véhicule")
    public Vehicule affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipment) {
        return vehiculeService.affecterEquipement(idVehicule, idEquipment);
    }
}
