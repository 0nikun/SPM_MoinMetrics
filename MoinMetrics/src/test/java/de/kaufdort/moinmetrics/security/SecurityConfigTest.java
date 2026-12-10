package de.kaufdort.moinmetrics.security;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.testdaten.MvcIntegrationstest;
import org.springframework.mock.web.MockHttpSession;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;

class SecurityConfigTest extends MvcIntegrationstest {

    @Test
    void erlaubtAnonymenZugriffAufDieLoginseite() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
    }

    @Test
    void leitetAnonymeAnfragenAnMetrikenZurAnmeldungWeiter() throws Exception {
        mvc.perform(get("/metrics")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void leitetNachErfolgreicherAnmeldungZumImportWeiter() throws Exception {
        mvc.perform(formLogin().user("admin").password("test123"))
                .andExpect(authenticated().withUsername("admin")).andExpect(redirectedUrl("/import"));
    }

    @Test
    void weistUngueltigeAnmeldedatenZurueck() throws Exception {
        mvc.perform(formLogin().user("admin").password("ungueltig"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void leitetNachAbmeldungZurLoginseiteWeiter() throws Exception {
        var login = mvc.perform(formLogin().user("admin").password("test123")).andExpect(authenticated()).andReturn();
        var sitzung = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(post("/logout").session(sitzung).with(csrf()))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?logout"));
    }
}
