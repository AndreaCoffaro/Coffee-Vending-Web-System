package com.example.monitoraggiocoffeapp.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filtro CORS centralizzato per gestire le richieste cross-origin
 * Applicato a tutti gli endpoint /api/*
 */
@WebFilter("/api/*")
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // Ottiene l'origin della richiesta
        String origin = request.getHeader("Origin");

        // Permette richieste da localhost su qualsiasi porta (per sviluppo)
        if (origin != null && origin.contains("localhost")) {
            response.setHeader("Access-Control-Allow-Origin", origin);
        } else {
            // Fallback per richieste senza origin
            response.setHeader("Access-Control-Allow-Origin", "*");
        }

        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept, Authorization, X-Requested-With");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Max-Age", "3600");

        // Se è una richiesta OPTIONS (preflight), risponde subito con 200
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        // Altrimenti procede con la richiesta normale
        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("✅ CORS Filter inizializzato - Endpoint: /api/*");
    }

    @Override
    public void destroy() {
        // Cleanup se necessario
    }
}

