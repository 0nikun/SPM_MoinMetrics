package de.kaufdort.moinmetrics.controller;

import de.kaufdort.moinmetrics.InvalidCSVException;
import de.kaufdort.moinmetrics.repository.DataStorage;
import de.kaufdort.moinmetrics.service.ImportService;
import de.kaufdort.moinmetrics.service.MetricsService;
import de.kaufdort.moinmetrics.service.TimerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Locale;

/**
 * Verarbeitet CSV-Uploads für die aktuelle HTTP-Sitzung.
 */
@Controller
@SessionScope
public class ImportController {

    private final ImportService importService;
    private final MetricsService metricsService;
    private final TimerService timerService;
    private final DataStorage session;

    /**
     * Erstellt den Controller mit den Abhängigkeiten für den Import.
     *
     * @param importService Dienst zum Prüfen und Laden der CSV-Datei
     * @param metricsService Dienst zum Initialisieren der Auswertung
     * @param session sitzungsgebundener Speicher für die importierten Einkäufe
     * @param timerService Zeitmessung für Import und Initialisierung
     */
    public ImportController(ImportService importService, MetricsService metricsService, DataStorage session, TimerService timerService) {
        this.importService = importService;
        this.metricsService = metricsService;
        this.session = session;
        this.timerService = timerService;
    }

    /**
     * Zeigt das Formular zum Hochladen von Einkaufsdaten an.
     *
     * @param model MVC-Modell für die Begrüßung
     * @return Name der Importansicht
     */
    @GetMapping("/import")
    public String showImport(Model model) {
        model.addAttribute("message", "Willkommen bei MoinMetrics!");
        return "import";
    }

    /**
     * Importiert eine CSV-Datei in die aktuelle Sitzung und initialisiert die Auswertung.
     *
     * @param file hochgeladene Datei aus dem Formularfeld {@code file}
     * @param redirectAttributes Flash-Attribute für Fehlermeldung oder Importergebnis mit Dauer und Anzahl der
     *     Einkäufe
     * @return Weiterleitung zur Auswertung bei Erfolg oder zurück zum Importformular bei einem Importfehler
     */
    @PostMapping("/api/import")
    public String importCSV(
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {
        timerService.startTimer();

        try {
            String fileName = file.getOriginalFilename();

            if (fileName == null || fileName.isEmpty() || file.isEmpty()) {
                throw new InvalidCSVException("Bitte eine nicht leere Datei auswählen.");
            } else if (!fileName.toLowerCase(Locale.ROOT).endsWith(".csv")) {
                throw new InvalidCSVException("Ungültiger Dateityp, bitte eine CSV-Datei (.csv) auswählen.");
            }

            importService.loadCSV(file);
            metricsService.init();
        } catch (InvalidCSVException e) {
            redirectAttributes.addFlashAttribute(
                    "fehler", e.getMessage());
            return "redirect:/import";
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute(
                    "fehler", "Fehler beim Laden der Datei." + e.getMessage());
            return "redirect:/import";
        }

        long duration = timerService.getElapsedTime();

        redirectAttributes.addFlashAttribute(
                "importErgebnis",
                "Datei geladen: " + file.getOriginalFilename() + " (" + duration + "ms) (" + session.getEinkaeufeSize() + " Einkäufe geladen)");


        return "redirect:/metrics";
    }
}
