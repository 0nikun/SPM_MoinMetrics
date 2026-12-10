package de.kaufdort.moinmetrics.controller;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.model.AprioriRuleDTO;
import de.kaufdort.moinmetrics.model.MeasureEntity;
import de.kaufdort.moinmetrics.service.MeasureService;
import de.kaufdort.moinmetrics.service.MetricsService;
import org.springframework.ui.ExtendedModelMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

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
    void zeigtMetrikansichtMitMassnahmenWennDatenVorhandenSind() {
        var massnahmen = List.of(new MeasureEntity());
        when(metricsService.hasData()).thenReturn(true);
        when(measureService.getAllMeasures()).thenReturn(massnahmen);
        var model = new ExtendedModelMap();
        assertEquals("metrics", controller.metrics(model));
        assertEquals(massnahmen, model.get("measures"));
    }

    @Test
    void gibtAnzahlDerEinkaeufeZurueck() {
        var erwartet = 7;
        when(metricsService.dataCount()).thenReturn(erwartet);
        assertEquals(erwartet, controller.count());
    }

    @Test
    void gibtGesamtumsatzZurueck() {
        var erwartet = 70;
        when(metricsService.total()).thenReturn(erwartet);
        assertEquals(erwartet, controller.total());
    }

    @Test
    void gibtUmsatzProTagZurueck() {
        var erwartet = Map.of("Montag", 45);
        when(metricsService.getDayRevenue()).thenReturn(erwartet);
        assertEquals(erwartet, controller.dayByRevenue());
    }

    @Test
    void gibtKundenzahlProTagZurueck() {
        var erwartet = Map.of("Montag", 3);
        when(metricsService.mapDayCustomer()).thenReturn(erwartet);
        assertEquals(erwartet, controller.dayByCustomers());
    }

    @Test
    void gibtUmsatzProUhrzeitZurueck() {
        var erwartet = Map.of("<10 Uhr", 45);
        when(metricsService.mapTimeRevenue()).thenReturn(erwartet);
        assertEquals(erwartet, controller.timeByRevenue());
    }

    @Test
    void gibtKundenzahlProUhrzeitZurueck() {
        var erwartet = Map.of("<10 Uhr", 2);
        when(metricsService.getTimeCustomer()).thenReturn(erwartet);
        assertEquals(erwartet, controller.timeByCustomers());
    }

    @Test
    void gibtUmsatzProUhrzeitUndTagZurueck() {
        var erwartet = Map.of("Montag", Map.of("<10 Uhr", 20));
        when(metricsService.mapTimeRevenueDay()).thenReturn(erwartet);
        assertEquals(erwartet, controller.timeByRevenueEachDay());
    }

    @Test
    void gibtRegelnFuerGemeinsamGekaufteArtikelZurueck() {
        var erwartet = List.of(new AprioriRuleDTO("Backwaren", "Milchprodukte", 1.0, 0.5, 1.33));
        when(metricsService.getItemsBoughtTogether()).thenReturn(erwartet);
        assertEquals(erwartet, controller.itemsBoughtTogether());
    }

    @Test
    void gibtSupportMatrixZurueck() {
        var erwartet = Map.of("Backwaren", Map.of("Milchprodukte", 0.5));
        when(metricsService.getItemsSupportMatrix()).thenReturn(erwartet);
        assertEquals(erwartet, controller.itemsSupportHeatmap());
    }

    @Test
    void gibtConfidenceMatrixZurueck() {
        var erwartet = Map.of("Backwaren", Map.of("Milchprodukte", 1.0));
        when(metricsService.getItemsConfidenceMatrix()).thenReturn(erwartet);
        assertEquals(erwartet, controller.itemsConfidenceHeatmap());
    }

    @Test
    void gibtUmsatzProArtikelZurueck() {
        var erwartet = Map.of("Backwaren", 20);
        when(metricsService.mapItemRevenue()).thenReturn(erwartet);
        assertEquals(erwartet, controller.itemByRevenue());
    }

    @Test
    void gibtUmsatzstaerkstenArtikelZurueck() {
        var erwartet = Map.entry("Milchprodukte", 45);
        when(metricsService.getMostRevenueItem()).thenReturn(erwartet);
        assertEquals(erwartet, controller.bestItemsByRevenue());
    }

    @Test
    void gibtUmsatzschwaechstenArtikelZurueck() {
        var erwartet = Map.entry("Bier", 0);
        when(metricsService.getLeastRevenueItem()).thenReturn(erwartet);
        assertEquals(erwartet, controller.worstItemsByRevenue());
    }

    @Test
    void gibtDeckungsbeitragProArtikelZurueck() {
        var erwartet = Map.of("Backwaren", 6.0);
        when(metricsService.mapItemMargin()).thenReturn(erwartet);
        assertEquals(erwartet, controller.itemByMargin());
    }

}
