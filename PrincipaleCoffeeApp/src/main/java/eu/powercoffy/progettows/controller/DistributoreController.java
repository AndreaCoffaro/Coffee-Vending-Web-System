package eu.powercoffy.progettows.controller;

import eu.powercoffy.progettows.domain.Distributore;
import eu.powercoffy.progettows.domain.Guasto;
import eu.powercoffy.progettows.service.DistributoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/distributori")
public class DistributoreController {

    @Autowired
    private DistributoreService distributoreService;

    @GetMapping
    public ResponseEntity<List<Distributore>> getAllDistributori() {
        try {
            List<Distributore> distributori = distributoreService.getAllDistributori();
            return ResponseEntity.ok(distributori);
        } catch (Exception e) {
            System.err.println("Errore caricamento distributori: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{codice}")
    public ResponseEntity<Distributore> getDistributore(@PathVariable String codice) {
        try {
            Distributore distributore = distributoreService.getDistributore(codice);
            if (distributore == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(distributore);
        } catch (Exception e) {
            System.err.println("Errore caricamento distributore: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{codice}/guasti")
    public ResponseEntity<List<Guasto>> getGuastiDistributore(@PathVariable String codice) {
        try {
            List<Guasto> guasti = distributoreService.getGuastiDistributore(codice);
            return ResponseEntity.ok(guasti);
        } catch (Exception e) {
            System.err.println("Errore caricamento guasti: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /* POST /api/distributori Crea un nuovo distributore*/
    @PostMapping
    public ResponseEntity<Map<String, Object>> createDistributore(@RequestBody Map<String, String> request) {
        try {
            String codiceDistributore = request.get("codiceDistributore");
            String modello = request.get("modello");
            String ubicazione = request.get("ubicazione");

            // Validazione
            if (codiceDistributore == null || codiceDistributore.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Codice distributore obbligatorio")
                );
            }

            if (modello == null || modello.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Modello obbligatorio")
                );
            }

            if (ubicazione == null || ubicazione.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Ubicazione obbligatoria")
                );
            }

            // Verifica se esiste già
            if (distributoreService.existsDistributore(codiceDistributore)) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Distributore già esistente")
                );
            }

            // Crea distributore nel database_principale
            Distributore distributore = distributoreService.createDistributore(
                    codiceDistributore, modello, ubicazione
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Distributore creato con successo");
            response.put("codiceDistributore", distributore.getCodiceDistributore());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            System.err.println(" Errore nella creazione distributore: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*DELETE /api/distributori/{codice} Elimina un distributore */
    @DeleteMapping("/{codice}")
    public ResponseEntity<Map<String, Object>> deleteDistributore(@PathVariable String codice) {
        try {
            if (!distributoreService.existsDistributore(codice)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Distributore non trovato")
                );
            }

            distributoreService.deleteDistributore(codice);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Distributore eliminato con successo"
            ));

        } catch (Exception e) {
            System.err.println(" Errore nell'eliminazione distributore " + codice + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }


    /*POST /api/distributori/{codice}/ripristina-forniture*/

    @PostMapping("/{codice}/ripristina-forniture")
    public ResponseEntity<Map<String, Object>> ripristinaForniture(@PathVariable String codice) {
        try {
            System.out.println("🔧 [RIPRISTINO] Ripristino forniture per distributore: " + codice);

            if (!distributoreService.existsDistributore(codice)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Distributore non trovato")
                );
            }

            // Ripristina le forniture al 100%
            distributoreService.ripristinaForniture(codice);

            System.out.println(" [RIPRISTINO] Forniture ripristinate per: " + codice);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Forniture ripristinate al 100%",
                    "codiceDistributore", codice
            ));

        } catch (Exception e) {
            System.err.println(" Errore nel ripristino forniture per " + codice + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/distributori/{codice}/risolvi-guasti*/
    @PostMapping("/{codice}/risolvi-guasti")
    public ResponseEntity<Map<String, Object>> risolviGuasti(@PathVariable String codice) {
        try {
            System.out.println("🔧 [RISOLUZIONE] Risoluzione guasti per distributore: " + codice);

            if (!distributoreService.existsDistributore(codice)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Distributore non trovato")
                );
            }

            // Risolvi tutti i guasti del distributore
            int guastiRisolti = distributoreService.risolviGuasti(codice);

            System.out.println(" [RISOLUZIONE] " + guastiRisolti + " guasti risolti per: " + codice);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", guastiRisolti + " guasti risolti con successo",
                    "codiceDistributore", codice,
                    "guastiRisolti", guastiRisolti
            ));

        } catch (Exception e) {
            System.err.println(" Errore nella risoluzione guasti per " + codice + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*POST /api/distributori/{codice}/cambio-stato */
    @PostMapping("/{codice}/cambio-stato")
    public ResponseEntity<Map<String, Object>> cambiaStatoDistributore(
            @PathVariable String codice,
            @RequestBody Map<String, String> request) {
        try {
            String nuovoStato = request.get("nuovoStato");

            System.out.println("🔄 [CAMBIO STATO] Richiesta cambio stato per " + codice + " → " + nuovoStato);

            if (nuovoStato == null || nuovoStato.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Nuovo stato obbligatorio")
                );
            }

            // Valida il nuovo stato
            if (!nuovoStato.equals("ATTIVO") && !nuovoStato.equals("IN_MANUTENZIONE")) {
                return ResponseEntity.badRequest().body(
                        Map.of("success", false, "message", "Stato non valido. Usare: ATTIVO o IN_MANUTENZIONE")
                );
            }

            if (!distributoreService.existsDistributore(codice)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("success", false, "message", "Distributore non trovato")
                );
            }

            // Cambia lo stato nel servizio di monitoraggio
            boolean success = distributoreService.cambiaStatoMonitoraggio(codice, nuovoStato);

            if (success) {
                System.out.println(" [CAMBIO STATO] Stato cambiato per " + codice + " → " + nuovoStato);
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Stato cambiato con successo",
                        "codiceDistributore", codice,
                        "nuovoStato", nuovoStato
                ));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                        Map.of("success", false, "message", "Errore nel cambio stato sul servizio di monitoraggio")
                );
            }

        } catch (Exception e) {
            System.err.println(" Errore nel cambio stato per " + codice + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "message", "Errore interno del server")
            );
        }
    }

    /*GET /api/distributori/xml*/
    @GetMapping(value = "/xml", produces = "application/xml")
    public ResponseEntity<String> getAllDistributoriXml() {
        try {
            System.out.println("📄 Richiesta stream XML distributori");

            List<Distributore> distributori = distributoreService.getAllDistributori();

            StringBuilder xml = new StringBuilder();
            xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            xml.append("<distributori>\n");

            for (Distributore dist : distributori) {
                xml.append("  <distributore>\n");
                xml.append("    <codice>").append(escapeXml(dist.getCodiceDistributore())).append("</codice>\n");
                xml.append("    <modello>").append(escapeXml(dist.getModello())).append("</modello>\n");
                xml.append("    <ubicazione>").append(escapeXml(dist.getUbicazione())).append("</ubicazione>\n");

                // Forniture
                xml.append("    <forniture>\n");
                xml.append("      <caffe>").append(dist.getLivelloCaffe()).append("</caffe>\n");
                xml.append("      <latte>").append(dist.getLivelloLatte()).append("</latte>\n");
                xml.append("      <cioccolato>").append(dist.getLivelloCioccolato()).append("</cioccolato>\n");
                xml.append("      <zucchero>").append(dist.getLivelloZucchero()).append("</zucchero>\n");
                xml.append("      <bicchieri>").append(dist.getLivelloBicchieri()).append("</bicchieri>\n");
                xml.append("      <acqua>").append(dist.getLivelloAcqua()).append("</acqua>\n");
                xml.append("    </forniture>\n");

                // Guasti (se presenti)
                List<Guasto> guasti = distributoreService.getGuastiDistributore(dist.getCodiceDistributore());
                if (guasti != null && !guasti.isEmpty()) {
                    xml.append("    <guasti>\n");
                    for (Guasto guasto : guasti) {
                        xml.append("      <guasto>\n");
                        xml.append("        <codice>").append(escapeXml(guasto.getFaultCode())).append("</codice>\n");
                        xml.append("        <descrizione>").append(escapeXml(guasto.getDescription())).append("</descrizione>\n");
                        xml.append("        <gravita>").append(escapeXml(guasto.getSeverity().toString())).append("</gravita>\n");
                        xml.append("        <risolto>").append(guasto.getRisolto()).append("</risolto>\n");
                        xml.append("      </guasto>\n");
                    }
                    xml.append("    </guasti>\n");
                }

                xml.append("  </distributore>\n");
            }

            xml.append("</distributori>");

            System.out.println("Stream XML distributori generato con successo (" + distributori.size() + " record)");

            return ResponseEntity.ok()
                    .header("Content-Type", "application/xml; charset=UTF-8")
                    .body(xml.toString());

        } catch (Exception e) {
            System.err.println("Errore nel recupero distributori XML: " + e.getMessage());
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






