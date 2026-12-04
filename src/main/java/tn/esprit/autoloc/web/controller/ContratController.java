package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDto;
import tn.esprit.autoloc.web.mapper.ContratMapper;

@RestController
@RequestMapping("/contrats")
@Tag(name = "Contrats")
public class ContratController extends GenericCrudController<Contrat, ContratDto> {
    public ContratController(IContratService service, ContratMapper mapper) {
        super(service, mapper);
    }
}
