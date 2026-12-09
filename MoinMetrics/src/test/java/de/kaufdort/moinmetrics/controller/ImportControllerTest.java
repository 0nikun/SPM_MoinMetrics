package de.kaufdort.moinmetrics.controller;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.InvalidCSVException;
import de.kaufdort.moinmetrics.repository.DataStorage;
import de.kaufdort.moinmetrics.service.ImportService;
import de.kaufdort.moinmetrics.service.MetricsService;
import de.kaufdort.moinmetrics.service.TimerService;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImportControllerTest {

    private final ImportService importer = mock(ImportService.class);
    private final MetricsService metriken = mock(MetricsService.class);
    private final TimerService timer = mock(TimerService.class);
    private final DataStorage speicher = mock(DataStorage.class);
    private final ImportController controller = new ImportController(importer, metriken, speicher, timer);
    private final RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
    private final MockMultipartFile csv = datei("test.csv");

    @Test
    void zeigtImportansicht() {
        var model = new ExtendedModelMap();
        assertEquals("import", controller.showImport(model));
        assertEquals("Willkommen bei MoinMetrics!", model.get("message"));
    }

    @Test
    void leitetNachGueltigemImportMitAnzahlUndDauerZurMetrikansichtWeiter() {
        when(timer.getElapsedTime()).thenReturn(17L);
        when(speicher.getEinkaeufeSize()).thenReturn(4);
        assertEquals("redirect:/metrics", controller.importCSV(csv, redirect));
        assertEquals("Datei geladen: test.csv (17ms) (4 Einkäufe geladen)", redirect.getFlashAttributes().get("importErgebnis"));
    }

    @Test
    void initialisiertMetrikenNachErfolgreichemImport() throws Exception {
        controller.importCSV(csv, redirect);
        var reihenfolge = inOrder(importer, metriken);
        reihenfolge.verify(importer).loadCSV(csv);
        reihenfolge.verify(metriken).init();
    }

    @Test
    void akzeptiertCsvEndungInGrossbuchstaben() throws Exception {
        var gross = datei("TEST.CSV");
        assertEquals("redirect:/metrics", controller.importCSV(gross, redirect));
        verify(importer).loadCSV(gross);
    }

    @Test
    void meldetFehlendenDateinamen() {
        pruefeUploadfehler(datei(""), "Bitte eine nicht leere Datei auswählen.");
        verifyNoInteractions(importer);
    }

    @Test
    void meldetLeereDatei() {
        pruefeUploadfehler(new MockMultipartFile("file", "leer.csv", "text/csv", new byte[0]),
                "Bitte eine nicht leere Datei auswählen.");
        verifyNoInteractions(importer);
    }

    @Test
    void meldetFalscheDateiendung() {
        pruefeUploadfehler(datei("daten.txt"), "Ungültiger Dateityp, bitte eine CSV-Datei (.csv) auswählen.");
        verifyNoInteractions(importer);
    }

    @Test
    void leitetBeiUngueltigerCsvMitValidierungsfehlerZumImportZurueck() throws Exception {
        doThrow(new InvalidCSVException("Spalte fehlt")).when(importer).loadCSV(csv);
        pruefeUploadfehler(csv, "Spalte fehlt");
    }

    @Test
    void meldetLesefehlerBeimImport() throws Exception {
        doThrow(new IOException("Lesefehler")).when(importer).loadCSV(csv);
        pruefeUploadfehler(csv, "Fehler beim Laden der Datei.Lesefehler");
    }

    private static MockMultipartFile datei(String name) {
        return new MockMultipartFile("file", name, "text/csv", new byte[]{1});
    }

    private void pruefeUploadfehler(MockMultipartFile datei, String meldung) {
        assertEquals("redirect:/import", controller.importCSV(datei, redirect));
        assertEquals(meldung, redirect.getFlashAttributes().get("fehler"));
        verifyNoInteractions(metriken);
    }
}
