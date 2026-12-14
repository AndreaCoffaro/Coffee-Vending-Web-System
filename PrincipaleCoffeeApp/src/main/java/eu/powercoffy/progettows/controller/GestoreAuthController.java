package eu.powercoffy.progettows.controller;

import eu.powercoffy.progettows.domain.Gestore;
import eu.powercoffy.progettows.service.GestoreService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/*
 * Controller per autenticazione dei GESTORI
 */
@RestController
@RequestMapping("/api/auth/gestore")
public class GestoreAuthController {

    @Autowired
    private GestoreService gestoreService;

    @Autowired
    private AuthenticationManager authenticationManager;

    /*POST /api/auth/gestore/login */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        try {
            String username = request.get("username");
            String password = request.get("password");

            if (username == null || username.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Username obbligatorio")
                );
            }

            if (password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Password obbligatoria")
                );
            }

            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );

            // Salva l'autenticazione nel SecurityContext
            SecurityContext securityContext = SecurityContextHolder.getContext();
            securityContext.setAuthentication(authentication);


            HttpSession session = httpRequest.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext);

            Optional<Gestore> gestoreOpt = gestoreService.getGestoreByUsername(username);

            if (gestoreOpt.isPresent()) {
                Gestore gestore = gestoreOpt.get();

                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login effettuato con successo");
                response.put("gestore", Map.of(
                        "id", gestore.getId(),
                        "username", gestore.getUsername(),
                        "nome", gestore.getNome(),
                        "cognome", gestore.getCognome(),
                        "email", gestore.getEmail()
                ));

                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        Map.of("success", false, "message", "Credenziali non valide")
                );
            }

        } catch (org.springframework.security.core.AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("success", false, "message", "Username o password non corretti")
            );
        } catch (Exception e) {
            System.err.println("Errore durante il login gestore: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/auth/gestore/logout*/
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request) {
        try {

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            if (auth != null) {
                SecurityContextHolder.clearContext();

                var session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }

             }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Logout effettuato con successo"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*GET /api/auth/gestore/session Verifica sessione*/
    @GetMapping("/session")
    public ResponseEntity<Map<String, Object>> getSession() {
        try {

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

                String username = authentication.getName();
                Optional<Gestore> gestoreOpt = gestoreService.getGestoreByUsername(username);

                if (gestoreOpt.isPresent()) {
                    Gestore gestore = gestoreOpt.get();

                    Map<String, Object> response = new HashMap<>();
                    response.put("isLoggedIn", true);
                    response.put("gestore", Map.of(
                            "id", gestore.getId(),
                            "username", gestore.getUsername(),
                            "nome", gestore.getNome(),
                            "cognome", gestore.getCognome()
                    ));
                    return ResponseEntity.ok(response);
                }
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("isLoggedIn", false, "message", "Sessione non valida")
            );

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*GET /api/auth/gestore/{username} Ottieni dati di un gestore per username*/
    @GetMapping("/{username}")
    public ResponseEntity<Map<String, Object>> getGestore(@PathVariable String username) {
        try {
            Optional<Gestore> gestoreOpt = gestoreService.getGestoreByUsername(username);

            if (gestoreOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Gestore non trovato")
                );
            }

            Gestore gestore = gestoreOpt.get();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("gestore", Map.of(
                    "id", gestore.getId(),
                    "username", gestore.getUsername(),
                    "nome", gestore.getNome(),
                    "cognome", gestore.getCognome(),
                    "email", gestore.getEmail(),
                    "dataRegistrazione", gestore.getDataRegistrazione(),
                    "ultimoAccesso", gestore.getUltimoAccesso()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("Errore nel recupero gestore: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }
}

