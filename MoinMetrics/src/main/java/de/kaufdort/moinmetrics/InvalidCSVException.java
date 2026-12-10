package de.kaufdort.moinmetrics;

/**
 * Kennzeichnet einen Validierungsfehler beim Import einer CSV-Datei.
 */
public class InvalidCSVException extends RuntimeException {

    /**
     * Erzeugt einen Validierungsfehler mit einer Meldung für die Importseite.
     *
     * @param message Beschreibung des Fehlers
     */
    public InvalidCSVException(String message) {
        super(message);
    }
}
