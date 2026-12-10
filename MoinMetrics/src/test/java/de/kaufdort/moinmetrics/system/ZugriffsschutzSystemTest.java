package de.kaufdort.moinmetrics.system;

import org.junit.jupiter.api.Test;
import java.net.URI;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ZugriffsschutzSystemTest extends BrowserSystemtest {

    @Test
    void schuetztAuswertungsseiteUndDatenendpunkteVorAnonymemZugriff() {
        for (String pfad : List.of("/metrics", "/api/metrics/count", "/api/metrics/itemsBoughtTogether")) {
            oeffne(pfad);
            pruefeLoginseite();
        }
    }

    @Test
    void verweigertNachAbmeldungWeiterenZugriffAufEinkaufsdaten() throws Exception {
        auswertungOeffnen();
        assertEquals("4", sichtbar("#metrics-count.summary-name").getText());
        sichtbar(".logout-form button").click();
        pruefeLoginseite();
        oeffne("/api/metrics/count");
        pruefeLoginseite();
    }

    @Test
    void fordertNachSitzungsablaufErneuteAnmeldungAn() throws Exception {
        anmelden();
        // Tomcat konfiguriert das Inaktivitätslimit in ganzen Minuten.
        Thread.sleep(Duration.ofSeconds(65));
        oeffne("/api/metrics/count");
        pruefeLoginseite();
        assertEquals("timeout", URI.create(browser.getCurrentUrl()).getQuery());
    }

    private void pruefeLoginseite() {
        assertEquals("/login", URI.create(browser.getCurrentUrl()).getPath());
        assertTrue(sichtbar(".login-form").isDisplayed());
    }
}
