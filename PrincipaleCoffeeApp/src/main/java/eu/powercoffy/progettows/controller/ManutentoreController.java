package eu.powercoffy.progettows.controller;

import eu.powercoffy.progettows.domain.Manutentore;
import eu.powercoffy.progettows.service.ManutentoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * Controller per gestire i manutentori
 * Le password vengono codificate con BCrypt tramite Spring Security
 */
@RestController
@RequestMapping("/api/manutentori")
public class ManutentoreController {

    @Autowired
    private ManutentoreService manutentoreService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /*GET /api/manutentori Ottinei tutti i manutentori*/
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllManutentori() {
        try {
            List<Manutentore> manutentori = (List<Manutentore>) manutentoreService.getAllManutentori();

            // Crea una lista di mappe con tutti i campi
            List<Map<String, Object>> manutentoriList = new java.util.ArrayList<>();
            for (Manutentore man : manutentori) {
                Map<String, Object> manMap = new HashMap<>();
                manMap.put("id", man.getId());
                manMap.put("username", man.getUsername());
                manMap.put("nome", man.getNome());
                manMap.put("cognome", man.getCognome());
                manMap.put("email", man.getEmail());
                manMap.put("telefono", man.getTelefono());
                manMap.put("zona", man.getZona());
                manutentoriList.add(manMap);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("manutentori", manutentoriList);
            response.put("count", manutentori.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("Errore nel recupero manutentori: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }


    /*GET /api/manutentori/{id}*/
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getManutentore(@PathVariable Long id) {
        try {
            Optional<Manutentore> manutentoreOpt = manutentoreService.getManutentoreById(id);

            if (manutentoreOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Manutentore non trovato")
                );
            }

            Manutentore manutentore = manutentoreOpt.get();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("manutentore", Map.of(
                    "id", manutentore.getId(),
                    "username", manutentore.getUsername(),
                    "nome", manutentore.getNome(),
                    "cognome", manutentore.getCognome(),
                    "email", manutentore.getEmail()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println(" Errore nel recupero manutentore: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/manutentori */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createManutentore(@RequestBody Map<String, String> request) {
        try {
            String nome = request.get("nome");
            String cognome = request.get("cognome");
            String email = request.get("email");
            String password = request.get("password");
            String phone = request.get("phone");
            String zone = request.get("zone");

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

            // Genera username da nome e cognome
            String username = nome.charAt(0) + "." + cognome;
            username = username.toLowerCase().replaceAll("\\s+", "");

            if (manutentoreService.esisteManutentore(username)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        Map.of("success", false, "message", "Username già registrato")
                );
            }

            // Codifica la password con BCrypt
            String encodedPassword = passwordEncoder.encode(password);

            Manutentore manutentore = manutentoreService.registraManutentore(
                    username, nome, cognome, email, encodedPassword, phone, zone
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Manutentore creato con successo");
            response.put("manutentore", Map.of(
                    "id", manutentore.getId(),
                    "username", manutentore.getUsername(),
                    "nome", manutentore.getNome(),
                    "cognome", manutentore.getCognome(),
                    "email", manutentore.getEmail(),
                    "telefono", manutentore.getTelefono() != null ? manutentore.getTelefono() : "",
                    "zona", manutentore.getZona() != null ? manutentore.getZona() : ""
            ));

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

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

    /*Elimina un manutentore*/
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteManutentore(@PathVariable Long id) {
        try {
            Optional<Manutentore> manutentoreOpt = manutentoreService.getManutentoreById(id);

            if (manutentoreOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Manutentore non trovato")
                );
            }

            Manutentore manutentore = manutentoreOpt.get();
            String nomeCompleto = manutentore.getNomeCompleto();

            System.out.println("Tentativo eliminazione manutentore: " + nomeCompleto);

            // Elimina il manutentore
            manutentoreService.deleteManutentore(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Manutentore eliminato con successo");
            response.put("manutentore", Map.of(
                    "id", id,
                    "nome", manutentore.getNome(),
                    "cognome", manutentore.getCognome()
            ));

            System.out.println(" Manutentore eliminato: " + nomeCompleto);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println(" Errore durante l'eliminazione: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*PUT /api/manutentori/{id}/update - Aggiorna zona o password manutentore*/
    @PutMapping("/{id}/update")
    public ResponseEntity<Map<String, Object>> updateManutentore(
            @PathVariable Long id,
            @RequestBody Map<String, String> updates) {
        try {
            Optional<Manutentore> manutentoreOpt = manutentoreService.getManutentoreById(id);

            if (manutentoreOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Manutentore non trovato")
                );
            }

            Manutentore manutentore = manutentoreOpt.get();
            boolean modificato = false;


            // Aggiorna zona se presente
            if (updates.containsKey("zona") && updates.get("zona") != null) {
                String nuovaZona = updates.get("zona").trim();
                manutentore.setZona(nuovaZona.isEmpty() ? null : nuovaZona);
                modificato = true;
            }

            if (!modificato) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Nessun campo da aggiornare")
                );
            }

            // Salva le modifiche
            Manutentore saved = manutentoreService.getManutentoreRepository().save(manutentore);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Manutentore aggiornato con successo");
            response.put("manutentore", Map.of(
                    "id", saved.getId(),
                    "username", saved.getUsername(),
                    "nome", saved.getNome(),
                    "cognome", saved.getCognome(),
                    "email", saved.getEmail(),
                    "zona", saved.getZona() != null ? saved.getZona() : ""
            ));

            System.out.println(" Manutentore aggiornato: " + saved.getNomeCompleto());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println(" Errore durante l'aggiornamento: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*GET /api/manutentori/xml*/
    @GetMapping(value = "/xml", produces = "application/xml")
    public ResponseEntity<String> getAllManutentoriXml() {
        try {
            System.out.println("📄 Richiesta stream XML manutentori");

            List<Manutentore> manutentori = (List<Manutentore>) manutentoreService.getAllManutentori();

            StringBuilder xml = new StringBuilder();
            xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            xml.append("<manutentori>\n");

            for (Manutentore man : manutentori) {
                xml.append("  <manutentore>\n");
                xml.append("    <id>").append(man.getId()).append("</id>\n");
                xml.append("    <username>").append(escapeXml(man.getUsername())).append("</username>\n");
                xml.append("    <nome>").append(escapeXml(man.getNome())).append("</nome>\n");
                xml.append("    <cognome>").append(escapeXml(man.getCognome())).append("</cognome>\n");
                xml.append("    <nomeCompleto>").append(escapeXml(man.getNomeCompleto())).append("</nomeCompleto>\n");
                xml.append("    <email>").append(escapeXml(man.getEmail())).append("</email>\n");

                if (man.getTelefono() != null && !man.getTelefono().isEmpty()) {
                    xml.append("    <telefono>").append(escapeXml(man.getTelefono())).append("</telefono>\n");
                }

                if (man.getZona() != null && !man.getZona().isEmpty()) {
                    xml.append("    <zona>").append(escapeXml(man.getZona())).append("</zona>\n");
                }

                xml.append("  </manutentore>\n");
            }

            xml.append("</manutentori>");

            System.out.println("Stream XML manutentori generato con successo (" + manutentori.size() + " record)");

            return ResponseEntity.ok()
                    .header("Content-Type", "application/xml; charset=UTF-8")
                    .body(xml.toString());

        } catch (Exception e) {
            System.err.println("Errore nel recupero manutentori XML: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<error>Errore interno del server</error>");
        }
    }

    private String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
