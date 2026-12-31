package com.khalil.offres.dto;

import java.util.List;

/**
 * Lettre proposée, à relire avant l'envoi.
 *
 * @param langue      fr ou en
 * @param texte       contenu
 * @param competences compétences du profil citées dans l'annonce
 */
public record Lettre(String langue, String texte, List<String> competences) {
}
