package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    List<Agence> findAllByNom(String nom);

    // "Containing" = SQL LIKE '%adresse%'
    List<Agence> findByAdresseContaining(String adresse);
    List<Agence> findAllByAdresse(String adresse);
    
}
