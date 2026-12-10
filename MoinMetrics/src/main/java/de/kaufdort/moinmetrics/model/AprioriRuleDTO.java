package de.kaufdort.moinmetrics.model;

/**
 * Repräsentiert eine Apriori-Assoziationsregel für gemeinsam gekaufte Warengruppen.
 *
 * @param premise Prämisse der Regel in der Weka-Darstellung
 * @param conclusion Folge der Regel in der Weka-Darstellung
 * @param confidence Anteil der Einkäufe mit Prämisse, die auch die Folge enthalten
 * @param support Anteil aller Einkäufe, die sowohl Prämisse als auch Folge enthalten
 * @param lift Verhältnis der Confidence zur allgemeinen Häufigkeit der Folge
 */
public record AprioriRuleDTO(
        String premise,
        String conclusion,
        double confidence,
        double support,
        double lift
) {
}
