package com.khalil.offres.dto;

import java.util.List;

/**
 * Profil utilisé pour noter les offres (fichier profil.json).
 *
 * @param anneesExperience      années d'expérience
 * @param paysAcceptes          noms du pays ou des villes de résidence
 * @param motsAllemandInterdits vrai pour baisser la note des annonces en allemand
 * @param competences           compétences du CV
 * @param technosAbsentes       technologies absentes du CV, à signaler
 */
public record Profil(int anneesExperience, List<String> paysAcceptes, boolean motsAllemandInterdits,
                     List<Techno> competences, List<Techno> technosAbsentes) {

    /**
     * Technologie recherchée dans une annonce.
     *
     * @param nom    nom affiché
     * @param motif  expression recherchée
     * @param points points gagnés si elle est présente
     */
    public record Techno(String nom, String motif, int points) {
    }
}
