package com.khalil.offres.dto;

/**
 * Coordonnées utilisées pour préparer une candidature. Enregistrées seulement sur l'ordinateur.
 *
 * @param prenom           prénom
 * @param nom              nom de famille
 * @param email            adresse email
 * @param telephone        téléphone avec l'indicatif du pays
 * @param ville            ville de résidence
 * @param pays             pays de résidence
 * @param nationalite      pays de nationalité
 * @param posteActuel      poste occupé
 * @param entreprise       employeur actuel
 * @param linkedin         lien LinkedIn
 * @param github           lien GitHub
 * @param portfolio        lien du portfolio
 * @param preavis          préavis, texte libre
 * @param salaireAlgerie   salaire souhaité en Algérie, texte libre
 * @param salaireEtranger  salaire souhaité à l'étranger, texte libre
 */
public record MonProfil(String prenom, String nom, String email, String telephone, String ville, String pays,
                        String nationalite, String posteActuel, String entreprise, String linkedin, String github,
                        String portfolio, String preavis, String salaireAlgerie, String salaireEtranger) {

    /**
     * Crée un profil vide.
     *
     * @return profil sans aucune information
     */
    public static MonProfil vide() {
        return new MonProfil("", "", "", "", "", "", "", "", "", "", "", "", "", "", "");
    }
}
