package de.kaufdort.moinmetrics.system;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ImportUndAuswertungSystemTest extends BrowserSystemtest {

    @Test
    void zeigtNachAnmeldungUndCsvUploadDieAuswertungDerImportiertenEinkaeufe() throws Exception {
        auswertungOeffnen();
        assertEquals("4", sichtbar("#metrics-count.summary-name").getText());
        assertEquals("70,00 €", text("#metrics-total.summary-name"));
    }

    @Test
    void zeigtBeiFehlerhaftenCsvDateienDenFehlerUndErlaubtErneutenUpload() throws Exception {
        anmelden();
        for (String datei : List.of("kd10000_empty.csv", "kd10000_missingAttr.csv", "kd10000_wrongType.csv")) {
            hochladen(datei);
            assertFalse(sichtbar(".fehler-anzeige p").getText().isBlank(), datei);
        }
        hochladen("referenz.csv");
        assertEquals("4", sichtbar("#metrics-count.summary-name").getText());
    }

    @Test
    void zeigtUmsatzstaerkstenTagUndUmsatzstaerksteUhrzeitDerReferenzdaten() throws Exception {
        auswertungOeffnen();
        assertEquals("Montag", text("#summary-chart-0 .summary-name"));
        assertEquals("<10 Uhr", text("#summary-chart-2 .summary-name"));
        assertEquals("45,00 €", text("#summary-chart-0 .summary-value"));
        assertEquals("45,00 €", text("#summary-chart-2 .summary-value"));
    }

    @Test
    void zeigtKundenstaerkstenTagUndKundenstaerksteUhrzeitDerReferenzdaten() throws Exception {
        auswertungOeffnen();
        assertEquals("Montag", text("#summary-chart-1 .summary-name"));
        assertEquals("3 Kunden", text("#summary-chart-1 .summary-value"));
        assertEquals("<10 Uhr", text("#summary-chart-3 .summary-name"));
        assertEquals("2 Kunden", text("#summary-chart-3 .summary-value"));
    }

    @Test
    void zeigtFuerJedenTagAlleUmsatzstaerkstenZeitfensterBeiGleichstand() throws Exception {
        auswertungOeffnen();
        var tage = sichtbar("#summary-chart-4 .summary-day").findElement(By.xpath(".."));
        var zeilen = tage.findElements(By.cssSelector(".summary-day"));
        assertEquals(2, zeilen.size());
        assertEquals("Montag", zeilen.get(0).findElement(By.tagName("h3")).getText());
        assertEquals("<10 Uhr, 10-12 Uhr", zeilen.get(0).findElement(By.cssSelector(".summary-name")).getText());
        assertEquals("Dienstag", zeilen.get(1).findElement(By.tagName("h3")).getText());
        assertEquals("<10 Uhr", zeilen.get(1).findElement(By.cssSelector(".summary-name")).getText());
    }

    @Test
    void zeigtWarengruppenMitHoechstemUndNiedrigstemUmsatz() throws Exception {
        auswertungOeffnen();
        pruefeArtikel("#summary-chart-item-revenue", "45,00 €");
    }

    @Test
    void zeigtWarengruppenMitHoechstemUndNiedrigstemDeckungsbeitrag() throws Exception {
        auswertungOeffnen();
        pruefeArtikel("#summary-chart-item-margin", "8,10 €");
    }

    @Test
    void zeigtErwarteteKaufregelMitSupportConfidenceUndLift() throws Exception {
        auswertungOeffnen();
        diagrammeEinblenden();
        sichtbar("#rules-body tr");
        var regeln = browser.findElements(By.cssSelector("#rules-body tr"));
        assertTrue(regeln.stream().map(zeile -> zeile.findElements(By.tagName("td")).stream()
                .map(zelle -> normalisiere(zelle.getText())).toList())
                .anyMatch(List.of("Backwaren", "Milchprodukte", "100,0 %", "1,33", "50,0 %")::equals));
    }

    @Test
    void stelltUmsatzverteilungDerReferenzdatenImDiagrammDar() throws Exception {
        auswertungOeffnen();
        diagrammeEinblenden();
        sichtbar("#chart-0");
        warten.until(driver -> Boolean.TRUE.equals(browser.executeScript("return !!Chart.getChart('chart-0')")));
        assertEquals(List.of("Montag", "Dienstag"), browser.executeScript("return Chart.getChart('chart-0').data.labels"));
        assertEquals(List.of(45L, 25L), browser.executeScript("return Chart.getChart('chart-0').data.datasets[0].data"));
    }

    private void pruefeArtikel(String karte, String spitzenwert) {
        assertEquals("Milchprodukte", text(karte + " .summary-article-top .summary-name"));
        assertEquals(spitzenwert, text(karte + " .summary-article-top .summary-value"));
        var ohneUmsatz = Set.of("Fertiggerichte", "Tiefkuehlware", "Obst/Gemuese", "Spirituosen",
                "Tiernahrung", "Bier", "Frischfleisch", "Drogerieartikel", "Konserven", "Suessigkeiten",
                "Wurstwaren", "Schreibwaren");
        assertEquals(ohneUmsatz, Set.of(text(karte + " .summary-article-flop .summary-name").split(", ")));
        assertEquals("0,00 €", text(karte + " .summary-article-flop .summary-value"));
    }

    private String text(String selektor) {
        return normalisiere(sichtbar(selektor).getText());
    }

    private static String normalisiere(String text) {
        return text.replace('\u00a0', ' ').replace('\u202f', ' ');
    }
}
