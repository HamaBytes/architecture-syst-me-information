package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employee;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultiChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.RapportSimulationFactory;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService, IAgenceSimulation, IAgenceEmployeService {
    private final IVehiculeRepository vehiculeRepository;
    private final IVehiculeService vehiculeService;
    private final IEmployeeService employeeService;
    private final RapportSimulationFactory rapportFactory;

    public AgenceServiceImpl(
            IAgenceRepository agenceRepository,
            IVehiculeRepository vehiculeRepository,
            IVehiculeService vehiculeService,
            IEmployeeService employeeService,
            RapportSimulationFactory rapportFactory) {
        super(agenceRepository);
        this.vehiculeRepository = vehiculeRepository;
        this.vehiculeService = vehiculeService;
        this.employeeService = employeeService;
        this.rapportFactory = rapportFactory;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence target, Agence source) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return agence != null
                && Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getVille())
                && Utils.isNotEmpty(agence.getAdresse())
                && Utils.isNotEmpty(agence.getTelephone());
    }

    /**
     * Désaffecte les véhicules et les employés avant de supprimer l'agence
     * (pas de suppression en cascade côté agence). Atomique grâce à @Transactional.
     */
    @Override
    @Transactional
    public void deleteById(Long id) {
        Agence agence = findById(id);
        List<Vehicule> vehicules = vehiculeRepository.findByAgence_IdAgence(id);
        vehicules.forEach(vehicule -> vehicule.setAgence(null));
        vehiculeRepository.saveAll(vehicules);
        new ArrayList<>(agence.getEmployes()).forEach(agence::removeEmploye);
        repository.delete(agence);
    }

    @Override
    public boolean hasVehicules(Long id) {
        findById(id);
        return vehiculeRepository.existsByAgence_IdAgence(id);
    }
    private IAgenceRepository getAgenceRepository() {
        return (IAgenceRepository) repository;
    }
    @Override
    public Agence findByNom(String nom) {
         var list = getAgenceRepository().findAllByNom(nom);
         if(list.isEmpty()) {
             throw new ResourceNotFoundException(getEntityName(),"nom",nom);
         }
         if(list.size() > 1) {
             throw new MultiChoicesException(getEntityName(), "nom", nom);
         }
         return list.get(0);
    }

    @Override
    public List<Agence> findByAdresse(String adresse) {
        return getAgenceRepository().findByAdresseContaining(adresse);
    }

    @Override
    public String simuler(Agence agence, int nombreJours, VehiculeOffre offre) {
        if (agence == null) {
            throw new IllegalArgumentException("L'agence est obligatoire.");
        }
        if (nombreJours <= 0) {
            throw new IllegalArgumentException("Le nombre de jours doit être positif.");
        }
        if (offre == null) {
            throw new IllegalArgumentException("L'offre est obligatoire.");
        }

        double total = agence.getVehicules().stream()
                .mapToDouble(vehicule -> vehiculeService.calculTarif(vehicule, nombreJours, offre))
                .sum();

        return rapportFactory.creer()
                .generer(agence, nombreJours, offre, total);
    }

    /**
     * Atelier Chap. 9 (questions 12 à 17) : met à jour l'agence, insère les nouveaux employés
     * via leur service puis met à jour l'effectif. @Transactional garantit qu'un employé
     * invalide annule toute l'opération (aucune incohérence en base).
     */
    @Override
    @Transactional
    public Agence ajouterEmployes(Long id, Agence agence) {
        Agence existante = update(id, agence);
        if (agence.getEmployes() != null) {
            for (Employee employe : agence.getEmployes()) {
                existante.addEmploye(employe);
                employeeService.create(employe);
            }
        }
        existante.setEffectif(existante.getEmployes().size());
        return existante;
    }
}
