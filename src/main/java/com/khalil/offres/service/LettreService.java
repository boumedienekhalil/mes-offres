package com.khalil.offres.service;

import com.khalil.offres.dto.DemandeLettre;
import com.khalil.offres.dto.Lettre;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Prépare une lettre à partir d'un modèle et des seules compétences du CV citées dans l'annonce.
 */
@Service
public class LettreService {

    private static final int COMPETENCES_MAX = 5;
    private static final Pattern MOTS_FR = Pattern.compile(
            "\\b(le|les|des|une|vous|nous|pour|avec|dans|et|sur|du|votre)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern MOTS_EN = Pattern.compile(
            "\\b(the|and|you|we|for|with|of|our|to|will|your|in|is)\\b", Pattern.CASE_INSENSITIVE);
    private static final Map<String, String> EN_ANGLAIS = Map.of("API REST", "REST APIs");

    private final NotationService notation;
    private final Path dossier;

    /**
     * Prépare le service.
     *
     * @param notation comparaison avec le profil
     * @param dossier  dossier des données personnelles
     */
    public LettreService(NotationService notation, @Value("${offres.dossier-donnees}") String dossier) {
        this.notation = notation;
        this.dossier = Path.of(dossier);
    }

    /**
     * Rédige une proposition de lettre.
     *
     * @param d offre concernée
     * @return lettre à relire
     * @throws IOException si le modèle est illisible
     */
    public Lettre rediger(DemandeLettre d) throws IOException {
        String annonce = texte(d.poste()) + "\n" + texte(d.texte());
        String langue = "fr".equals(d.langue()) || "en".equals(d.langue()) ? d.langue() : langue(annonce);
        boolean anglais = "en".equals(langue);
        List<String> competences = notation.competencesCitees(annonce).stream()
                .limit(COMPETENCES_MAX)
                .map(c -> anglais ? EN_ANGLAIS.getOrDefault(c, c) : c)
                .toList();

        String entreprise = texte(d.entreprise()).strip();
        String poste = texte(d.poste()).strip();
        String chez = entreprise.isEmpty() ? "" : (anglais ? " at " : " chez ") + entreprise;
        String intro;
        if (anglais) {
            intro = competences.isEmpty()
                    ? "I would like to apply for the " + poste + " position" + chez + "."
                    : "Your " + poste + " position" + chez + " matches my experience with "
                            + enumerer(competences, " and ") + ".";
        } else {
            intro = competences.isEmpty()
                    ? "Je vous propose ma candidature au poste « " + poste + " »" + chez + "."
                    : "Votre offre « " + poste + " »" + chez + " correspond à mon expérience : "
                            + enumerer(competences, " et ") + ".";
        }

        String[] parties = modele(langue).split("(?m)^---$");
        String lieu = parties[notation.dansLePays(d.lieu()) || parties.length < 3 ? 1 : 2].strip();
        String lettre = parties[0].strip().replace("{intro}", intro).replace("{lieu}", lieu);
        return new Lettre(langue, lettre, competences);
    }

    /**
     * Lit le modèle personnel, ou l'exemple fourni.
     *
     * @param langue fr ou en
     * @return modèle : la lettre, la phrase pour un poste dans le pays, la phrase pour l'étranger
     * @throws IOException si le fichier est illisible
     */
    private String modele(String langue) throws IOException {
        String nom = "lettre-" + langue + ".txt";
        Path perso = dossier.resolve(nom);
        return Files.exists(perso) ? Files.readString(perso)
                : new ClassPathResource(nom).getContentAsString(StandardCharsets.UTF_8);
    }

    /**
     * Devine la langue de l'annonce.
     *
     * @param annonce texte
     * @return fr ou en
     */
    static String langue(String annonce) {
        long fr = MOTS_FR.matcher(annonce).results().count();
        long en = MOTS_EN.matcher(annonce).results().count();
        return fr > en || (fr == en && annonce.matches("(?is).*(d[ée]veloppeu|ing[ée]nieur).*")) ? "fr" : "en";
    }

    /**
     * Écrit une liste dans une phrase.
     *
     * @param mots mots à lister
     * @param et   mot de liaison
     * @return liste, par exemple « Java, Angular et SQL »
     */
    private static String enumerer(List<String> mots, String et) {
        int n = mots.size();
        return n == 1 ? mots.get(0) : String.join(", ", mots.subList(0, n - 1)) + et + mots.get(n - 1);
    }

    /**
     * Remplace un texte absent par un texte vide.
     *
     * @param t texte
     * @return texte jamais null
     */
    private static String texte(String t) {
        return t == null ? "" : t;
    }
}
