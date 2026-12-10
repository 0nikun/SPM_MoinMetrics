package de.kaufdort.moinmetrics.model;

/**
 * Repräsentiert eine Einkaufszeile mit Kundenmerkmalen, Einkaufszeitpunkt und Warengruppenwerten als Text.
 *
 * @param geschlecht Geschlecht der Kundin oder des Kunden
 * @param alter Altersgruppe
 * @param kinder Angabe zu Kindern im Haushalt
 * @param familienstand Familienstand
 * @param berufstaetig Angabe zur Berufstätigkeit
 * @param einkaufstag Wochentag des Einkaufs
 * @param einkaufsuhrzeit Zeitraum des Einkaufs
 * @param wohnort Wohnort
 * @param haushaltsnettoeinkommen Kategorie des Haushaltsnettoeinkommens
 * @param einkaufssumme Gesamtbetrag des Einkaufs
 * @param fertiggerichte Einkaufswert der Warengruppe Fertiggerichte
 * @param tiefkuehlware Einkaufswert der Warengruppe Tiefkühlware
 * @param milchprodukte Einkaufswert der Warengruppe Milchprodukte
 * @param backwaren Einkaufswert der Warengruppe Backwaren
 * @param obstGemuese Einkaufswert der Warengruppe Obst und Gemüse
 * @param spirituosen Einkaufswert der Warengruppe Spirituosen
 * @param tiernahrung Einkaufswert der Warengruppe Tiernahrung
 * @param bier Einkaufswert der Warengruppe Bier
 * @param frischfleisch Einkaufswert der Warengruppe Frischfleisch
 * @param drogerieartikel Einkaufswert der Warengruppe Drogerieartikel
 * @param konserven Einkaufswert der Warengruppe Konserven
 * @param kaffeeTee Einkaufswert der Warengruppe Kaffee und Tee
 * @param suessigkeiten Einkaufswert der Warengruppe Süßigkeiten
 * @param wurstwaren Einkaufswert der Warengruppe Wurstwaren
 * @param schreibwaren Einkaufswert der Warengruppe Schreibwaren
 */
public record EinkaufDTO(
        String geschlecht,
        String alter,
        String kinder,
        String familienstand,
        String berufstaetig,
        String einkaufstag,
        String einkaufsuhrzeit,
        String wohnort,
        String haushaltsnettoeinkommen,
        String einkaufssumme,
        String fertiggerichte,
        String tiefkuehlware,
        String milchprodukte,
        String backwaren,
        String obstGemuese,
        String spirituosen,
        String tiernahrung,
        String bier,
        String frischfleisch,
        String drogerieartikel,
        String konserven,
        String kaffeeTee,
        String suessigkeiten,
        String wurstwaren,
        String schreibwaren
) {}
