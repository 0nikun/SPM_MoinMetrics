package de.kaufdort.moinmetrics.system;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:analysezeit",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "server.servlet.session.persistent=false"
})
class AnalysezeitSystemTest {

    @LocalServerPort
    private int port;

    @Test
    void zeigtBeiZehntausendEingelesenenEinkaeufenAlleAnalyseergebnisseInnerhalbVonFuenfSekunden() throws Exception {
        Path datei = Path.of(getClass().getResource("/daten/kd10000.csv").toURI());
        FirefoxDriver browser = new FirefoxDriver(new FirefoxOptions().addArguments("-headless"));
        try {
            browser.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
            browser.get("http://localhost:" + port + "/login");
            browser.findElement(By.id("username")).sendKeys("admin");
            browser.findElement(By.id("password")).sendKeys("test123");
            browser.findElement(By.cssSelector(".login-form button")).click();

            browser.findElement(By.id("csv")).sendKeys(datei.toString());
            browser.findElement(By.cssSelector(".import-form button")).click();
            browser.findElement(By.id("metrics-title"));

            double dauerMs = messzeitBisZurVollstaendigenAnzeige(browser);
            assertTrue(dauerMs <= 5_000, () -> "Analysezeit: %.0f ms (erlaubt: 5000 ms)".formatted(dauerMs));
        } finally {
            browser.quit();
        }
    }

    private double messzeitBisZurVollstaendigenAnzeige(FirefoxDriver browser) {
        Number dauer = (Number) browser.executeAsyncScript("""
                const fertig = arguments[arguments.length - 1];
                // Die letzte Anfrage der Navigation ist GET /metrics nach dem CSV-Import.
                const start = performance.getEntriesByType('navigation')[0].requestStart;
                document.querySelector('#advanced-mode').click();

                function pruefeAnzeige() {
                    const hatDaten = id => document.querySelector('#' + id + ' tr') !== null;
                    const diagramme = document.querySelector('#renderZeit').innerText;
                    if (/^Diagramme geladen [0-9]+ ms$/.test(diagramme)
                            && document.querySelector('#metrics-count').textContent === '10.000'
                            && document.querySelector('#metrics-total.summary-name')
                            && hatDaten('rules-body') && hatDaten('heatmap-body') && hatDaten('confidence-body')) {
                        requestAnimationFrame(() => fertig(performance.now() - start));
                    } else {
                        requestAnimationFrame(pruefeAnzeige);
                    }
                }
                requestAnimationFrame(pruefeAnzeige);
                """);
        return dauer.doubleValue();
    }
}
