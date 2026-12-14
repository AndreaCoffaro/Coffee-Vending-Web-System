package eu.powercoffy.progettows.controller;

import eu.powercoffy.progettows.domain.Cliente;
import eu.powercoffy.progettows.service.ClienteService;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/*
 * Controller per gestire autenticazione (login e registrazione) dei CLIENTI
 * OTTIMIZZATO: Usa SOLO Spring Security (no gestione manuale sessione HTTP)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /*POST /api/auth/login */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        try {
            String email = request.get("email");
            String password = request.get("password");

            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Email obbligatoria")
                );
            }

            if (password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Password obbligatoria")
                );
            }

            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
            );

            // Salva l'autenticazione nel SecurityContext
            SecurityContext securityContext = SecurityContextHolder.getContext();
            securityContext.setAuthentication(authentication);

            //Creaiamo e recuperiamo la sessione HTTP e Inseriamo il SecurityContext nella sessione http
            HttpSession session = httpRequest.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext);

            // Carica i dati completi del cliente per la risposta
            Optional<Cliente> clienteOpt = clienteService.getClienteByEmail(email);

            if (clienteOpt.isPresent()) {
                Cliente cliente = clienteOpt.get();

                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login effettuato con successo");
                response.put("cliente", Map.of(
                        "id", cliente.getId(),
                        "nome", cliente.getNome(),
                        "cognome", cliente.getCognome(),
                        "email", cliente.getEmail(),
                        "credito", cliente.getCredito(),
                        "connesso", cliente.isConnesso(),
                        "distributoreConnesso", cliente.getDistributoreConnesso() != null ? cliente.getDistributoreConnesso() : ""
                ));

                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        Map.of("success", false, "message", "Credenziali non valide")
                );
            }

        } catch (org.springframework.security.core.AuthenticationException e) {
            // Spring Security ha rifiutato le credenziali
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("success", false, "message", "Email o password non corretti")
            );
        } catch (Exception e) {
            System.err.println("Errore durante il login: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/auth/logout*/
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request) {
        try {
            // Logout gestito completamente da Spring Security
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            if (auth != null) {
                // Pulisce il SecurityContext
                SecurityContextHolder.clearContext();

                // Invalida la sessione HTTP (se esiste)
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
            System.err.println("Errore durante il logout: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*GET /api/auth/sessione Verifica lo stato della sessione*/
    @GetMapping("/sessione")
    public ResponseEntity<Map<String, Object>> verificaSessione() {
        try {

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

                // Utente autenticato - Estrai email dal Principale
                String email = authentication.getName();

                // Carica dati dal database
                Optional<Cliente> clienteOpt = clienteService.getClienteByEmail(email);

                if (clienteOpt.isPresent()) {
                    Cliente cliente = clienteOpt.get();

                    Map<String, Object> response = new HashMap<>();
                    response.put("isLoggedIn", true);
                    response.put("cliente", Map.of(
                            "id", cliente.getId(),
                            "email", cliente.getEmail(),
                            "nome", cliente.getNome(),
                            "cognome", cliente.getCognome()
                    ));
                    return ResponseEntity.ok(response);
                }
            }

            // Nessuna autenticazione valida
            return ResponseEntity.ok(Map.of(
                    "isLoggedIn", false,
                    "message", "Nessuna sessione attiva"
            ));

        } catch (Exception e) {
            System.err.println("Errore verifica sessione: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/auth/registrazione*/
    @PostMapping("/registrazione")
    public ResponseEntity<Map<String, Object>> registrazione(@RequestBody Map<String, String> request) {
        try {
            String nome = request.get("nome");
            String cognome = request.get("cognome");
            String email = request.get("email");
            String password = request.get("password");

            // Validazione
            if (nome == null || nome.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Nome obbligatorio")
                );
            }
            if (cognome == null || cognome.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Cognome obbligatorio")
                );
            }
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Email obbligatoria")
                );
            }
            if (password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Password obbligatoria")
                );
            }

            if (clienteService.esisteCliente(email)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        Map.of("success", false, "message", "Email già registrata")
                );
            }

            // Codifica la password con BCrypt prima di salvare
            String encodedPassword = passwordEncoder.encode(password);

            Cliente cliente = clienteService.registra(nome, cognome, email, encodedPassword);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Registrazione completata con successo");
            response.put("cliente", Map.of(
                    "id", cliente.getId(),
                    "nome", cliente.getNome(),
                    "cognome", cliente.getCognome(),
                    "email", cliente.getEmail(),
                    "credito", cliente.getCredito()
            ));

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (RuntimeException e) {
            System.err.println("Errore durante la registrazione: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("success", false, "message", e.getMessage())
            );
        } catch (Exception e) {
            System.err.println("Errore interno: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*GET /api/auth/verifica-email?email=...*/
    @GetMapping("/verifica-email")
    public ResponseEntity<Map<String, Object>> verificaEmail(@RequestParam String email) {
        boolean esiste = clienteService.esisteCliente(email);
        return ResponseEntity.ok(Map.of(
                "esiste", esiste,
                "message", esiste ? "Email già registrata" : "Email disponibile"
        ));
    }
}

