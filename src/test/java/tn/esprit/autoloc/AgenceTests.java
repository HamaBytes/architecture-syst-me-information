package tn.esprit.autoloc;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Disabled("Ancien atelier (séance 2 / Chap3) : tests du repository sur la base réelle")
@SpringBootTest
class AgenceTests {
    @Autowired
    private AgenceRepositoryMock basicAgenceRepository;

    @Autowired
    private IAgenceRepository fullAgenceRepository;

    @Test
    void basicAddAgence() {
        Agence saved = addAgence(basicAgenceRepository);

        assertNotNull(saved.getIdAgence());
        assertEquals(2, saved.getVehicules().size());
    }

    @Test
    void fullAddAgence() {
        Agence saved = addAgence(fullAgenceRepository);

        assertNotNull(saved.getIdAgence());
        assertEquals(2, saved.getVehicules().size());
    }

    @Test
    void basicLoadAgence() {
        Agence saved = addAgence(basicAgenceRepository);

        String report = loadAgence(basicAgenceRepository, "CrudRepository (basic)");

        assertTrue(report.contains(saved.getIdAgence() + " | " + saved.getNom()));
    }

    @Test
    void fullLoadAgence() {
        Agence saved = addAgence(fullAgenceRepository);

        String report = loadAgence(fullAgenceRepository, "JpaRepository (full)");

        assertTrue(report.contains(saved.getIdAgence() + " | " + saved.getNom()));
    }


    @Test
    void loadSortedAgences() {
        List<Agence> agences = fullAgenceRepository.findAll(
                Sort.by(Sort.Direction.DESC, "idAgence")
        );

        agences.forEach(agence -> System.out.println(
                agence.getIdAgence() + " | " + agence.getNom() + " | " + agence.getVille()));

        for (int i = 1; i < agences.size(); i++) {
            assertTrue(agences.get(i - 1).getIdAgence() > agences.get(i).getIdAgence());
        }
    }

    @Test
    void loadPagedAgences() {
        Pageable pageable = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "idAgence"));
        Page<Agence> page;
        long lus = 0;
        do {
            page = fullAgenceRepository.findAll(pageable);
            assertTrue(page.getContent().size() <= 5);
            lus += page.getNumberOfElements();

            System.out.println("Total pages : " + page.getTotalPages());
            System.out.println("Current page : " + page.getNumber());
            page.getContent().forEach(agence -> System.out.println(
                    agence.getIdAgence() + " | " + agence.getNom() + " | " + agence.getVille()));

            pageable = page.nextPageable();
        } while (page.hasNext());

        assertEquals(fullAgenceRepository.count(), lus);
    }

    private Agence addAgence(CrudRepository<Agence, Long> repository) {
        int suffix = (int) System.currentTimeMillis();

        Agence agence = new Agence();
        agence.setNom("Agence ariana");
        agence.setVille("Tunis");
        agence.setAdresse("1 Rue Hedi");
        agence.setTelephone("71585874");

        Vehicule v1 = new Vehicule();
        v1.setImmatriculation("TU96_" + suffix);
        v1.setMarque("Isuzu");
        v1.setModele("DMax");
        v1.setCategorie(CategorieVehicule.SUV);
        v1.setStatut(StatutVehicule.MAINTENANCE);
        v1.setTarifJournalier(new BigDecimal("100"));
        v1.setAgence(agence);

        Vehicule v2 = new Vehicule();
        v2.setImmatriculation("TU95_" + suffix);
        v2.setMarque("Toyota");
        v2.setModele("Yaris");
        v2.setCategorie(CategorieVehicule.UTILITAIRE);
        v2.setStatut(StatutVehicule.DISPONIBLE);
        v2.setTarifJournalier(new BigDecimal("80"));
        v2.setAgence(agence);

        agence.getVehicules().add(v1);
        agence.getVehicules().add(v2);

        return repository.save(agence);
    }

    private String loadAgence(CrudRepository<Agence, Long> repository, String repositoryType) {
        Iterable<Agence> agences = repository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("\nRepository : ").append(repositoryType);
        for (Agence agence : agences) {
            sb.append("\n").append(agence.getIdAgence()).append(" | ").append(agence.getNom());
            sb.append("\nVehicules Count : ").append(agence.getVehicules().size());
            for (Vehicule vehicule : agence.getVehicules()) {
                sb.append("\n=== ").append(vehicule.getIdVehicule()).append("|").append(vehicule.getImmatriculation());
            }
        }
        System.out.println(sb);
        return sb.toString();
    }

}


interface AgenceRepositoryMock extends CrudRepository<Agence, Long> {
}
