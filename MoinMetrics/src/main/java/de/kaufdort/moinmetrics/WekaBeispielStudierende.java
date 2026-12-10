package de.kaufdort.moinmetrics;

import weka.associations.Apriori;
import weka.associations.AssociationRule;
import weka.classifiers.rules.ZeroR;
import weka.clusterers.SimpleKMeans;
import weka.core.Instances;
import weka.core.converters.ArffLoader;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.NumericCleaner;
import weka.filters.unsupervised.attribute.NumericToNominal;

import java.io.InputStream;
import java.io.IOException;
import java.util.List;




/**
 * Eigenständiges Weka-Beispiel für häufigste Werte, Cluster, Apriori-Regeln und absolute Häufigkeiten.
 * Der eingebettete ARFF-Datensatz enthält 25 Attribute. Die Indizes 0 bis 8 beschreiben Kundendaten
 * und Einkaufsverhalten, Index 9 die Einkaufssumme und die Indizes 10 bis 24 die Warengruppen.
 *
 * @author Hilke Fasse
 */

public class WekaBeispielStudierende {


    /**
     * Gruppiert den Datensatz mit Wekas {@link SimpleKMeans}.
     *
     * @param daten zu gruppierender Datensatz ohne gesetztes Klassenattribut
     * @param number gewünschte Anzahl der Cluster
     * @return Clusterzentren als Text mit einem Zentrum pro Zeile
     * @throws Exception wenn die gewünschte Clusterzahl ungültig ist oder Weka das Modell nicht erstellen kann
     */
    String findCluster(Instances daten, int number) throws Exception {
        String[] result;

        SimpleKMeans model = new SimpleKMeans();
        model.setNumClusters(number);

        model.buildClusterer(daten);

        // Final cluster centroids holen
        result = model.getClusterCentroids().toString().split("@data\n");
        return (result[1] + "\n");
    }

    // Hilfsmethode, um fuer die Auswertung unnoetige Angaben rauszuloeschen
    private String clearAprioriList(String oneRule) {
        String temp = "";

        // Weka-blabla raus loeschen
        for (int i = 0; i < oneRule.length(); i++) {
            Character a = oneRule.charAt(i);
            if ((Character.isLetter(a)) || (a == ',')) {
                temp = temp + a;
            }
        }
        return temp;
    }

    /**
     * Ermittelt Apriori-Regeln für gemeinsam gekaufte Warengruppen.
     *
     * @param daten Eingabedatensatz, für die Warenkorbanalyse mit den Warengruppenspalten
     * @return eine Textdarstellung von Prämisse und Folge pro gefundener Regel
     * @throws Exception wenn Weka die Daten nicht filtern oder keine Assoziationsanalyse durchführen kann
     */
    String[] makeApriori(Instances daten) throws Exception {

        // umwandeln in gekauft / nicht gekauft (0/1)
        NumericCleaner nc = new NumericCleaner();
        nc.setMaxThreshold(1.0); // Schwellwert auf 1 setzen
        nc.setMaxDefault(1.0); // alles ueber Schwellwert durch 1 ersetzen
        nc.setInputFormat(daten);
        daten = Filter.useFilter(daten, nc); // Filter anwenden.

        // Die Daten als nominale und nicht als numerische Daten setzen
        NumericToNominal num2nom = new NumericToNominal();
        num2nom.setAttributeIndices("first-last");
        num2nom.setInputFormat(daten);
        daten = Filter.useFilter(daten, num2nom);

        Apriori model = new Apriori();
        model.buildAssociations(daten);

        List<AssociationRule> rulesA = model.getAssociationRules().getRules();
        int anzRules = rulesA.size();

        String[] tmp = new String[anzRules];

        // Ergebnis huebsch zusammensetzen
        for (int i = 0; i < anzRules; i++) {
            tmp[i] = clearAprioriList(rulesA.get(i).getPremise().toString()) + " ==> "
                    + clearAprioriList(rulesA.get(i).getConsequence().toString());
        }
        return tmp;
    }

    /**
     * Ermittelt mit {@link ZeroR} den häufigsten nominalen Wert oder bei numerischen Attributen den Mittelwert.
     * Das gewählte Attribut bleibt im übergebenen Datensatz als Klassenattribut gesetzt.
     *
     * @param daten auszuwertender Weka-Datensatz
     * @param index nullbasierter Index des auszuwertenden Attributs
     * @return Vorhersage des ZeroR-Modells als Text
     * @throws Exception wenn Weka für das gewählte Attribut kein ZeroR-Modell erstellen kann
     */
    String findMaximum(Instances daten, int index) throws Exception {
        String[] max;

        ZeroR za = new ZeroR(); // wekafunktion

        daten.setClass(daten.attribute(index)); // Attribut dessen Maximum
        // ermittelt werden soll
        za.buildClassifier(daten);

        max = za.toString().split(": "); // weka -blabla wegnehmen

        return (max[1]);
    }

    /**
     * Gibt die absoluten Häufigkeiten eines nominalen Attributs aus.
     *
     * @param daten auszuwertender Weka-Datensatz
     * @param index nullbasierter Index des nominalen Attributs
     * @return Attributname mit den formatierten Häufigkeiten
     */
    String attDistributionAbsolute(Instances daten, int index) {
        int attCount;
        int attNum = index;
        String result;

        result = daten.attribute(attNum).name() + ": ";

        // Anzahl der moeglichen Werte
        attCount = daten.attributeStats(attNum).distinctCount;

        for (int i = 0; i < attCount; i++) {
            result += "\"" + daten.attribute(attNum).value(i) + "\"" + " = "
                    + daten.attributeStats(attNum).nominalCounts[i] + "  ";
        }

        return result;
    }


    /**
     * Lädt den eingebetteten ARFF-Beispieldatensatz und gibt die Weka-Auswertungen auf der Konsole aus.
     *
     * @param args ungenutzte Kommandozeilenargumente
     * @throws Exception wenn der Datensatz nicht geladen oder eine Weka-Analyse nicht ausgeführt werden kann
     */
    public static void main(String[] args) throws Exception {

        Instances alleDaten;
        Instances nurWaren;
        Instances nurKunden;
        Instances arffDaten;

        WekaBeispielStudierende dt = new WekaBeispielStudierende();

        // Vorbereitete ARFF-Datei aus den Ressourcen laden. Nicht gekaufte
        // Waren sind darin bereits als fehlende Werte (?) eingetragen.
        try (InputStream input = WekaBeispielStudierende.class
                .getResourceAsStream("/daten/kd100.arff")) {
            if (input == null) {
                throw new IOException("Die Beispieldatei /daten/kd100.arff wurde nicht gefunden.");
            }
            ArffLoader loader = new ArffLoader();
            loader.setSource(input);
            alleDaten = loader.getDataSet();
        }
        // findMaximum setzt das Klassenattribut; andere Analysen behalten
        // deshalb eine unabhaengige Datenkopie ohne Klassenattribut.
        arffDaten = new Instances(alleDaten);

        /*
         * ******************* Start der Auswertungen ***********************
         */

        // Top-Werte ermitteln
        System.out.println(">>>>>--- Top-Wert ermitteln ----\n");
        System.out.println("Haeufigste Altersgruppe: " + dt.findMaximum(arffDaten, 1) + " Jahre\n");


        // Clusteranalyse mit 5 Clustern ueber alle Daten
        System.out.println(">>>>>--- Clusteranalyse ueber alle Daten, 5 Cluster ---\n");
        System.out.println(dt.findCluster(alleDaten, 5));

        // Waren rausnehmen, nur Kundendaten stehen lassen
        nurKunden = new Instances(alleDaten);
        for (int i = 0; i < 16; i++) {
            nurKunden.deleteAttributeAt(9); // einzelnes Attribut rausnehmen
        }

        // Clusteranalyse mit 3 Clustern ueber die Kundendaten
        System.out.println(">>>>>--- Clusteranalyse ueber die Kundendaten, 3 Cluster ---\n");
        System.out.println(dt.findCluster(nurKunden, 3));

        // Kundendaten rausnehmen, nur Warenkoerbe stehen lassen
        nurWaren = new Instances(alleDaten);
        for (int i = 0; i < 10; i++) {
            nurWaren.deleteAttributeAt(0); // ein einzelnes Attribut rausnehmen
        }

        // Assoziationsanalyse der gekauften Waren
        System.out.println(">>>>>--- Apriori-Analyse (Waren die zusammen gekauft wurden) ---\n");
        String[] aprioriResult = dt.makeApriori(nurWaren);
        for (int i = 0; i < aprioriResult.length; i++) {
            System.out.println(aprioriResult[i]);
        }

        // Verteilung der einzelnen Attribute Kundendaten und Einkaufsverhalten
        System.out.println("\n>>>>>--- Verteilung der einzelnen Attribute (absolute Zahlen) ---\n");

        for (int i = 0; i <= 8; i++) {
            System.out.println(dt.attDistributionAbsolute(nurKunden, i));
        }

    }
}

