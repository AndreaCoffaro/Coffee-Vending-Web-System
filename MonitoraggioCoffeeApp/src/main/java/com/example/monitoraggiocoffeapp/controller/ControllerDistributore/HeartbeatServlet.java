package com.example.monitoraggiocoffeapp.controller.ControllerDistributore;

import com.example.monitoraggiocoffeapp.service.DistributoreService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/heartbeat")
public class HeartbeatServlet extends HttpServlet {

    private DistributoreService distributoreService;

    @Override
    public void init() {
        distributoreService = new DistributoreService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        addCorsHeaders(response);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String codiceDistributore = request.getParameter("codiceDistributore");

        if (codiceDistributore == null || codiceDistributore.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJsonResponse(response.getWriter(), false,
                    "Codice distributore mancante", null);
            return;
        }

        boolean successo = distributoreService.registraHeartbeat(codiceDistributore);

        if (successo) {
            response.setStatus(HttpServletResponse.SC_OK);
            writeJsonResponse(response.getWriter(), true,
                    "Heartbeat ricevuto", codiceDistributore);
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            writeJsonResponse(response.getWriter(), false,
                    "Distributore non trovato", null);
        }

    }

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) {
        addCorsHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    private void addCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:8080");
        response.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    private void writeJsonResponse(PrintWriter out, boolean success, String message, String distributore) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"success\":").append(success).append(",");
        json.append("\"message\":\"").append(escapeJson(message)).append("\"");
        if (distributore != null) {
            json.append(",\"distributore\":\"").append(escapeJson(distributore)).append("\"");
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
