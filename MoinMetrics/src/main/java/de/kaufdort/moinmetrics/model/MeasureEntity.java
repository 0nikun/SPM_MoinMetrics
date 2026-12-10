package de.kaufdort.moinmetrics.model;

import jakarta.persistence.*;

/**
 * Repräsentiert eine in der Datenbank gespeicherte Maßnahme mit Name und Beschreibung.
 */
@Entity
@Table(name = "measures")
public class MeasureEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String beschreibung;


    /**
     * Liefert die von der Datenbank vergebene Kennung.
     *
     * @return Kennung oder {@code null}, solange noch keine Kennung vergeben wurde
     */
    public Long getId() {
        return id;
    }

    /**
     * Liefert den Namen der Maßnahme.
     *
     * @return aktueller Name
     */
    public String getName() {
        return name;
    }

    /**
     * Liefert den Beschreibungstext der Maßnahme.
     *
     * @return aktuelle Beschreibung
     */
    public String getBeschreibung() {
        return beschreibung;
    }

    /**
     * Setzt den Namen der Maßnahme.
     *
     * @param name neuer Name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Setzt den Beschreibungstext der Maßnahme.
     *
     * @param beschreibung neue Beschreibung
     */
    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }
}
