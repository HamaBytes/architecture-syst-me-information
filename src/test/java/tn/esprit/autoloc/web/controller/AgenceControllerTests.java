package tn.esprit.autoloc.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.service.IAgenceEmployeService;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IAgenceSimulation;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.mapper.AgenceMapperImpl;
import tn.esprit.autoloc.web.mapper.EmployeeMapperImpl;
import tn.esprit.autoloc.web.mapper.EquipmentMapperImpl;
import tn.esprit.autoloc.web.mapper.ReferenceMapper;
import tn.esprit.autoloc.web.mapper.VehiculeMapperImpl;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AgenceController.class)
@Import({AgenceMapperImpl.class, EmployeeMapperImpl.class, VehiculeMapperImpl.class,
        EquipmentMapperImpl.class, ReferenceMapper.class})
class AgenceControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IAgenceService agenceService;

    @MockitoBean
    private IAgenceSimulation agenceSimulation;

    @MockitoBean
    private IAgenceEmployeService agenceEmployeService;

    // Dépendances de ReferenceMapper (résolution des identifiants reçus dans les DTO)
    @MockitoBean
    private IVehiculeService vehiculeService;

    @MockitoBean
    private IClientService clientService;

    @MockitoBean
    private IContratService contratService;

    @Test
    void listAgenciesReturnsJson() throws Exception {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Agence Tunis");
        agence.setVille("Tunis");
        agence.setAdresse("1 rue de Tunis");
        agence.setTelephone("71000000");
        when(agenceService.findAll()).thenReturn(List.of(agence));

        mockMvc.perform(get("/agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idAgence").value(1))
                .andExpect(jsonPath("$[0].nom").value("Agence Tunis"));
    }

    @Test
    void createAgencyReturnsCreatedStatus() throws Exception {
        Agence created = new Agence();
        created.setIdAgence(3L);
        created.setNom("Agence Sfax");
        created.setVille("Sfax");
        created.setAdresse("2 avenue de Sfax");
        created.setTelephone("72000000");
        when(agenceService.create(org.mockito.ArgumentMatchers.any(Agence.class))).thenReturn(created);

        mockMvc.perform(post("/agences")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nom": "Agence Sfax",
                                  "ville": "Sfax",
                                  "adresse": "2 avenue de Sfax",
                                  "telephone": "72000000"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAgence").value(3));
    }

    @Test
    void missingAgencyReturnsStructuredNotFoundResponse() throws Exception {
        when(agenceService.findById(99L)).thenThrow(new ResourceNotFoundException("Agence", 99L));

        mockMvc.perform(get("/agences/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Agence introuvable avec l'identifiant 99"))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/agences/99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void createAgencyRejectsProvidedId() throws Exception {
        when(agenceService.create(org.mockito.ArgumentMatchers.any(Agence.class)))
                .thenThrow(new IllegalArgumentException("L'identifiant de l'agence doit être vide."));

        mockMvc.perform(post("/agences")
                        .contentType("application/json")
                        .content("""
                                {
                                  "idAgence": 8,
                                  "nom": "Agence Sfax",
                                  "ville": "Sfax",
                                  "adresse": "2 avenue de Sfax",
                                  "telephone": "72000000"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void updateAgencyReturnsUpdatedAgency() throws Exception {
        Agence updated = new Agence();
        updated.setIdAgence(3L);
        updated.setNom("Agence Sfax");
        updated.setVille("Sfax");
        updated.setAdresse("2 avenue de Sfax");
        updated.setTelephone("72000000");
        when(agenceService.update(org.mockito.ArgumentMatchers.eq(3L), org.mockito.ArgumentMatchers.any(Agence.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/agences/3")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nom": "Agence Sfax",
                                  "ville": "Sfax",
                                  "adresse": "2 avenue de Sfax",
                                  "telephone": "72000000"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").value(3));
    }

    @Test
    void deleteAgencyReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/agences/3"))
                .andExpect(status().isNoContent());
    }

    @Test
    void simulateAgencyAcceptsDurationAndOfferQueryParameters() throws Exception {
        Agence agence = new Agence();
        agence.setIdAgence(3L);
        agence.setNom("Agence Sfax");
        agence.setTelephone("72000000");
        when(agenceService.findById(3L)).thenReturn(agence);
        when(agenceSimulation.simuler(agence, 2, VehiculeOffre.WEEKEND))
                .thenReturn("Agence 3 | Agence Sfax | 72000000\nTotal des tarifs (2 jours, WEEKEND) : 160.00");

        mockMvc.perform(get("/agences/3/simuler")
                        .param("nombreJours", "2")
                        .param("offre", "WEEKEND"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("160.00")));
    }

    @Test
    void addEmployeesMapsRequestBodyToAgencyWithEmployees() throws Exception {
        Agence saved = new Agence();
        saved.setIdAgence(3L);
        saved.setNom("Agence Sfax");
        saved.setEffectif(2);
        org.mockito.ArgumentCaptor<Agence> captor = org.mockito.ArgumentCaptor.forClass(Agence.class);
        when(agenceEmployeService.ajouterEmployes(org.mockito.ArgumentMatchers.eq(3L), captor.capture()))
                .thenReturn(saved);

        mockMvc.perform(put("/agences/3/employes")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nom": "Agence Sfax",
                                  "ville": "Sfax",
                                  "adresse": "2 avenue de Sfax",
                                  "telephone": "72000000",
                                  "employes": [
                                    { "nom": "Ben Ali", "prenom": "Sami", "role": "AGENT" },
                                    { "nom": "Trabelsi", "prenom": "Ines", "role": "MANAGER" }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.effectif").value(2));

        Agence received = captor.getValue();
        org.junit.jupiter.api.Assertions.assertAll(
                () -> org.junit.jupiter.api.Assertions.assertEquals("Agence Sfax", received.getNom()),
                () -> org.junit.jupiter.api.Assertions.assertEquals(2, received.getEmployes().size()),
                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        tn.esprit.autoloc.domain.RoleEmployee.MANAGER, received.getEmployes().get(1).getRole())
        );
    }

    @Test
    void createAgencyWithInvalidFieldsReturnsValidationMessages() throws Exception {
        mockMvc.perform(post("/agences")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nom": "",
                                  "ville": "Sfax",
                                  "adresse": "2 avenue de Sfax",
                                  "telephone": "abc"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString(
                        "nom : Le nom de l'agence est obligatoire.")))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("telephone : ")));

        org.mockito.Mockito.verifyNoInteractions(agenceService);
    }

    @Test
    void addEmployeesRejectsInvalidNestedEmployee() throws Exception {
        mockMvc.perform(put("/agences/3/employes")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nom": "Agence Sfax",
                                  "ville": "Sfax",
                                  "adresse": "2 avenue de Sfax",
                                  "telephone": "72000000",
                                  "employes": [ { "nom": "", "prenom": "Ines", "role": null } ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("employes[0].role")));

        org.mockito.Mockito.verifyNoInteractions(agenceEmployeService);
    }
}
