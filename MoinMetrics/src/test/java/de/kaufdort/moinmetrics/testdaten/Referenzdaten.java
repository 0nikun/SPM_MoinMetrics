package de.kaufdort.moinmetrics.testdaten;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
import weka.core.Instances;
import weka.core.converters.CSVLoader;

/**
 * Stellt den gemeinsamen CSV-Referenzdatensatz in Formaten für Import- und Auswertungstests bereit.
 */
public final class Referenzdaten {
    private Referenzdaten() {
    }

    /**
     * Liest den vollständigen CSV-Referenzdatensatz aus den Testressourcen.
     *
     * @return UTF-8-Text der CSV-Datei einschließlich Kopfzeile
     * @throws IOException wenn die Testressource nicht gelesen werden kann
     */
    public static String csv() throws IOException {
        return new ClassPathResource("daten/referenz.csv").getContentAsString(StandardCharsets.UTF_8);
    }

    /**
     * Verpackt CSV-Text als Upload für das vom Import erwartete Formularfeld {@code file}.
     *
     * @param inhalt als UTF-8 zu kodierender CSV-Text
     * @return simulierter Upload mit dem Dateinamen {@code referenz.csv}
     */
    public static MockMultipartFile datei(String inhalt) {
        return new MockMultipartFile("file", "referenz.csv", "text/csv", inhalt.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Beschränkt den Referenzdatensatz auf den ersten Einkauf.
     *
     * @return CSV-Kopfzeile und erste Einkaufszeile, getrennt durch einen Zeilenumbruch
     * @throws IOException wenn die Testressource nicht gelesen werden kann
     */
    public static String einzelnerEinkauf() throws IOException {
        return String.join("\n", csv().lines().limit(2).toList());
    }

    /**
     * Lädt den vollständigen Referenzdatensatz mit dem Weka-CSV-Loader.
     *
     * @return geparster Weka-Datensatz
     * @throws IOException wenn die Testressource nicht gelesen oder geladen werden kann
     */
    public static Instances einkaeufe() throws IOException {
        CSVLoader loader = new CSVLoader();
        loader.setSource(datei(csv()).getInputStream());
        return loader.getDataSet();
    }
}
