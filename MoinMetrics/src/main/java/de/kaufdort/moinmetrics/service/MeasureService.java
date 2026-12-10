package de.kaufdort.moinmetrics.service;

import de.kaufdort.moinmetrics.model.MeasureEntity;
import de.kaufdort.moinmetrics.repository.MeasureRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Verwaltet die dauerhaft gespeicherten Maßnahmen.
 */
@Service
public class MeasureService {

    private final MeasureRepository measureRepository;

    /**
     * Erstellt den Dienst für die Maßnahmenverwaltung.
     *
     * @param measureRepository Repository für den Datenbankzugriff
     */
    public MeasureService(MeasureRepository measureRepository) {
        this.measureRepository = measureRepository;
    }

    /**
     * Legt eine Maßnahme in der Datenbank an.
     *
     * @param name Name der neuen Maßnahme
     * @param beschreibung Beschreibung der neuen Maßnahme
     */
    public void saveMeasure(String name, String beschreibung) {
        MeasureEntity measureEntity = new MeasureEntity();
        measureEntity.setName(name);
        measureEntity.setBeschreibung(beschreibung);
        measureRepository.save(measureEntity);
    }

    /**
     * Sucht eine Maßnahme anhand ihrer Kennung.
     *
     * @param id Kennung der Maßnahme
     * @return gespeicherte Maßnahme oder {@code null}, falls die Kennung unbekannt ist
     */
    public MeasureEntity getMeasureById(Long id) {
        return measureRepository.findById(id).orElse(null);
    }

    /**
     * Lädt alle gespeicherten Maßnahmen.
     *
     * @return Liste der Maßnahmen ohne zugesicherte Sortierung
     */
    public List<MeasureEntity> getAllMeasures() {
        return measureRepository.findAll();
    }

    /**
     * Speichert den neuen Namen und die neue Beschreibung für eine vorhandene Maßnahme.
     * Bei unbekannter Kennung bleibt der Datenbestand unverändert.
     *
     * @param id Kennung der Maßnahme
     * @param name neuer Name
     * @param beschreibung neue Beschreibung
     */
    public void updateMeasure(Long id, String name, String beschreibung) {
        MeasureEntity measureEntity = measureRepository.findById(id).orElse(null);
        if (measureEntity != null) {
            measureEntity.setName(name);
            measureEntity.setBeschreibung(beschreibung);
            measureRepository.save(measureEntity);
        }
    }

    /**
     * Entfernt die Maßnahme mit der angegebenen Kennung.
     *
     * @param id Kennung der Maßnahme
     */
    public void deleteMeasure(Long id) {
        measureRepository.deleteById(id);
    }

    /**
     * Entfernt sämtliche gespeicherten Maßnahmen aus der Datenbank.
     */
    public void deleteAllMeasures() {
        measureRepository.deleteAll();
    }
}
