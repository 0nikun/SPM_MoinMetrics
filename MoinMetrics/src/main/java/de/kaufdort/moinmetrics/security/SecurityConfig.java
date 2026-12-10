package de.kaufdort.moinmetrics.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Konfiguriert Formularanmeldung, Sitzungsverwaltung und Zugriffsschutz der Webanwendung.
 */
@Configuration
public class SecurityConfig {

    /**
     * Erlaubt öffentliche Zugriffe auf die Anmeldung, Fehlerseiten und statische CSS- und JavaScript-Dateien.
     * Erfordert für die übrigen Anfragen eine Anmeldung und öffnet danach die Importseite.
     *
     * @param http Konfiguration für die HTTP-Sicherheit
     * @return Filterkette mit Zugriffsregeln, Formularanmeldung und Abmeldung
     * @throws Exception wenn Spring Security die Filterkette nicht konfigurieren oder erstellen kann
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(
                                "/login",
                                "/error",
                                "/css/**",
                                "/js/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/import", true)
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .invalidSessionUrl("/login?timeout")
                )
                .logout(logout -> logout
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    /**
     * Stellt einen Encoder bereit, der das Verfahren anhand des Präfixes des gespeicherten Passwort-Hashes
     * auswählt.
     *
     * @return delegierender Passwort-Encoder von Spring Security
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories
                .createDelegatingPasswordEncoder();
    }

    /**
     * Registriert das vordefinierte Anwendungskonto mit der Rolle {@code USER} im Arbeitsspeicher.
     *
     * @param encoder Encoder für das Passwort des Kontos
     * @return Benutzerdienst mit dem vorkonfigurierten Konto
     */
    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder encoder) {

        var user = User.withUsername("admin")
                .password(encoder.encode("test123"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(user);
    }
}
