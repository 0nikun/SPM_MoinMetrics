package de.kaufdort.moinmetrics.controller;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HomeControllerTest {

    @Test
    void leitetVonDerStartseiteZurAnmeldungWeiter() {
        HomeController controller = new HomeController();

        String ansicht = controller.home(new ExtendedModelMap());

        assertEquals("redirect:/login", ansicht);
    }
}
