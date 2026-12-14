package eu.powercoffy.progettows.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/*
 * Questa classe definisce:
 * Come codificare le passw (BCrypt)
 * Come autenticare gli utenti (DaoAuthenticationProvider)
 * Quali URL sono publici e quali richiedono atenticazione
 * Login e logout
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    /*codifica le password*/
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /*combina UserDetailsService e PasswordEncoder
    Carica i dati utente dal database e verifica la password*/
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService); //richiede l'ggetto tramite Il Service
        authProvider.setPasswordEncoder(passwordEncoder()); // Confronta le password

        return authProvider; //oggetto utente validato
    }

    /*riceve l'ggetto utente e crea oggetto atuteticato e lo restituisce al Controller*/
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /*definisce le regole di sicurezza,applica i filtri*/
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Abilita CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Disabilita CSRF per API REST
            .csrf(csrf -> csrf.disable())

            // Stabilisce la sessione e crea il cookie e lo invia al browser
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
            )

            // Configurazione delle autorizzazioni
            .authorizeHttpRequests(auth -> auth
                // Pagine accessibili senza autenticazione
                .requestMatchers(
                    "/",
                    "/cliente/accedi.html",
                    "/cliente/registrati.html",
                    "/manutenzione/accedi.html",
                    "/gestore/accedi.html",
                    "/distributore/**",
                    "/assets/**",
                    "/api/auth/**",
                    "/api/manutentori/xml",
                    "/api/distributori/xml",
                    "/api/clienti/xml"
                ).permitAll()

                // Endpoint riservati ai CLIENTI
                .requestMatchers("/cliente/**", "/api/clienti/**")
                    .hasRole("CLIENTE")

                // Lettura distributori accessibile a CLIENTI, MANUTENTORI e GESTORI
                .requestMatchers(HttpMethod.GET, "/api/distributori/**")
                    .hasAnyRole("CLIENTE", "MANUTENTORE", "GESTORE")

                // Manutenzione distributori (ripristino forniture, risoluzione guasti, cambio stato)
                .requestMatchers(HttpMethod.POST, "/api/distributori/*/ripristina-forniture")
                    .hasAnyRole("MANUTENTORE", "GESTORE")
                .requestMatchers(HttpMethod.POST, "/api/distributori/*/risolvi-guasti")
                    .hasAnyRole("MANUTENTORE", "GESTORE")
                .requestMatchers(HttpMethod.POST, "/api/distributori/*/cambio-stato")
                    .hasAnyRole("MANUTENTORE", "GESTORE")

                // Creazione/eliminazione distributori solo GESTORI
                .requestMatchers(HttpMethod.POST, "/api/distributori")
                    .hasRole("GESTORE")
                .requestMatchers(HttpMethod.DELETE, "/api/distributori/**")
                    .hasRole("GESTORE")

                // Pagine manutenzione (solo manutentori)
                .requestMatchers("/manutenzione/**")
                    .hasRole("MANUTENTORE")

                // API manutentori (accessibile a MANUTENTORI e GESTORI)
                .requestMatchers("/api/manutentori/**")
                    .hasAnyRole("MANUTENTORE", "GESTORE")

                // Endpoint riservati ai GESTORI
                .requestMatchers("/gestore/**", "/api/gestori/**")
                    .hasRole("GESTORE")

                // Tutti gli altri endpoint richiedono autenticazione
                .anyRequest().authenticated()
            )

            // Disabilita il form login di default
            .formLogin(form -> form.disable())

            // Configurazione logout eliminazione cookie
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }

    /*Configurazione CORS per permettere richieste dal frontend*/
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:8080"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /*RestTemplate: per chiamate HTTP al servizio di monitoraggio*/
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

