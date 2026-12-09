package de.kaufdort.moinmetrics.integration;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.repository.MeasureRepository;
import de.kaufdort.moinmetrics.testdaten.MvcIntegrationstest;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@WithMockUser
class MassnahmenPersistenzIntegrationTest extends MvcIntegrationstest {

    @Autowired
    private MeasureRepository repository;

    @AfterEach
    void leereTestdatenbank() {
        repository.deleteAll();
    }

    @Test
    void liestUeberDenControllerAngelegteMassnahmeErneutAusDerDatenbank() throws Exception {
        long id = anlegen();
        var gespeichert = repository.findById(id).orElseThrow();
        assertEquals("Probierstand", gespeichert.getName());
        assertEquals("Montags", gespeichert.getBeschreibung());
    }

    @Test
    void liefertNachAenderungDenGespeichertenNamenUndDieBeschreibung() throws Exception {
        long id = anlegen();
        mvc.perform(post("/api/measures/update").with(csrf()).param("id", Long.toString(id))
                        .param("name", "Aktion").param("beschreibung", "Dienstags"))
                .andExpect(redirectedUrl("/metrics#massnahmen"));
        var geaendert = repository.findById(id).orElseThrow();
        assertEquals("Aktion", geaendert.getName());
        assertEquals("Dienstags", geaendert.getBeschreibung());
    }

    @Test
    void entferntGeloeschteMassnahmeAusDerGespeichertenListe() throws Exception {
        long id = anlegen();
        mvc.perform(post("/api/measures/delete").with(csrf()).param("id", Long.toString(id)))
                .andExpect(redirectedUrl("/metrics#massnahmen"));
        assertFalse(repository.existsById(id));
    }

    private long anlegen() throws Exception {
        mvc.perform(post("/api/measures/create").with(csrf())
                        .param("name", "Probierstand").param("beschreibung", "Montags"))
                .andExpect(redirectedUrl("/metrics#massnahmen"));
        var massnahmen = repository.findAll();
        assertEquals(1, massnahmen.size());
        return massnahmen.getFirst().getId();
    }
}
