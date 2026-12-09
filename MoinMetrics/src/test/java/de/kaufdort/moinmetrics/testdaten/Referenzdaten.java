package de.kaufdort.moinmetrics.testdaten;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
import weka.core.Instances;
import weka.core.converters.CSVLoader;

public final class Referenzdaten {
    private Referenzdaten() {
    }

    public static String csv() throws IOException {
        return new ClassPathResource("daten/referenz.csv").getContentAsString(StandardCharsets.UTF_8);
    }

    public static MockMultipartFile datei(String inhalt) {
        return new MockMultipartFile("file", "referenz.csv", "text/csv", inhalt.getBytes(StandardCharsets.UTF_8));
    }

    public static String einzelnerEinkauf() throws IOException {
        return String.join("\n", csv().lines().limit(2).toList());
    }

    public static Instances einkaeufe() throws IOException {
        CSVLoader loader = new CSVLoader();
        loader.setSource(datei(csv()).getInputStream());
        return loader.getDataSet();
    }
}
