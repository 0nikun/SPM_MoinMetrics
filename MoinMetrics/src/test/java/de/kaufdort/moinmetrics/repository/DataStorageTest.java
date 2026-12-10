package de.kaufdort.moinmetrics.repository;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.testdaten.Referenzdaten;

import static org.junit.jupiter.api.Assertions.*;

class DataStorageTest {

    private final DataStorage speicher = new DataStorage();

    @Test
    void zaehltDieEinkaeufeDesGespeichertenDatensatzes() throws Exception {
        speicher.setInstances(Referenzdaten.einkaeufe());
        assertEquals(4, speicher.getEinkaeufeSize());
    }

    @Test
    void ersetztDenBisherigenDatensatz() throws Exception {
        speicher.setInstances(Referenzdaten.einkaeufe());
        var ersatz = Referenzdaten.einkaeufe();
        ersatz.delete(0);
        speicher.setInstances(ersatz);
        assertSame(ersatz, speicher.getInstances());
        assertEquals(3, speicher.getEinkaeufeSize());
    }

    @Test
    void entferntBeimLeerenAlleEinkaeufe() throws Exception {
        speicher.setInstances(Referenzdaten.einkaeufe());
        speicher.clearEinkaeufe();
        assertTrue(speicher.getInstances().isEmpty());
    }
}
