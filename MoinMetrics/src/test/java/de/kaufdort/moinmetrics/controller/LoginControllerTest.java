package de.kaufdort.moinmetrics.controller;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoginControllerTest {

    @Test
    void zeigtLoginansichtMitWillkommensnachricht() {
        LoginController controller = new LoginController();
        ExtendedModelMap model = new ExtendedModelMap();

        String ansicht = controller.home(model);

        assertEquals("login", ansicht);
        assertEquals("Willkommen bei MoinMetrics!", model.getAttribute("message"));
    }
}
