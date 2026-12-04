package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Equipment;
import tn.esprit.autoloc.service.IEquipmentService;
import tn.esprit.autoloc.web.dto.EquipmentDto;
import tn.esprit.autoloc.web.mapper.EquipmentMapper;

@RestController
@RequestMapping("/equipments")
@Tag(name = "Equipments")
public class EquipmentController extends GenericCrudController<Equipment, EquipmentDto> {
    public EquipmentController(IEquipmentService service, EquipmentMapper mapper) {
        super(service, mapper);
    }
}
