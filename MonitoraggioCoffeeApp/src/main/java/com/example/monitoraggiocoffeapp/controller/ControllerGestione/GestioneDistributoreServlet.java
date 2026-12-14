package com.example.monitoraggiocoffeapp.controller.ControllerGestione;

import com.example.monitoraggiocoffeapp.entity.Distributore;
import com.example.monitoraggiocoffeapp.service.DistributoreService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/gestione-distributore")
public class GestioneDistributoreServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private DistributoreService distributoreService;

    @Override
    public void init() {
        distributoreService = new DistributoreService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String azione = request.getParameter("azione");

        if (azione == null || azione.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJsonResponse(response.getWriter(), false, "Parametro 'azione' mancante", null);
            return;
        }

        System.out.println("[" + new java.util.Date() + "] Gestione distributore - Azione: " + azione);

        switch (azione.toLowerCase()) {
            case "aggiungi":
                aggiungiDistributore(request, response);
                break;
            case "elimina":
                eliminaDistributore(request, response);
                break;
            case "cambiastato":
                cambiaStatoDistributore(request, response);
                break;
            default:
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                writeJsonResponse(response.getWriter(), false,
                        "Azione non valida: " + azione, null);
        }
    }

    private void aggiungiDistributore(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        // Parametri obbligatori per il DB di monitoraggio
        String codice = request.getParameter("codiceDistributore");
        String latStr = request.getParameter("latitudine");
        String lonStr = request.getParameter("longitudine");
        String statoStr = request.getParameter("stato");

        System.out.println("  → Codice: " + codice);
        System.out.println("  → Lat: " + latStr + ", Lon: " + lonStr);
        System.out.println("  → Stato: " + statoStr);

        if (codice == null || latStr == null || lonStr == null || statoStr == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJsonResponse(response.getWriter(), false,
                    "Parametri mancanti (codiceDistributore, latitudine, longitudine, stato)", null);
            return;
        }

        try {
            double latitudine = Double.parseDouble(latStr);
            double longitudine = Double.parseDouble(lonStr);


            boolean successo = distributoreService.aggiungiDistributore(
                    codice, latitudine, longitudine, statoStr
            );

            if (successo) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                writeJsonResponse(response.getWriter(), true,
                        "Distributore aggiunto con successo", codice);
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                writeJsonResponse(response.getWriter(), false,
                        "Errore durante l'aggiunta del distributore (forse esiste già)", null);
            }

        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJsonResponse(response.getWriter(), false,
                    "Formato numerico non valido (latitudine, longitudine)", null);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJsonResponse(response.getWriter(), false,
                    "Stato non valido. Usare: ATTIVO, INATTIVO, IN_MANUTENZIONE", null);
        }
    }

    private void eliminaDistributore(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String codice = request.getParameter("codiceDistributore");

        System.out.println("  → Codice da eliminare: " + codice);

        if (codice == null || codice.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJsonResponse(response.getWriter(), false,
                    "Parametro 'codiceDistributore' mancante", null);
            return;
        }

        boolean successo = distributoreService.rimuoviDistributore(codice);

        if (successo) {
            response.setStatus(HttpServletResponse.SC_OK);
            writeJsonResponse(response.getWriter(), true,
                    "Distributore eliminato con successo", codice);
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            writeJsonResponse(response.getWriter(), false,
                    "Distributore non trovato", null);
        }
    }

    private void cambiaStatoDistributore(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String codice = request.getParameter("codiceDistributore");
        String nuovoStatoStr = request.getParameter("nuovoStato");


        if (codice == null || nuovoStatoStr == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJsonResponse(response.getWriter(), false,
                    "Parametri mancanti (codiceDistributore, nuovoStato)", null);
            return;
        }

        try {
            Distributore.StatoDistributore nuovoStato =
                    Distributore.StatoDistributore.valueOf(nuovoStatoStr.toUpperCase());

            boolean successo = distributoreService.cambiaStato(codice, nuovoStato);

            if (successo) {
                response.setStatus(HttpServletResponse.SC_OK);
                writeJsonResponse(response.getWriter(), true,
                        "Stato cambiato con successo", codice + " → " + nuovoStato);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                writeJsonResponse(response.getWriter(), false,
                        "Distributore non trovato", null);
            }

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJsonResponse(response.getWriter(), false,
                    "Stato non valido. Usare: ATTIVO, INATTIVO, IN_MANUTENZIONE", null);
        }
    }

    private void writeJsonResponse(PrintWriter out, boolean success, String message, String dettagli) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"success\":").append(success).append(",");
        json.append("\"message\":\"").append(escapeJson(message)).append("\"");
        if (dettagli != null) {
            json.append(",\"dettagli\":\"").append(escapeJson(dettagli)).append("\"");
        }
        json.append("}");
        out.print(json.toString());
        out.flush();
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}

