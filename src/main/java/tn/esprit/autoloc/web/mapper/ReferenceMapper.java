package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IVehiculeService;

/**
 * Résout les identifiants reçus dans les DTO en entités, en passant par les services
 * (un identifiant inconnu donne une 404). Utilisé par les mappers MapStruct ({@code uses}).
 */
@Component
public class ReferenceMapper {
    private final IAgenceService agenceService;
    private final IVehiculeService vehiculeService;
    private final IClientService clientService;
    private final IContratService contratService;

    public ReferenceMapper(IAgenceService agenceService,
                           IVehiculeService vehiculeService,
                           IClientService clientService,
                           IContratService contratService) {
        this.agenceService = agenceService;
        this.vehiculeService = vehiculeService;
        this.clientService = clientService;
        this.contratService = contratService;
    }

    public Agence toAgence(Long idAgence) {
        return idAgence == null ? null : agenceService.findById(idAgence);
    }

    public Vehicule toVehicule(Long idVehicule) {
        return idVehicule == null ? null : vehiculeService.findById(idVehicule);
    }

    public Client toClient(Long idClient) {
        return idClient == null ? null : clientService.findById(idClient);
    }

    public Contrat toContrat(Long idContrat) {
        return idContrat == null ? null : contratService.findById(idContrat);
    }
}
