package eu.powercoffy.progettows.controller;

import eu.powercoffy.progettows.domain.Cliente;
import eu.powercoffy.progettows.repository.ClienteRepository;
import eu.powercoffy.progettows.service.ClienteService;
import eu.powercoffy.progettows.service.DistributoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/*Controller per gestire le operazioni dei clienti*/
@RestController
@RequestMapping("/api/clienti")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private DistributoreService distributoreService;

    @Autowired
    private ClienteRepository clienteRepository;

    /*GET /api/clienti/{email} Ottieni dati di un cliente per email*/
    @GetMapping("/{email}")
    public ResponseEntity<Map<String, Object>> getCliente(@PathVariable String email) {
        try {
            Optional<Cliente> clienteOpt = clienteService.getClienteByEmail(email);

            if (clienteOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Cliente non trovato")
                );
            }

            Cliente cliente = clienteOpt.get();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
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

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/clienti/connetti*/
    @PostMapping("/connetti")
    public ResponseEntity<Map<String, Object>> connetti(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String codiceDistributore = request.get("codiceDistributore");

            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Email obbligatoria")
                );
            }

            if (codiceDistributore == null || codiceDistributore.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Codice distributore obbligatorio")
                );
            }

            if (!distributoreService.existsDistributore(codiceDistributore)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Distributore non trovato")
                );
            }

            if (!distributoreService.isDistributoreAttivo(codiceDistributore)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                        Map.of("success", false, "message", "Il distributore non è attivo. Impossibile connettersi.")
                );
            }

            Cliente cliente = clienteService.connetti(email, codiceDistributore);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Connesso al distributore " + codiceDistributore);
            response.put("cliente", Map.of(
                    "email", cliente.getEmail(),
                    "connesso", true,
                    "distributoreConnesso", cliente.getDistributoreConnesso()
            ));

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("success", false, "message", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/clienti/disconnetti*/
    @PostMapping("/disconnetti")
    public ResponseEntity<Map<String, Object>> disconnetti(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");

            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Email obbligatoria")
                );
            }

            Cliente cliente = clienteService.disconnetti(email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Disconnesso dal distributore");
            response.put("cliente", Map.of(
                    "email", cliente.getEmail(),
                    "connesso", false,
                    "distributoreConnesso", ""
            ));

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("success", false, "message", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/clienti/ricarica */
    @PostMapping("/ricarica")
    public ResponseEntity<Map<String, Object>> ricarica(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            Object importoObj = request.get("importo");

            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Email obbligatoria")
                );
            }

            if (importoObj == null) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Importo obbligatorio")
                );
            }

            // Converti importo in Double
            Double importo;
            if (importoObj instanceof Integer) {
                importo = ((Integer) importoObj).doubleValue();
            } else if (importoObj instanceof Double) {
                importo = (Double) importoObj;
            } else {
                importo = Double.parseDouble(importoObj.toString());
            }

            if (importo <= 0) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "L'importo deve essere maggiore di zero")
                );
            }

            System.out.println("Richiesta ricarica: " + email + " - EUR " + importo);

            Cliente cliente = clienteService.ricaricaCredito(email, importo);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Ricarica di €" + String.format("%.2f", importo) + " effettuata con successo");
            response.put("cliente", Map.of(
                    "email", cliente.getEmail(),
                    "credito", cliente.getCredito(),
                    "importoRicaricato", importo
            ));

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("success", false, "message", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*GET /api/clienti/distributore/{codiceDistributore}*/
    @GetMapping("/distributore/{codiceDistributore}")
    public ResponseEntity<Map<String, Object>> getClientePerDistributore(@PathVariable String codiceDistributore) {
        try {
            if (codiceDistributore == null || codiceDistributore.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Codice distributore obbligatorio")
                );
            }

            Optional<Cliente> clienteOpt = clienteRepository.findByDistributoreConnesso(codiceDistributore);

            if (clienteOpt.isEmpty()) {
                return ResponseEntity.ok(
                        Map.of("success", true, "cliente", null, "message", "Nessun cliente connesso")
                );
            }

            Cliente clienteConnesso = clienteOpt.get();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("cliente", Map.of(
                    "id", clienteConnesso.getId(),
                    "nome", clienteConnesso.getNome(),
                    "cognome", clienteConnesso.getCognome(),
                    "email", clienteConnesso.getEmail(),
                    "credito", clienteConnesso.getCredito(),
                    "connesso", true,
                    "distributoreConnesso", clienteConnesso.getDistributoreConnesso()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/clienti/acquista*/
    @PostMapping("/acquista")
    public ResponseEntity<Map<String, Object>> acquista(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            Object importoObj = request.get("importo");

            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Email obbligatoria")
                );
            }

            if (importoObj == null) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Importo obbligatorio")
                );
            }

            // Converti importo in Double
            Double importo;
            if (importoObj instanceof Integer) {
                importo = ((Integer) importoObj).doubleValue();
            } else if (importoObj instanceof Double) {
                importo = (Double) importoObj;
            } else {
                importo = Double.parseDouble(importoObj.toString());
            }

            if (importo <= 0) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "L'importo deve essere maggiore di zero")
                );
            }

            Cliente cliente = clienteService.scalaCredito(email, importo);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Acquisto effettuato con successo");
            response.put("cliente", Map.of(
                    "email", cliente.getEmail(),
                    "credito", cliente.getCredito(),
                    "importoScalato", importo
            ));

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("success", false, "message", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

}