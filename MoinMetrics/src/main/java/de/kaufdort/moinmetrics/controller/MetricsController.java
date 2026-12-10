package de.kaufdort.moinmetrics.controller;

import de.kaufdort.moinmetrics.model.AprioriRuleDTO;
import de.kaufdort.moinmetrics.service.MeasureService;
import de.kaufdort.moinmetrics.service.MetricsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * Stellt die Auswertungsseite und ihre Kennzahlen bereit. Die Kennzahlen-Endpunkte
 * setzen einen zuvor in die aktuelle Sitzung importierten Datensatz voraus.
 */
@Controller()
public class MetricsController {

    private final MetricsService metricsService;
    private final MeasureService measureService;

    /**
     * Erstellt den Controller für die Auswertung und die zugehörige Maßnahmenliste.
     *
     * @param metricsService Dienst zur Berechnung der Kennzahlen
     * @param measureService Dienst zum Laden der Maßnahmen
     */
    public MetricsController(MetricsService metricsService, MeasureService measureService) {
        this.metricsService = metricsService;
        this.measureService = measureService;
    }

    /**
     * Zeigt bei vorhandenen Einkaufsdaten die Auswertung mit den gespeicherten Maßnahmen an.
     *
     * @param model MVC-Modell für die Maßnahmenliste
     * @return Name der Auswertungsansicht oder bei fehlenden Einkaufsdaten der Importansicht
     */
    @GetMapping("/metrics")
    public String metrics(Model model) {
        if (metricsService.hasData()) {
            model.addAttribute("measures", measureService.getAllMeasures());
            return "metrics";
        } else {
            return "import";
        }
    }

    /**
     * Liefert die Größe des importierten Datensatzes.
     *
     * @return Anzahl der Einkaufszeilen
     */
    @ResponseBody
    @GetMapping("/api/metrics/count")
    public int count() {
        return metricsService.dataCount();
    }

    /**
     * Liefert die Summe der Einkaufssummen des importierten Datensatzes.
     *
     * @return Gesamtumsatz als Ganzzahl
     */
    @ResponseBody
    @GetMapping("/api/metrics/total")
    public int total() {
        return metricsService.total();
    }

    /**
     * Liefert den Umsatz nach Einkaufstag.
     *
     * @return Einkaufstage mit ihrem jeweiligen Umsatz
     */
    @ResponseBody
    @GetMapping("/api/metrics/dayByRevenue")
    public Map<String, Integer> dayByRevenue() {
        return metricsService.getDayRevenue();
    }

    /**
     * Liefert die Anzahl der Einkäufe nach Einkaufstag.
     *
     * @return Einkaufstage mit ihrer jeweiligen Anzahl an Einkaufszeilen
     */
    @ResponseBody
    @GetMapping("/api/metrics/dayByCustomers")
    public Map<String, Integer> dayByCustomers() {
        return metricsService.mapDayCustomer();
    }

    /**
     * Liefert den Umsatz nach Einkaufszeitraum.
     *
     * @return Einkaufszeiträume mit ihrem jeweiligen Umsatz
     */
    @ResponseBody
    @GetMapping("/api/metrics/timeByRevenue")
    public Map<String, Integer> timeByRevenue() {
        return metricsService.mapTimeRevenue();
    }

    /**
     * Liefert die Anzahl der Einkäufe nach Einkaufszeitraum.
     *
     * @return Einkaufszeiträume mit ihrer jeweiligen Anzahl an Einkaufszeilen
     */
    @ResponseBody
    @GetMapping("/api/metrics/timeByCustomers")
    public Map<String, Integer> timeByCustomers() {
        return metricsService.getTimeCustomer();
    }

    /**
     * Liefert den Umsatz nach Einkaufstag und Einkaufszeitraum.
     *
     * @return Einkaufstage mit jeweils einer Zuordnung von Einkaufszeitraum zu Umsatz
     */
    @ResponseBody
    @GetMapping("/api/metrics/timeByRevenueEachDay")
    public Map<String, Map<String, Integer>> timeByRevenueEachDay() {
        return metricsService.mapTimeRevenueDay();
    }

    /**
     * Liefert Apriori-Regeln für gemeinsam gekaufte Warengruppen.
     *
     * @return Regeln mit Prämisse, Folge, Confidence, Support und Lift
     */
    @ResponseBody
    @GetMapping("/api/metrics/itemsBoughtTogether")
    public List<AprioriRuleDTO> itemsBoughtTogether() {
        return metricsService.getItemsBoughtTogether();
    }

    /**
     * Liefert die Support-Werte für die Heatmap der Warengruppenpaare.
     *
     * @return symmetrische Zuordnung der Anteile gemäß {@link MetricsService#getItemsSupportMatrix()}
     */
    @ResponseBody
    @GetMapping("/api/metrics/itemsSupportHeatmap")
    public Map<String, Map<String, Double>> itemsSupportHeatmap() {
        return metricsService.getItemsSupportMatrix();
    }

    /**
     * Liefert die gerichteten Confidence-Werte für die Heatmap der Warengruppenpaare.
     *
     * @return Zuordnung von Prämisse zu Folge gemäß {@link MetricsService#getItemsConfidenceMatrix()}
     */
    @ResponseBody
    @GetMapping("/api/metrics/itemsConfidenceHeatmap")
    public Map<String, Map<String, Double>> itemsConfidenceHeatmap() {
        return metricsService.getItemsConfidenceMatrix();
    }

    /**
     * Liefert die Umsätze der einzelnen Warengruppen.
     *
     * @return Warengruppen mit ihren jeweiligen Umsätzen
     */
    @ResponseBody
    @GetMapping("/api/metrics/itemByRevenue")
    public Map<String, Integer> itemByRevenue() {
        return metricsService.mapItemRevenue();
    }

    /**
     * Liefert eine Warengruppe mit dem höchsten Umsatz.
     *
     * @return Eintrag mit Warengruppe und Umsatz
     */
    @ResponseBody
    @GetMapping("/api/metrics/bestItemByRevenue")
    public Map.Entry<String, Integer> bestItemsByRevenue() {
        return metricsService.getMostRevenueItem();
    }

    /**
     * Liefert eine Warengruppe mit dem niedrigsten Umsatz.
     *
     * @return Eintrag mit Warengruppe und Umsatz
     */
    @ResponseBody
    @GetMapping("/api/metrics/worstItemByRevenue")
    public Map.Entry<String, Integer> worstItemsByRevenue() {
        return metricsService.getLeastRevenueItem();
    }

    /**
     * Liefert die Deckungsbeiträge der einzelnen Warengruppen.
     *
     * @return Warengruppen mit ihren jeweiligen Deckungsbeiträgen
     */
    @ResponseBody
    @GetMapping("/api/metrics/itemByMargin")
    public Map<String, Double> itemByMargin() {
        return metricsService.mapItemMargin();
    }

}
