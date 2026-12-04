package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientDto;
import tn.esprit.autoloc.web.mapper.ClientMapper;

@RestController
@RequestMapping("/clients")
@Tag(name = "Clients")
public class ClientController extends GenericCrudController<Client, ClientDto> {
    public ClientController(IClientService service, ClientMapper mapper) {
        super(service, mapper);
    }
}
