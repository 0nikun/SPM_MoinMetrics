package de.kaufdort.moinmetrics.controller;

import de.kaufdort.moinmetrics.service.MeasureService;
import de.kaufdort.moinmetrics.service.MetricsService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MetricsControllerTest {

    private final MetricsService metricsService = mock(MetricsService.class);
    private final MeasureService measureService = mock(MeasureService.class);
    private final MetricsController controller = new MetricsController(metricsService, measureService);

    @Test
    void zeigtImportansichtWennKeineDatenVorhandenSind() {
        when(metricsService.hasData()).thenReturn(false);

        String ansicht = controller.metrics(new ExtendedModelMap());

        assertEquals("import", ansicht);
    }

    @Test
    @Disabled("Noch zu implementieren")
    void zeigtMetrikansichtMitMassnahmenWennDatenVorhandenSind() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtAnzahlDerEinkaeufeZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtGesamtumsatzZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtUmsatzProTagZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtKundenzahlProTagZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtUmsatzProUhrzeitZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtKundenzahlProUhrzeitZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtUmsatzProUhrzeitUndTagZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtRegelnFuerGemeinsamGekaufteArtikelZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtSupportMatrixZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtConfidenceMatrixZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtUmsatzProArtikelZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtUmsatzstaerkstenArtikelZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtUmsatzschwaechstenArtikelZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtDeckungsbeitragProArtikelZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtArtikelMitHoechstemDeckungsbeitragZurueck() {
    }

    @Test
    @Disabled("Noch zu implementieren")
    void gibtArtikelMitNiedrigstemDeckungsbeitragZurueck() {
    }
}
