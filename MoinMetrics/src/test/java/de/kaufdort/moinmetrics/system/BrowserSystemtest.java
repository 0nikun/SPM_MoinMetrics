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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:browser",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "server.servlet.session.persistent=false",
        "server.servlet.session.timeout=1m"
})
abstract class BrowserSystemtest {
    @LocalServerPort
    private int port;
    protected FirefoxDriver browser;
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

    protected void oeffne(String pfad) {
        browser.get("http://localhost:" + port + pfad);
    }

    protected WebElement sichtbar(String selektor) {
        return warten.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(selektor)));
    }

    protected void anmelden() {
        oeffne("/login");
        sichtbar("#username").sendKeys("admin");
        sichtbar("#password").sendKeys("test123");
        sichtbar(".login-form button").click();
        sichtbar(".import-form");
    }

    protected void hochladen(String dateiname) throws IOException {
        var datei = new ClassPathResource("daten/" + dateiname).getFile();
        browser.findElement(By.id("csv")).sendKeys(datei.getAbsolutePath());
        sichtbar(".import-form button").click();
    }

    protected void auswertungOeffnen() throws IOException {
        anmelden();
        hochladen("referenz.csv");
        sichtbar("#metrics-title");
    }

    protected void diagrammeEinblenden() {
        sichtbar(".advanced-toggle").click();
        sichtbar("#metrics-charts");
    }
}
