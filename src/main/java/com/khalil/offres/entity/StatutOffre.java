package com.khalil.offres.entity;

/**
 * Situation d'une offre dans la liste.
 */
public enum StatutOffre {
    /** Jamais ouverte. */
    NOUVELLE,
    /** Déjà ouverte. */
    VUE,
    /** Écartée : elle ne réapparaît plus. */
    REFUSEE,
    /** Candidature envoyée. */
    POSTULEE
}
