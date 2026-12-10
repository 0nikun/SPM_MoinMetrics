package de.kaufdort.moinmetrics.system;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.time.Duration;

/**
 * Basis für Browsertests mit einem lokalen Spring-Boot-Server und einer eigenen Firefox-Instanz pro Test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:browser",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "server.servlet.session.persistent=false",
        "server.servlet.session.timeout=1m"
})
abstract class BrowserSystemtest {
    @LocalServerPort
    private int port;
    /**
     * Firefox-Instanz des aktuellen Tests.
     */
    protected FirefoxDriver browser;
    /**
     * Wartezeit für Browserbedingungen mit einem Zeitlimit von zehn Sekunden.
     */
    protected WebDriverWait warten;

    @BeforeEach
    void starteBrowser() {
        browser = new FirefoxDriver(new FirefoxOptions().addArguments("-headless"));
        warten = new WebDriverWait(browser, Duration.ofSeconds(10));
    }

    @AfterEach
    void schliesseBrowser() {
        if (browser != null) {
            browser.quit();
        }
    }

    /**
     * Öffnet einen Pfad auf dem lokalen Testserver.
     *
     * @param pfad Pfad ab dem Wurzelverzeichnis mit führendem Schrägstrich
     */
    protected void oeffne(String pfad) {
        browser.get("http://localhost:" + port + pfad);
    }

    /**
     * Wartet, bis ein passendes Element sichtbar ist.
     *
     * @param selektor CSS-Selektor des erwarteten Elements
     * @return sichtbares Element
     */
    protected WebElement sichtbar(String selektor) {
        return warten.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(selektor)));
    }

    /**
     * Meldet das Testkonto über das Loginformular an und wartet auf die Importseite.
     */
    protected void anmelden() {
        oeffne("/login");
        sichtbar("#username").sendKeys("admin");
        sichtbar("#password").sendKeys("test123");
        sichtbar(".login-form button").click();
        sichtbar(".import-form");
    }

    /**
     * Sendet eine CSV-Testressource über das sichtbare Importformular ab.
     *
     * @param dateiname Name der Datei im Ressourcenverzeichnis {@code daten}
     * @throws IOException wenn die Testressource nicht als Datei aufgelöst werden kann
     */
    protected void hochladen(String dateiname) throws IOException {
        var datei = new ClassPathResource("daten/" + dateiname).getFile();
        browser.findElement(By.id("csv")).sendKeys(datei.getAbsolutePath());
        sichtbar(".import-form button").click();
    }

    /**
     * Meldet das Testkonto an, lädt den Referenzdatensatz hoch und wartet auf die Auswertungsseite.
     *
     * @throws IOException wenn die Referenzdatei nicht aufgelöst werden kann
     */
    protected void auswertungOeffnen() throws IOException {
        anmelden();
        hochladen("referenz.csv");
        sichtbar("#metrics-title");
    }

    /**
     * Öffnet den erweiterten Auswertungsbereich und wartet auf die sichtbaren Diagramme.
     */
    protected void diagrammeEinblenden() {
        sichtbar(".advanced-toggle").click();
        sichtbar("#metrics-charts");
    }
}
