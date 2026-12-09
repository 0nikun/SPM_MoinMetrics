package de.kaufdort.moinmetrics.service;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.InvalidCSVException;
import de.kaufdort.moinmetrics.repository.DataStorage;

import static de.kaufdort.moinmetrics.testdaten.Referenzdaten.*;
import static org.junit.jupiter.api.Assertions.*;

class ImportServiceTest {

    private final DataStorage speicher = new DataStorage();
    private final ImportService service = new ImportService(speicher);

    @Test
    void speichertEinkaeufeAusGueltigerCsv() throws Exception {
        service.loadCSV(datei(csv()));
        assertEquals(4, speicher.getEinkaeufeSize());
        assertEquals(25, speicher.getInstances().instance(2).value(speicher.getInstances().attribute("Einkaufssumme")));
    }

    @Test
    void ersetztVorherigeEinkaeufeBeiErneutemImport() throws Exception {
        service.loadCSV(datei(csv()));
        service.loadCSV(datei(einzelnerEinkauf()));
        assertEquals(1, speicher.getEinkaeufeSize());
    }

    @Test
    void meldetFehlendePflichtspalten() throws Exception {
        var fehler = assertThrows(InvalidCSVException.class, () -> service.loadCSV(datei(csv().replace("Bier", "Ersatz"))));
        assertTrue(fehler.getMessage().contains("Bier"));
    }

    @Test
    void lehntDoppelteSpaltennamenAb() throws Exception {
        assertThrows(InvalidCSVException.class, () -> service.loadCSV(datei(csv().replace("Bier", "Backwaren"))));
    }

    @Test
    void meldetFalschenDatentypEinerPflichtspalte() throws Exception {
        var fehler = assertThrows(InvalidCSVException.class, () -> service.loadCSV(datei(csv().replace(",25,", ",Text,"))));
        assertTrue(fehler.getMessage().contains("Datentyp"));
    }

    @Test
    void behaeltVorherigeEinkaeufeBeiFehlgeschlagenemImport() throws Exception {
        service.loadCSV(datei(csv()));
        String vorher = speicher.getInstances().toString();
        assertThrows(InvalidCSVException.class, () -> service.loadCSV(datei("Falsch\n1")));
        assertEquals(vorher, speicher.getInstances().toString());
    }
}
