package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

/**
 * Implémentation basique (Atelier Chap. 5). Elle n'implémente que IAgenceService :
 * la simulation n'est plus imposée ici (ISP / LSP, Atelier Chap. 8 question 11).
 */
@Service
@RequiredArgsConstructor
public class BasicAgenceServiceImpl implements IAgenceService {
    private final IAgenceRepository repository;

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return agence != null
                && Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    public Agence create(Agence agence) {
        if (agence == null) {
            throw new IllegalArgumentException("L'agence est obligatoire.");
        }
        if (agence.getIdAgence() != null) {
            throw new IllegalArgumentException("L'identifiant de l'agence doit être vide.");
        }
        if (!check(agence, true)) {
            throw new IllegalArgumentException("Champs obligatoires manquants.");
        }
        return repository.save(agence);
    }

    @Override
    public Agence findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    @Override
    public List<Agence> findAll() {
        return repository.findAll();
    }

    @Override
    public Agence update(Long id, Agence agence) {
        Agence existante = findById(id);
        if (!check(agence, false)) {
            throw new IllegalArgumentException("Champs obligatoires manquants.");
        }
        existante.setNom(agence.getNom());
        existante.setTelephone(agence.getTelephone());
        existante.setAdresse(agence.getAdresse());
        existante.setVille(agence.getVille());
        return repository.save(existante);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        repository.deleteById(id);
    }

    @Override
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);
        return agence.getVehicules() != null && !agence.getVehicules().isEmpty();
    }

    @Override
    public Agence findByNom(String nom) {
        return null;
    }

    @Override
    public List<Agence> findByAdresse(String adresse) {
        return repository.findByAdresseContaining(adresse);
    }
}
