package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByAgence_IdAgence(Long agenceId);
    boolean existsByAgence_IdAgence(Long agenceId);
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(BigDecimal tarif);
    @Query("SELECT v FROM Vehicule v WHERE v.immatriculation = :matricule")
    Optional<Vehicule> findByImmatriculation(@Param("matricule") String matricule);

    // jointure implicite v.agence : les véhicules sans agence sont exclus
    @Query("SELECT v FROM Vehicule v WHERE v.agence.effectif >= :effectif")
    List<Vehicule> findByEffectifAgenceMin(@Param("effectif") Integer effectif);

}
