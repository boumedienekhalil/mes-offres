package com.khalil.offres.entity;

/**
 * Avancement d'une candidature.
 */
public enum EtatCandidature {
    /** Envoyée, sans nouvelle. */
    ENVOYEE,
    /** Consultée par le recruteur. */
    VUE,
    /** Entretien prévu ou passé. */
    ENTRETIEN,
    /** Proposition reçue. */
    ACCEPTEE,
    /** Réponse négative ou offre fermée. */
    REFUSEE
}
