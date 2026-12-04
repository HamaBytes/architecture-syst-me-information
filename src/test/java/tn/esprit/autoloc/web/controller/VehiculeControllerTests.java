package tn.esprit.autoloc.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.mapper.EquipmentMapperImpl;
import tn.esprit.autoloc.web.mapper.ReferenceMapper;
import tn.esprit.autoloc.web.mapper.VehiculeMapperImpl;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Atelier Chap. 10 : validation du DTO véhicule à la création et à la modification. */
@WebMvcTest(VehiculeController.class)
@Import({VehiculeMapperImpl.class, EquipmentMapperImpl.class, ReferenceMapper.class})
class VehiculeControllerTests {
    private static final String VEHICULE_VALIDE = """
            {
              "immatriculation": "123 TU 4567",
              "marque": "Renault",
              "modele": "Clio",
              "categorie": "CITADINE",
              "tarifJournalier": 100,
              "statut": "DISPONIBLE",
              "idAgence": 2
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IVehiculeService vehiculeService;

    @MockitoBean
    private IAgenceService agenceService;

    @MockitoBean
    private IClientService clientService;

    @MockitoBean
    private IContratService contratService;

    @Test
    void createRejectsBlankImmatriculationWithMessage() throws Exception {
        mockMvc.perform(post("/vehicules")
                        .contentType("application/json")
                        .content(VEHICULE_VALIDE.replace("123 TU 4567", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString(
                        "immatriculation : L'immatriculation est obligatoire.")));

        verifyNoInteractions(vehiculeService);
    }

    @Test
    void updateRejectsInvalidImmatriculationAndNegativePrice() throws Exception {
        mockMvc.perform(put("/vehicules/1")
                        .contentType("application/json")
                        .content(VEHICULE_VALIDE
                                .replace("123 TU 4567", "x!")
                                .replace("\"tarifJournalier\": 100", "\"tarifJournalier\": -5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("immatriculation : ")))
                .andExpect(jsonPath("$.message").value(containsString(
                        "tarifJournalier : Le tarif journalier doit être strictement positif.")));

        verifyNoInteractions(vehiculeService);
    }

    @Test
    void createRejectsUnknownEnumValue() throws Exception {
        mockMvc.perform(post("/vehicules")
                        .contentType("application/json")
                        .content(VEHICULE_VALIDE.replace("CITADINE", "AVION")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createMapsDtoToEntityAndResolvesAgency() throws Exception {
        Agence agence = new Agence();
        agence.setIdAgence(2L);
        when(agenceService.findById(2L)).thenReturn(agence);

        Vehicule saved = new Vehicule();
        saved.setIdVehicule(7L);
        saved.setImmatriculation("123 TU 4567");
        saved.setAgence(agence);
        when(vehiculeService.create(argThat(v -> v != null
                && "123 TU 4567".equals(v.getImmatriculation())
                && v.getAgence() == agence))).thenReturn(saved);

        mockMvc.perform(post("/vehicules")
                        .contentType("application/json")
                        .content(VEHICULE_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idVehicule").value(7))
                .andExpect(jsonPath("$.idAgence").value(2));
    }

    @Test
    void updateWithValidBodyReturnsDto() throws Exception {
        Vehicule updated = new Vehicule();
        updated.setIdVehicule(1L);
        updated.setMarque("Peugeot");
        when(agenceService.findById(2L)).thenReturn(new Agence());
        when(vehiculeService.update(eq(1L), any(Vehicule.class))).thenReturn(updated);

        mockMvc.perform(put("/vehicules/1")
                        .contentType("application/json")
                        .content(VEHICULE_VALIDE.replace("Renault", "Peugeot")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marque").value("Peugeot"));
    }
}
