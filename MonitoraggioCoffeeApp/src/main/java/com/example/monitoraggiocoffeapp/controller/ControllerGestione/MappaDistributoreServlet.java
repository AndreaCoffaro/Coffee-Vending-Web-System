package com.example.monitoraggiocoffeapp.controller.ControllerGestione;

import com.example.monitoraggiocoffeapp.entity.Distributore;
import com.example.monitoraggiocoffeapp.service.DistributoreService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.List;

@WebServlet("/api/mappa-distributori")
public class MappaDistributoreServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private DistributoreService distributoreService;

    @Override
    public void init() {
        distributoreService = new DistributoreService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        addCorsHeaders(response);

        System.out.println("[" + new java.util.Date() + "] Mappa distributori richiesta");

        // Prima verifica e marca i distributori guasti
        distributoreService.verificaEMarcaGuasti();

        // Recupera tutti i distributori dal database
        List<Distributore> distributori = distributoreService.getTuttiIDistributori();

        System.out.println("   Totale distributori trovati: " + distributori.size());

        generaRispostaJSON(response, distributori);
    }

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) {
        addCorsHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    private void addCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:8080");
        response.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept");
        response.setHeader("Access-Control-Max-Age", "3600");
    }


    private void generaRispostaJSON(HttpServletResponse response, List<Distributore> distributori)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);

        PrintWriter out = response.getWriter();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

        out.println("[");

        for (int i = 0; i < distributori.size(); i++) {
            Distributore d = distributori.get(i);
            out.println("  {");
            out.println("    \"codiceDistributore\": \"" + escapeJson(d.getCodiceDistributore()) + "\",");
            out.println("    \"stato\": \"" + d.getStato().toString() + "\",");
            out.println("    \"latitudine\": " + d.getLatitudine() + ",");
            out.println("    \"longitudine\": " + d.getLongitudine() + ",");

            if (d.getUltimoHeartbeat() != null) {
                out.println("    \"ultimoHeartbeat\": \"" + dateFormat.format(d.getUltimoHeartbeat()) + "\"");
            } else {
                out.println("    \"ultimoHeartbeat\": null");
            }

            out.print("  }");
            if (i < distributori.size() - 1) {
                out.println(",");
            } else {
                out.println();
            }
        }

        out.println("]");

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

