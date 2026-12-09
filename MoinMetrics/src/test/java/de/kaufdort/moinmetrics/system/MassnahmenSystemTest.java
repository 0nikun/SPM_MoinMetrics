package de.kaufdort.moinmetrics.system;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.repository.MeasureRepository;
import org.junit.jupiter.api.AfterEach;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;

class MassnahmenSystemTest extends BrowserSystemtest {

    @Autowired
    private MeasureRepository repository;

    @AfterEach
    void leereTestdatenbank() {
        repository.deleteAll();
    }

    @Test
    void zeigtNeuErfassteMassnahmeNachErneutemSeitenaufruf() throws Exception {
        auswertungOeffnen();
        massnahmeAnlegen();
        browser.navigate().refresh();
        assertEquals("Probierstand", sichtbar(".measures-table tbody td").getText());
        assertEquals("Am Eingang", sichtbar(".measure-description").getText());
    }

    @Test
    void zeigtBearbeiteteMassnahmeUndEntferntSieNachDemLoeschen() throws Exception {
        auswertungOeffnen();
        massnahmeAnlegen();
        sichtbar(".measure-edit summary").click();
        var beschreibung = sichtbar(".measure-editor textarea");
        beschreibung.clear();
        beschreibung.sendKeys("Am Ausgang");
        sichtbar(".measure-editor button[type=submit]").click();
        warten.until(ExpectedConditions.textToBe(By.cssSelector(".measure-description"), "Am Ausgang"));
        sichtbar(".measure-delete").click();
        warten.until(ExpectedConditions.textToBe(By.cssSelector(".measure-status"), "Maßnahme gelöscht."));
        browser.navigate().refresh();
        sichtbar("#massnahmen");
        assertTrue(browser.findElements(By.cssSelector(".measures-table tbody")).isEmpty());
    }

    private void massnahmeAnlegen() {
        sichtbar(".measure-create summary").click();
        sichtbar("#measure-name").sendKeys("Probierstand");
        sichtbar("#measure-description").sendKeys("Am Eingang");
        sichtbar(".measure-create button").click();
        warten.until(ExpectedConditions.textToBe(By.cssSelector(".measure-status"), "Maßnahme gespeichert."));
    }
}
