package de.kaufdort.moinmetrics.testdaten;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

/**
 * Basis für MVC-Integrationstests mit eingebundener Spring-Security-Filterkette und einer H2-Datenbank im
 * Arbeitsspeicher.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:mvc",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
public abstract class MvcIntegrationstest {
    @Autowired
    private WebApplicationContext kontext;
    /**
     * MVC-Testclient, der vor jedem Test mit dem Anwendungskontext eingerichtet wird.
     */
    protected MockMvc mvc;

    @BeforeEach
    void initialisiereMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(kontext).apply(springSecurity()).build();
    }
}
