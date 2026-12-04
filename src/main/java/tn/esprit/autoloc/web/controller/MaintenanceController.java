package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.web.dto.MaintenanceDto;
import tn.esprit.autoloc.web.mapper.MaintenanceMapper;

@RestController
@RequestMapping("/maintenances")
@Tag(name = "Maintenances")
public class MaintenanceController extends GenericCrudController<Maintenance, MaintenanceDto> {
    public MaintenanceController(IMaintenanceService service, MaintenanceMapper mapper) {
        super(service, mapper);
    }
}
