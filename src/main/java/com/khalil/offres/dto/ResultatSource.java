package com.khalil.offres.dto;

import java.time.LocalDateTime;

/**
 * Résultat de la lecture d'un site.
 *
 * @param source           nom du site
 * @param etat             LUE, ATTENTE ou ERREUR
 * @param ajoutees         nombre de nouvelles offres
 * @param prochaineLecture date à partir de laquelle le site peut être relu
 */
public record ResultatSource(String source, String etat, int ajoutees, LocalDateTime prochaineLecture) {
}
