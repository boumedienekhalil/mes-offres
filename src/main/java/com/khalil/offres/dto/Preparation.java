package com.khalil.offres.dto;

/**
 * Candidature en cours, lue par l'extension Chrome.
 *
 * @param poste      intitulé du poste
 * @param entreprise nom de l'entreprise
 * @param url        lien de l'annonce
 * @param langue     fr ou en, pour choisir le CV
 * @param lettre     lettre relue
 * @param profil     coordonnées, ajoutées par le serveur
 * @param cv         vrai si un CV est disponible dans cette langue
 */
public record Preparation(String poste, String entreprise, String url, String langue, String lettre,
                          MonProfil profil, boolean cv) {
}
