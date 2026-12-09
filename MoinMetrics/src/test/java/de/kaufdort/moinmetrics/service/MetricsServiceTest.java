package de.kaufdort.moinmetrics.service;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.repository.DataStorage;
import de.kaufdort.moinmetrics.testdaten.Referenzdaten;
import org.junit.jupiter.api.BeforeEach;
import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MetricsServiceTest {

    private final DataStorage speicher = new DataStorage();
    private final MetricsService service = new MetricsService(speicher);

    @BeforeEach
    void ladeReferenzdaten() throws IOException {
        speicher.setInstances(Referenzdaten.einkaeufe());
    }

    @Test
    void meldetVorDemErstenImportKeineDaten() {
        assertFalse(new MetricsService(new DataStorage()).hasData());
    }

    @Test
    void erkenntVorhandeneEinkaeufe() {
        assertTrue(service.hasData());
    }

    @Test
    void zaehltImportierteEinkaeufe() {
        assertEquals(4, service.dataCount());
    }

    @Test
    void summiertDieEinkaufssummenAllerEinkaeufe() {
        assertEquals(70, service.total());
    }

    @Test
    void ergibtGesamtumsatzNullBeiLeeremDatensatz() {
        speicher.clearEinkaeufe();
        assertEquals(0, service.total());
    }

    @Test
    void summiertUmsatzJeEinkaufstag() {
        assertEquals(Map.of("Montag", 45, "Dienstag", 25), service.getDayRevenue());
    }

    @Test
    void zaehltKundenJeEinkaufstag() {
        assertEquals(Map.of("Montag", 3, "Dienstag", 1), service.mapDayCustomer());
    }

    @Test
    void ermitteltTagMitDenMeistenKunden() {
        assertEquals(Map.entry("Montag", 3), service.getBestDayCustomer());
    }

    @Test
    void summiertUmsatzJeEinkaufsuhrzeit() {
        assertEquals(Map.of("<10 Uhr", 45, "10-12 Uhr", 20, "12-14 Uhr", 5), service.mapTimeRevenue());
    }

    @Test
    void zaehltKundenJeEinkaufsuhrzeit() {
        assertEquals(Map.of("<10 Uhr", 2, "10-12 Uhr", 1, "12-14 Uhr", 1), service.getTimeCustomer());
    }

    @Test
    void trenntUmsaetzeGleicherUhrzeitenNachEinkaufstag() {
        assertEquals(Map.of("Montag", Map.of("<10 Uhr", 20, "10-12 Uhr", 20, "12-14 Uhr", 5),
                "Dienstag", Map.of("<10 Uhr", 25)), service.mapTimeRevenueDay());
    }

    @Test
    void summiertUmsatzJeArtikel() {
        var umsatz = service.mapItemRevenue();
        assertEquals(45, umsatz.get("Milchprodukte"));
        assertEquals(20, umsatz.get("Backwaren"));
        assertEquals(5, umsatz.get("Kaffee/Tee"));
    }

    @Test
    void ermitteltUmsatzstaerkstenArtikel() {
        assertEquals(Map.entry("Milchprodukte", 45), service.getMostRevenueItem());
    }

    @Test
    void ermitteltUmsatzschwaechstenArtikel() {
        var artikel = service.getLeastRevenueItem();
        assertEquals(0, artikel.getValue());
        assertEquals(0, service.mapItemRevenue().get(artikel.getKey()));
    }

    @Test
    void berechnetDeckungsbeitragMitDemProzentsatzDesArtikels() {
        assertEquals(8.10, service.mapItemMargin().get("Milchprodukte"), 0.0001);
    }

    @Test
    void erkenntHaeufigGemeinsamGekaufteArtikel() {
        assertTrue(service.getItemsBoughtTogether().stream().anyMatch(regel ->
                regel.premise().contains("Backwaren") && regel.conclusion().contains("Milchprodukte")));
    }

    @Test
    void behaeltOriginaldatenBeiDerWarenkorbanalyseBei() {
        String vorher = speicher.getInstances().toString();
        service.getItemsBoughtTogether();
        assertEquals(vorher, speicher.getInstances().toString());
    }

    @Test
    void berechnetSupportAlsAnteilGemeinsamerKaeufeAnAllenEinkaeufen() {
        assertEquals(0.5, service.getItemsSupportMatrix().get("Milchprodukte").get("Backwaren"));
    }

    @Test
    void berechnetConfidenceAbhaengigVonDerRichtungDesArtikelpaars() {
        var matrix = service.getItemsConfidenceMatrix();
        assertEquals(2.0 / 3, matrix.get("Milchprodukte").get("Backwaren"), 0.0001);
        assertEquals(1.0, matrix.get("Backwaren").get("Milchprodukte"));
    }

    @Test
    void ergibtConfidenceNullProzentWennBeideArtikelNieGemeinsamGekauftWurden() {
        assertEquals(0.0, service.getItemsConfidenceMatrix().get("Backwaren").get("Kaffee/Tee"));
    }

    @Test
    void liefertNullAlsConfidenceWennDiePraemisseNieGekauftWurde() {
        var zeile = service.getItemsConfidenceMatrix().get("Bier");
        assertTrue(zeile.containsKey("Backwaren"));
        assertNull(zeile.get("Backwaren"));
    }
}
