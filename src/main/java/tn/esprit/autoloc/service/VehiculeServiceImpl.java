package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipment;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipmentRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.strategy.OffreStrategy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {
    private final Map<String, OffreStrategy> strategies;
    private final IAgenceRepository agenceRepository;
    private final IEquipmentRepository equipmentRepository;

    /**
     * Spring injecte toutes les stratégies déclarées @Component("nom") dans la Map,
     * indexées par le nom du bean (= VehiculeOffre#getBeanName()) : ajouter une offre ne modifie pas ce service (OCP).
     */
    public VehiculeServiceImpl(
            IVehiculeRepository repository,
            Map<String, OffreStrategy> strategies,
            IAgenceRepository agenceRepository,
            IEquipmentRepository equipmentRepository) {
        super(repository);
        this.strategies = strategies;
        this.agenceRepository = agenceRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Override
    protected String getEntityName() {
        return "Vehicule";
    }

    @Override
    protected Long getId(Vehicule vehicule) {
        return vehicule.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule target, Vehicule source) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        target.setAgence(source.getAgence());
        // Les équipements ne sont pas écrasés : ils s'affectent avec affecterEquipement (Chap. 9).
    }

    @Override
    public boolean check(Vehicule vehicule, boolean isNew) {
        return vehicule != null
                && Utils.isNotEmpty(vehicule.getImmatriculation())
                && Utils.isNotEmpty(vehicule.getMarque())
                && Utils.isNotEmpty(vehicule.getModele())
                && vehicule.getCategorie() != null
                && vehicule.getTarifJournalier() != null
                && vehicule.getStatut() != null;
    }

    @Override
    public double calculTarif(Vehicule vehicule, int nombreJours, VehiculeOffre offre) {
        if (vehicule == null || vehicule.getTarifJournalier() == null) {
            throw new IllegalArgumentException("Le véhicule et son tarif journalier sont obligatoires.");
        }
        if (nombreJours <= 0) {
            throw new IllegalArgumentException("Le nombre de jours doit être positif.");
        }
        if (offre == null) {
            throw new IllegalArgumentException("L'offre est obligatoire.");
        }
        OffreStrategy strategy = strategies.get(offre.getBeanName());
        if (strategy == null) {
            throw new IllegalArgumentException("Aucune stratégie n'est définie pour l'offre " + offre + ".");
        }
        return strategy.calculer(vehicule, nombreJours);
    }

    /**
     * Chap. 9 Q1 : le véhicule est propriétaire de la relation (il porte la clé id_agence).
     * Dans une transaction, il suffit de mettre l'agence à null : Hibernate fait la mise à jour.
     */
    @Override
    @Transactional
    public void desaffecterAgence(Long idVehicule) {
        findById(idVehicule).setAgence(null);
    }

    /** Chap. 9 Q4 : affectation faite sur le côté propriétaire (Vehicule). */
    @Override
    @Transactional
    public Vehicule affecterAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = findById(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
        vehicule.setAgence(agence);
        return vehicule;
    }

    /** Chap. 9 Q6 : ManyToMany dont Vehicule est propriétaire (il déclare la table de jointure). */
    @Override
    @Transactional
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipment) {
        Vehicule vehicule = findById(idVehicule);
        Equipment equipment = equipmentRepository.findById(idEquipment)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment", idEquipment));
        if (!vehicule.getEquipments().contains(equipment)) {
            vehicule.getEquipments().add(equipment);
        }
        return vehicule;
    }

    @Override
    public List<Vehicule> findByTarifMin(BigDecimal tarif) {
        return ((IVehiculeRepository) repository)
                .findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarif);
    }

    @Override
    public Vehicule findByImmatriculation(String immatriculation) {
        return ((IVehiculeRepository) repository).findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", "l'immatriculation ", immatriculation));
    }

    @Override
    public List<Vehicule> findByEffectifAgenceMin(Integer effectif) {
        return ((IVehiculeRepository) repository).findByEffectifAgenceMin(effectif);
    }

    @Override
    public List<String> findMarques() {
        return ((IVehiculeRepository) repository).findMarques();
    }

    @Override
    public List<Vehicule> findTarifSuperieurMoyenne() {
        return ((IVehiculeRepository) repository).findTarifSuperieurMoyenne();
    }
}
