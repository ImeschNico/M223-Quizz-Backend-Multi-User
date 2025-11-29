package com.wiss.quizbackend.config;


import com.wiss.quizbackend.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


/**
 * Spring Security Konfiguration - Der "Bauplan" für unser Sicherheitssystem
 *
 * Analogie: Das ist wie der Sicherheitsplan eines Bürogebäudes, der festlegt:
 * - Welche Bereiche sind öffentlich? (Empfangshalle)
 * - Welche Bereiche brauchen einen Ausweis? (Büros)
 * - Wo werden die Ausweis-Lesegeräte installiert? (JWT Filter)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }


    /**
     * Bean 1
     * PasswordEncoder Bean für BCrypt Hashing.
     *
     * Work Factor 12 bedeutet:
     * - 2^12 = 4096 Hash-Iterationen
     * - Ca. 250ms pro Passwort auf modernen CPUs
     * - Guter Kompromiss zwischen Sicherheit und Performance
     *
     * @return BCryptPasswordEncoder mit Stärke 12
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        //Work Factor 10-12 ist stadard, 14+ für hochsensible Daten
        return new BCryptPasswordEncoder();
    }

    /**
     * Bean #2: Authentication Manager
     *
     * Analogie: Der Empfangsmitarbeiter, der Ausweise ausstellt
     * - Prüft ob Username + Passwort stimmen
     * - Gibt bei Erfolg einen JWT Token aus
     */
    @Bean
    public AuthenticationManager authenticationManager(
        AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Bean #3: Security Filter Chain ⭐ WICHTIGSTER TEIL!
     *
     * Analogie: Der Gebäudeplan mit allen Sicherheitsregeln
     * - Definiert öffentliche Bereiche (Empfangshalle)
     * - Definiert geschützte Bereiche (Büros)
     * - Konfiguriert wie Ausweise geprüft werden (JWT Filter)
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // SCHRITT 1: CSRF deaktivieren
                // Warum? Bei JWT nicht nötig, da stateless (kein Cookie)
                .csrf(csrf -> csrf.disable())

                // SCHRITT 2: CORS konfigurieren
                // Warum? Damit unser React Frontend das Backend aufrufen kann
                .cors(cors -> cors.configure(http))

                // SCHRITT 3: Authorization Rules - WER DARF WO REIN? 🚪
                // Request Authorization Rules
                .authorizeHttpRequests(auth -> auth
                        // Auth Endpoints müssen öffentlich sein
                        .requestMatchers(
                                "/api/auth/**",     // Login & Register - jeder darf rein
                                "/swagger-ui/**",   // API Dokumentation - öffentlich
                                "/v3/api-docs/**" ,
                                "/api/questions/**",// OpenAPI Docs - öffentlich
                                "/api/quiz/**"
                        ).permitAll()

                        .requestMatchers("/api/questions/**").permitAll()

                        // 🔒 ALLE anderen Endpoints benötigen
                        // einen gültigen Ausweis (JWT)
                        .anyRequest().authenticated()
                )
                // SCHRITT 4: Session Management auf STATELESS setzen
                // Warum? Wir benutzen JWT, nicht Sessions/Cookies
                // Analogie: Keine Besucherliste führen, nur Ausweise prüfen
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
        // NEU: JWT Filter HINZUFÜGEN
        // Der Filter wird VOR dem
        // UsernamePasswordAuthenticationFilter ausgeführt
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
