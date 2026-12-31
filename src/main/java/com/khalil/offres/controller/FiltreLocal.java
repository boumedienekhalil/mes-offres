package com.khalil.offres.controller;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.util.Set;

/**
 * Empêche un site web ouvert dans le navigateur de lire ou de modifier les données du programme.
 */
@Component
public class FiltreLocal extends OncePerRequestFilter {

    private static final Set<String> MACHINES = Set.of("127.0.0.1", "localhost");

    /**
     * Refuse les demandes qui ne viennent pas de l'écran du programme ou de l'extension.
     *
     * @param requete demande reçue
     * @param reponse réponse
     * @param suite   suite du traitement
     * @throws ServletException en cas d'erreur du serveur
     * @throws IOException      en cas d'erreur de lecture
     */
    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain suite)
            throws ServletException, IOException {
        if (!MACHINES.contains(requete.getServerName()) || !origineAcceptee(requete.getHeader("Origin"))) {
            reponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        suite.doFilter(requete, reponse);
    }

    /**
     * Vérifie la page qui fait la demande.
     *
     * @param origine en-tête Origin, absent pour une lecture simple
     * @return vrai si elle est acceptée
     */
    private static boolean origineAcceptee(String origine) {
        if (origine == null || origine.startsWith("chrome-extension://")) {
            return true;
        }
        try {
            String machine = URI.create(origine).getHost();
            return machine != null && MACHINES.contains(machine);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
