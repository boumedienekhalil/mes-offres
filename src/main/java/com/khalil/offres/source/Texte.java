package com.khalil.offres.source;

import org.springframework.web.util.HtmlUtils;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Petits traitements de texte communs aux sites.
 */
public final class Texte {

    /**
     * Classe utilitaire : pas d'instance.
     */
    private Texte() {
    }

    /**
     * Transforme du HTML en texte simple.
     *
     * @param html contenu reçu, parfois encodé deux fois
     * @return texte lisible sans balises
     */
    public static String sansHtml(String html) {
        if (html == null) {
            return "";
        }
        String t = html;
        if (!t.contains("<") && t.contains("&lt;")) {
            t = HtmlUtils.htmlUnescape(t);
        }
        t = t.replaceAll("(?is)<(script|style)[^>]*>.*?</\\1>", " ")
                .replaceAll("\\s+", " ")
                .replaceAll("(?i)<li(\\s[^>]*)?>", "\n- ")
                .replaceAll("(?i)<br\\s*/?>|</(p|div|h[1-6]|ul|ol|tr)>", "\n")
                .replaceAll("<[^>]+>", "");
        t = HtmlUtils.htmlUnescape(t).replace('\u00a0', ' ');
        return t.replaceAll("[ \\t]+", " ").replaceAll(" ?\\n ?", "\n")
                .replaceAll("-\\n+", "- ").replaceAll("\\n+- ", "\n- ").replaceAll("\\n{3,}", "\n\n").strip();
    }

    /**
     * Coupe un texte trop long pour la base.
     *
     * @param texte texte d'origine
     * @param max   longueur maximale
     * @return texte coupé si besoin
     */
    public static String couper(String texte, int max) {
        if (texte == null || texte.length() <= max) {
            return texte;
        }
        return texte.substring(0, max - 1) + "…";
    }

    /**
     * Prépare un texte pour comparer deux annonces.
     *
     * @param texte texte d'origine
     * @return texte en minuscules, sans accents ni ponctuation
     */
    public static String cle(String texte) {
        if (texte == null) {
            return "";
        }
        return Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").strip();
    }

    /**
     * Vérifie qu'un lien est une adresse web normale.
     *
     * @param url lien à vérifier
     * @return vrai pour http et https
     */
    public static boolean lienValide(String url) {
        return url != null && url.matches("(?i)https?://[^\\s\"'<>]+");
    }
}
