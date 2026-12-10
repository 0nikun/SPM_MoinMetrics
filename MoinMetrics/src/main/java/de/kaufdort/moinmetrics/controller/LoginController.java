package de.kaufdort.moinmetrics.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Stellt das Anmeldeformular für Spring Security bereit.
 */
@Controller
public class LoginController {

    /**
     * Zeigt das Anmeldeformular mit einer Begrüßung an.
     *
     * @param model MVC-Modell für die Begrüßung
     * @return Name der Anmeldeansicht
     */
    @GetMapping("/login")
    public String home(Model model) {
        model.addAttribute("message", "Willkommen bei MoinMetrics!");
        return "login";
    }
}
