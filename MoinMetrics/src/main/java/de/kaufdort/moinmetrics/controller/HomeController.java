package de.kaufdort.moinmetrics.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Leitet Aufrufe der Startseite zur Anmeldung weiter.
 */
@Controller
public class HomeController {

    /**
     * Bereitet die Begrüßung vor und leitet zur Anmeldeseite weiter.
     *
     * @param model MVC-Modell für die Begrüßung
     * @return Weiterleitung nach {@code /login}
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("message", "Willkommen bei MoinMetrics!");
        return "redirect:/login";
    }
}
