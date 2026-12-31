package com.khalil.offres.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khalil.offres.entity.Offre;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;

/**
 * Base commune des sites qui répondent en JSON.
 */
public abstract class SourceJson implements SourceOffres {

    private final ClientHttp http;
    private final ObjectMapper mapper;

    /**
     * Prépare la lecture.
     *
     * @param http   client web
     * @param mapper lecteur JSON
     */
    protected SourceJson(ClientHttp http, ObjectMapper mapper) {
        this.http = http;
        this.mapper = mapper;
    }

    /**
     * Lit une adresse et retourne la liste d'annonces qu'elle contient.
     *
     * @param url   adresse à lire
     * @param champ nom du champ contenant la liste
     * @return liste JSON
     * @throws IOException si la réponse n'a pas la forme attendue
     */
    protected JsonNode liste(String url, String champ) throws IOException {
        JsonNode liste = mapper.readTree(http.lire(url)).path(champ);
        if (!liste.isArray()) {
            throw new IOException("Réponse inattendue de " + nom());
        }
        return liste;
    }

    /**
     * Crée une offre avec les champs communs.
     *
     * @param reference   référence chez le site
     * @param titre       intitulé
     * @param entreprise  entreprise
     * @param url         lien
     * @param description description HTML
     * @return offre préparée
     */
    protected Offre offre(String reference, String titre, String entreprise, String url, String description) {
        Offre o = new Offre();
        o.setSource(nom());
        o.setReference(Texte.couper(reference, 500));
        o.setTitre(Texte.couper(Texte.sansHtml(titre), 300));
        o.setEntreprise(Texte.couper(Texte.sansHtml(entreprise), 200));
        o.setUrl(url);
        o.setDescription(Texte.couper(Texte.sansHtml(description), 20000));
        return o;
    }

    /**
     * Lit un texte, ou null s'il est absent.
     *
     * @param n     annonce
     * @param champ nom du champ
     * @return valeur ou null
     */
    protected static String texte(JsonNode n, String champ) {
        JsonNode v = n.path(champ);
        return v.isMissingNode() || v.isNull() || v.asText().isBlank() ? null : v.asText().strip();
    }

    /**
     * Convertit une date en secondes.
     *
     * @param n     annonce
     * @param champ nom du champ
     * @return date locale ou null
     */
    protected static LocalDate dateSecondes(JsonNode n, String champ) {
        long s = n.path(champ).asLong(0);
        return s <= 0 ? null : Instant.ofEpochSecond(s).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * Convertit une date écrite au format 2026-12-30T...
     *
     * @param n     annonce
     * @param champ nom du champ
     * @return date ou null
     */
    protected static LocalDate dateTexte(JsonNode n, String champ) {
        String t = texte(n, champ);
        return t == null || !t.matches("\\d{4}-\\d{2}-\\d{2}.*") ? null : LocalDate.parse(t.substring(0, 10));
    }

    /**
     * Met en forme une fourchette de salaire.
     *
     * @param min     minimum
     * @param max     maximum
     * @param devise  devise
     * @param periode période (année, mois...)
     * @return texte affichable ou null
     */
    protected static String salaire(JsonNode min, JsonNode max, String devise, String periode) {
        if (!min.isNumber() && !max.isNumber()) {
            return null;
        }
        StringBuilder s = new StringBuilder();
        if (min.isNumber()) {
            s.append(montant(min));
        }
        if (max.isNumber() && max.asLong() != min.asLong()) {
            s.append(s.isEmpty() ? "jusqu'à " : " à ").append(montant(max));
        }
        if (devise != null) {
            s.append(' ').append(devise);
        }
        if (periode != null) {
            s.append(switch (periode.toLowerCase()) {
                case "annual", "yearly" -> " par an";
                case "monthly" -> " par mois";
                case "weekly" -> " par semaine";
                case "daily" -> " par jour";
                case "hourly" -> " par heure";
                default -> " (" + periode + ")";
            });
        }
        return s.toString();
    }

    /**
     * Écrit un montant avec des espaces entre les milliers.
     *
     * @param n montant
     * @return montant lisible
     */
    private static String montant(JsonNode n) {
        return String.format(Locale.US, "%,d", n.asLong()).replace(',', ' ');
    }
}
