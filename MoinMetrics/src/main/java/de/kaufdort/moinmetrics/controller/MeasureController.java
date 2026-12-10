package de.kaufdort.moinmetrics.controller;


import de.kaufdort.moinmetrics.model.MeasureEntity;
import de.kaufdort.moinmetrics.service.MeasureService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * Stellt die Maßnahmenliste bereit und verarbeitet Änderungen aus Formularen und AJAX-Anfragen.
 */
@Controller
public class MeasureController {
    private final MeasureService measureService;

    /**
     * Erstellt den Controller für die Maßnahmenverwaltung.
     *
     * @param measureService Dienst zum Laden und Speichern von Maßnahmen
     */
    public MeasureController(MeasureService measureService) {
        this.measureService = measureService;
    }

    /**
     * Zeigt die gespeicherten Maßnahmen in einer eigenen Ansicht an.
     *
     * @param model MVC-Modell für die Maßnahmenliste
     * @return Name der Maßnahmenansicht
     */
    @GetMapping("/measures")
    public String showMeasures(Model model) {
        model.addAttribute("measures", measureService.getAllMeasures());
        return "/measures";
    }

    /**
     * Legt eine Maßnahme an.
     *
     * @param name Name der neuen Maßnahme
     * @param beschreibung Beschreibung der neuen Maßnahme
     * @param requestedWith optionaler Header {@code X-Requested-With}
     * @param model MVC-Modell für die aktualisierte Maßnahmenliste bei AJAX-Aufrufen
     * @return Listenfragment für {@code XMLHttpRequest}, sonst Weiterleitung zum Maßnahmenbereich
     */
    @PostMapping("/api/measures/create")
    public String createMeasure(
            @RequestParam("name") String name,
            @RequestParam("beschreibung") String beschreibung,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
            Model model
    ) {
        measureService.saveMeasure(name, beschreibung);
        return measuresResponse(requestedWith, model);
    }

    /**
     * Aktualisiert eine vorhandene Maßnahme.
     *
     * @param id Kennung der Maßnahme
     * @param name neuer Name
     * @param beschreibung neue Beschreibung
     * @param requestedWith optionaler Header {@code X-Requested-With}
     * @param model MVC-Modell für die aktualisierte Maßnahmenliste bei AJAX-Aufrufen
     * @return Listenfragment für {@code XMLHttpRequest}, sonst Weiterleitung zum Maßnahmenbereich
     */
    @PostMapping("/api/measures/update")
    public String updateMeasure(
            @RequestParam("id") Long id,
            @RequestParam("name") String name,
            @RequestParam("beschreibung") String beschreibung,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
            Model model
    ) {
        measureService.updateMeasure(id, name, beschreibung);
        return measuresResponse(requestedWith, model);
    }

    /**
     * Löscht eine Maßnahme anhand ihrer Kennung.
     *
     * @param id Kennung der Maßnahme
     * @param requestedWith optionaler Header {@code X-Requested-With}
     * @param model MVC-Modell für die aktualisierte Maßnahmenliste bei AJAX-Aufrufen
     * @return Listenfragment für {@code XMLHttpRequest}, sonst Weiterleitung zum Maßnahmenbereich
     */
    @PostMapping("/api/measures/delete")
    public String deleteMeasure(
            @RequestParam("id") Long id,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
            Model model
    ) {
        measureService.deleteMeasure(id);
        return measuresResponse(requestedWith, model);
    }

    private String measuresResponse(String requestedWith, Model model) {
        if ("XMLHttpRequest".equals(requestedWith)) {
            model.addAttribute("measures", measureService.getAllMeasures());
            return "measures :: massnahmen";
        }
        return "redirect:/metrics#massnahmen";
    }

    /**
     * Lädt eine einzelne Maßnahme.
     *
     * @param id Kennung der Maßnahme
     * @return gespeicherte Maßnahme oder {@code null}, falls die Kennung unbekannt ist
     */
    @GetMapping("/api/measures/get")
    public MeasureEntity getMeasure(
            @RequestParam("id") Long id
    ) {
        return measureService.getMeasureById(id);
    }

    /**
     * Lädt die gespeicherten Maßnahmen.
     *
     * @return Liste aller Maßnahmen
     */
    @PostMapping("/api/measures/getAll")
    public List<MeasureEntity> getAllMeasures() {
        return measureService.getAllMeasures();
    }
}
