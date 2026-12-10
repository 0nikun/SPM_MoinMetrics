package de.kaufdort.moinmetrics.service;

import de.kaufdort.moinmetrics.repository.DataStorage;
import org.springframework.stereotype.Service;


/**
 * Registriert eine Spring-Komponente mit Zugriff auf den sitzungsgebundenen Weka-Datensatz.
 */
@Service
public class WekaService {

    private final DataStorage session;

    /**
     * Erstellt die Komponente mit dem sitzungsgebundenen Datenspeicher.
     *
     * @param session Speicher für die Weka-Einkaufsdaten
     */
    public WekaService(DataStorage session) {
        this.session = session;
    }


}
