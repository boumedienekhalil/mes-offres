package com.khalil.offres.dto;

/**
 * Offre pour laquelle une lettre est demandée.
 *
 * @param poste      intitulé du poste
 * @param entreprise nom de l'entreprise
 * @param lieu       ville ou pays
 * @param texte      texte de l'annonce
 * @param langue     fr, en, ou null pour la choisir selon l'annonce
 */
public record DemandeLettre(String poste, String entreprise, String lieu, String texte, String langue) {
}
