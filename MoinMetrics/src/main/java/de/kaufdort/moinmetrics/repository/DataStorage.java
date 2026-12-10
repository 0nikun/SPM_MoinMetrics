package de.kaufdort.moinmetrics.repository;


import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import weka.core.Instances;


/**
 * Hält die importierten Einkaufsdaten einer HTTP-Sitzung als Weka-Datensatz.
 * Vor dem ersten Import ist der Datensatz {@code null}.
 */
@Component
@SessionScope
public class DataStorage {

    private Instances einkaeufe;


    /**
     * Entfernt alle Einkaufszeilen aus dem gesetzten Datensatz und behält seine Attributstruktur bei.
     *
     * @throws NullPointerException wenn kein Datensatz gesetzt ist
     */
    public void clearEinkaeufe() {
        this.einkaeufe.clear();
    }

    /**
     * Ermittelt die Anzahl der gespeicherten Einkaufszeilen.
     *
     * @return Anzahl der Einkaufszeilen im gesetzten Datensatz
     * @throws NullPointerException wenn kein Datensatz gesetzt ist
     */
    public int getEinkaeufeSize() {
        return einkaeufe.size();
    }

    /**
     * Ersetzt die gespeicherte Datensatzreferenz.
     *
     * @param instances neuer Weka-Datensatz, der direkt übernommen wird, oder {@code null}
     */
    public void setInstances(Instances instances) {
        this.einkaeufe = instances;
    }

    /**
     * Liefert den veränderbaren Datensatz der Sitzung direkt.
     *
     * @return aktueller Weka-Datensatz oder {@code null}, wenn keiner gesetzt ist
     */
    public Instances getInstances() {
        return einkaeufe;
    }

}
