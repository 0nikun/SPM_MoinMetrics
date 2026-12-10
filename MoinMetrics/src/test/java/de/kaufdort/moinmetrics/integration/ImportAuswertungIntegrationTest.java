package de.kaufdort.moinmetrics.integration;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.testdaten.MvcIntegrationstest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.ResultActions;

import static de.kaufdort.moinmetrics.testdaten.Referenzdaten.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser
class ImportAuswertungIntegrationTest extends MvcIntegrationstest {

    private final MockHttpSession sitzung = new MockHttpSession();

    @Test
    void liefertNachCsvUploadDieErwartetenKennzahlenUeberDieMetrikApi() throws Exception {
        hochladen(sitzung, csv()).andExpect(redirectedUrl("/metrics"));
        kennzahl(sitzung, "count").andExpect(content().string("4"));
        kennzahl(sitzung, "dayByRevenue").andExpect(jsonPath("$.Montag").value(45));
        kennzahl(sitzung, "total").andExpect(content().string("70"));
    }

    @Test
    void liefertAprioriRegelnAusDenImportiertenWarengruppen() throws Exception {
        hochladen(sitzung, csv()).andExpect(redirectedUrl("/metrics"));
        kennzahl(sitzung, "itemsBoughtTogether")
                .andExpect(jsonPath("$[?(@.premise == '[Backwaren=1]' && @.conclusion == '[Milchprodukte=1]')].support", hasItem(0.5)));
    }

    @Test
    void liefertNachFehlgeschlagenemImportWeiterDieBisherigenKennzahlen() throws Exception {
        hochladen(sitzung, csv()).andExpect(redirectedUrl("/metrics"));
        hochladen(sitzung, "Falsch\n1").andExpect(redirectedUrl("/import")).andExpect(flash().attributeExists("fehler"));
        kennzahl(sitzung, "count").andExpect(content().string("4"));
        kennzahl(sitzung, "dayByRevenue").andExpect(jsonPath("$.Montag").value(45));
    }

    @Test
    void wertetNachZweitemImportNurDenNeuenDatensatzAus() throws Exception {
        hochladen(sitzung, csv()).andExpect(redirectedUrl("/metrics"));
        hochladen(sitzung, einzelnerEinkauf()).andExpect(redirectedUrl("/metrics"));
        kennzahl(sitzung, "count").andExpect(content().string("1"));
        kennzahl(sitzung, "dayByRevenue").andExpect(content().json("{\"Montag\":20}"));
    }

    @Test
    void trenntDieImportiertenEinkaeufeZweierSitzungen() throws Exception {
        var zweiteSitzung = new MockHttpSession();
        hochladen(sitzung, csv()).andExpect(redirectedUrl("/metrics"));
        hochladen(zweiteSitzung, einzelnerEinkauf()).andExpect(redirectedUrl("/metrics"));
        kennzahl(sitzung, "count").andExpect(content().string("4"));
        kennzahl(zweiteSitzung, "count").andExpect(content().string("1"));
    }

    private ResultActions hochladen(MockHttpSession session, String csv) throws Exception {
        return mvc.perform(multipart("/api/import").file(datei(csv)).session(session).with(csrf()));
    }

    private ResultActions kennzahl(MockHttpSession session, String name) throws Exception {
        return mvc.perform(get("/api/metrics/" + name).session(session)).andExpect(status().isOk());
    }
}
