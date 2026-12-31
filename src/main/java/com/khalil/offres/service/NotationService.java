package com.khalil.offres.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.khalil.offres.dto.Profil;
import com.khalil.offres.entity.Acces;
import com.khalil.offres.entity.Offre;
import com.khalil.offres.source.Texte;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Compare une offre au profil et lui donne une note sur 100.
 */
@Service
public class NotationService {

    private static final Pattern JAVA = mot("java(?!\\s*script)|spring boot");
    private static final Pattern DEVELOPPEUR = Pattern.compile(
            "develop|engineer|ing[ée]nieur|entwickl|d[ée]velop|programm|software|back.?end|full.?stack|java",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern AUTRE_METIER = mot(
            "sales|pre-sales|solutions? (engineer|architect|consultant)|scrum master|product owner|manager|"
                    + "support|recruiter|data scientist|qa|test(er)?|devops|sre|security|teacher|trainer");
    private static final Pattern AUTRE_LANGAGE = mot(
            "\\.net|c#|c\\+\\+|php|symfony|laravel|ruby|rails|python|django|golang|go|rust|scala|node(\\.?js)?|"
                    + "react( native)?|vue|ios|android|swift|salesforce|sap|abap|wordpress");
    private static final Pattern DEBUTANT = mot(
            "intern(ship)?|stage|stagiaire|alternance|alternant|apprenti|werkstudent(in)?|praktikum|praktikant|"
                    + "junior|trainee|working student");
    private static final Pattern RESPONSABLE = mot("lead|principal|staff|head|director|architect|architecte");
    private static final Pattern EXPERIENCE = Pattern.compile(
            "(\\d{1,2})\\s*\\+?\\s*(?:(?:-|–|to|à)\\s*\\d{1,2}\\s*)?\\+?\\s*(?:years?|yrs|ans|ann[ée]es|jahre)"
                    + "[^.\\n]{0,40}?(?:exp|erfahrung)", Pattern.CASE_INSENSITIVE);
    private static final Pattern ALLEMAND_EXIGE = Pattern.compile(
            "(fluent|native|business|proficien\\w*|excellent|very good|c1|c2|b2)[^.\\n]{0,30}\\bgerman\\b"
                    + "|\\bgerman\\b[^.\\n]{0,25}(fluent|native|required|mandatory|c1|c2|b2)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern MOTS_ALLEMANDS = mot("und|wir|der|die|das|mit|für|dich|deine|unser|oder");
    private static final Pattern MONDE = mot("worldwide|anywhere|global|international|remote|africa|afrique|emea|mena");

    private static final Pattern TEMPS_PARTIEL = Pattern.compile(
            "\\bpart[- ]time\\b|temps partiel|\\b(?:1\\d|2\\d)\\s*(?:hrs?|hours|heures)\\s*(?:/|per|a|par|to start)\\s*\\w*"
                    + "|hours\\s*(?:/|per)\\s*week\\s*:?\\s*(?:1\\d|2\\d)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern TEMPS_PLEIN = Pattern.compile("full[- ]time|temps plein", Pattern.CASE_INSENSITIVE);
    // Sigles en majuscules seulement : "est" est un mot français courant
    private static final Pattern HORAIRES_USA = Pattern.compile(
            "\\b(?:EST|EDT|PST|PDT|CST)\\b|(?i:\\b(?:eastern|pacific|central) (?:standard )?time\\b"
                    + "|\\bUS (?:business |working )?hours\\b|\\bUS time ?zones?\\b)");
    private static final Pattern OBLIGATOIRE = Pattern.compile(
            "\\b(must|required|mandatory|minimum|requirements?|qualifications|obligatoire|exig[ée]e?s?|requis|"
                    + "profil recherch[ée]|what you.ll need|what you bring|what we.re looking for|"
                    + "what we are looking for|who you are|about you)\\b|\\d\\s*\\+?\\s*(years|ans)\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern FACULTATIF = Pattern.compile(
            "\\b(plus|bonus|nice|preferred|preferably|desirable|good to have|optional|advantage|ideally|not mandatory|"
                    + "not required|atout|souhait[ée]e?s?|id[ée]alement|appr[ée]ci[ée]e?s?)\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern AU_CHOIX = Pattern.compile(
            "\\b(or|ou|such as|like|e\\.g|similar|equivalent)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern AUTRE_PARTIE = Pattern.compile(
            "\\b(offer|benefits?|perks|compensation|about us|about the|responsibilit\\w*|what you.ll do|"
                    + "what you will|avantages|missions?|tech stack|our stack)\\b", Pattern.CASE_INSENSITIVE);

    private final Profil profil;

    /**
     * Charge le profil : celui du dossier de données s'il existe, sinon l'exemple fourni.
     *
     * @param mapper  lecteur JSON
     * @param dossier dossier des données personnelles
     * @throws IOException si le fichier est illisible
     */
    public NotationService(ObjectMapper mapper, @Value("${offres.dossier-donnees}") String dossier)
            throws IOException {
        Path perso = Path.of(dossier, "profil.json");
        try (InputStream in = Files.exists(perso)
                ? Files.newInputStream(perso) : new ClassPathResource("profil.json").getInputStream()) {
            this.profil = mapper.readValue(in, Profil.class);
        }
    }

    /**
     * Prépare la recherche d'un mot entier.
     *
     * @param motif expression à chercher
     * @return motif compilé
     */
    private static Pattern mot(String motif) {
        return Pattern.compile("(?<![\\p{L}\\p{N}_])(?:" + motif + ")(?![\\p{L}\\p{N}_])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    /**
     * Indique si l'offre parle de Java ou de Spring Boot.
     *
     * @param o offre
     * @return vrai si elle mérite d'être gardée
     */
    public boolean concerneLeProfil(Offre o) {
        return JAVA.matcher(o.getTitre() + "\n" + o.getDescription()).find();
    }

    /**
     * Cherche les compétences du profil citées dans un texte.
     *
     * @param texte annonce
     * @return noms des compétences, les plus importantes d'abord
     */
    public List<String> competencesCitees(String texte) {
        return profil.competences().stream()
                .filter(c -> mot(c.motif()).matcher(texte).find())
                .map(Profil.Techno::nom)
                .toList();
    }

    /**
     * Indique si un lieu est dans le pays de résidence.
     *
     * @param lieu ville ou pays
     * @return vrai s'il est dans le pays
     */
    public boolean dansLePays(String lieu) {
        return lieu != null && profil.paysAcceptes().stream()
                .anyMatch(p -> mot(Pattern.quote(p)).matcher(lieu).find());
    }

    /**
     * Remplit la note, l'accès, les points forts et les points à vérifier.
     *
     * @param o offre à noter
     */
    public void noter(Offre o) {
        String titre = o.getTitre();
        String tout = titre + "\n" + (o.getDescription() == null ? "" : o.getDescription());
        List<String> forts = new ArrayList<>();
        List<String> verifier = new ArrayList<>();
        int score = 0;

        for (Profil.Techno c : profil.competences()) {
            if (mot(c.motif()).matcher(tout).find()) {
                score += c.points();
                forts.add(c.nom());
            }
        }

        boolean javaDansTitre = JAVA.matcher(titre).find();
        if (javaDansTitre) {
            score += 12;
        }
        if (AUTRE_METIER.matcher(titre).find() || !DEVELOPPEUR.matcher(titre).find()) {
            score -= 30;
            verifier.add("Le poste n'est peut-être pas un poste de développeur");
        } else {
            score += 8;
        }
        if (!javaDansTitre && AUTRE_LANGAGE.matcher(titre).find()) {
            score -= 25;
            verifier.add("Le titre cite un autre langage que Java");
        }
        if (DEBUTANT.matcher(titre).find()) {
            score -= 30;
            verifier.add("Poste débutant ou stage");
        }
        if (RESPONSABLE.matcher(titre).find()) {
            score -= 10;
            verifier.add("Poste de responsable technique");
        }

        int annees = anneesDemandees(tout);
        if (annees > profil.anneesExperience()) {
            verifier.add(annees + " ans d'expérience demandés");
            score -= annees > profil.anneesExperience() + 2 ? 15 : 5;
        }

        if (profil.motsAllemandInterdits() && allemand(tout)) {
            score -= 30;
            verifier.add("Allemand demandé");
        }

        o.setAcces(acces(o.getLieu(), o.isTeletravail()));
        switch (o.getAcces()) {
            case OUVERT -> score += 10;
            case AUTORISATION -> verifier.add("Sur place à l'étranger : autorisation de travail");
            case LIMITE -> {
                score -= 25;
                verifier.add("Télétravail limité à certains pays");
            }
        }

        if (TEMPS_PARTIEL.matcher(tout).find() && !TEMPS_PLEIN.matcher(tout).find()) {
            score -= 20;
            verifier.add("Temps partiel");
        }
        if (o.isTeletravail() && HORAIRES_USA.matcher(tout).find()) {
            score -= 10;
            verifier.add("Horaires américains");
        }

        List<String> obligatoires = obligatoiresAbsentes(tout);
        if (!obligatoires.isEmpty()) {
            score -= Math.min(36, 12 * obligatoires.size());
            verifier.add("Semble obligatoire, absent du CV : " + String.join(", ", obligatoires));
        }

        List<String> absentes = new ArrayList<>();
        for (Profil.Techno t : profil.technosAbsentes()) {
            if (!obligatoires.contains(t.nom()) && mot(t.motif()).matcher(tout).find()) {
                absentes.add(t.nom());
            }
        }
        if (!absentes.isEmpty()) {
            verifier.add("Cité dans l'annonce, absent du CV : " + String.join(", ", absentes));
        }

        o.setScore(Math.max(0, Math.min(100, score)));
        o.setPointsForts(Texte.couper(String.join(";", forts), 1000));
        o.setAVerifier(Texte.couper(String.join(";", verifier), 1000));
    }

    /**
     * Cherche les technologies absentes du CV qui semblent obligatoires, ligne par ligne.
     *
     * @param texte annonce
     * @return noms des technologies
     */
    public List<String> obligatoiresAbsentes(String texte) {
        List<String> trouvees = new ArrayList<>();
        boolean partieObligatoire = false;
        for (String ligne : texte.split("\\n")) {
            boolean facultatif = FACULTATIF.matcher(ligne).find();
            boolean obligatoire = OBLIGATOIRE.matcher(ligne).find();
            boolean titre = !ligne.startsWith("-") && ligne.length() < 80 && !ligne.endsWith(".");
            if (titre && (facultatif || AUTRE_PARTIE.matcher(ligne).find())) {
                partieObligatoire = false;
            } else if (titre && obligatoire) {
                partieObligatoire = true;
            }
            if (facultatif || !(obligatoire || partieObligatoire)) {
                continue;
            }
            // "MySQL, PostgreSQL ou Oracle" : une seule suffit, et le CV en contient une
            boolean choixCouvert = AU_CHOIX.matcher(ligne).find()
                    && profil.competences().stream().anyMatch(c -> mot(c.motif()).matcher(ligne).find());
            for (Profil.Techno t : profil.technosAbsentes()) {
                if (!choixCouvert && !trouvees.contains(t.nom()) && mot(t.motif()).matcher(ligne).find()) {
                    trouvees.add(t.nom());
                }
            }
        }
        return trouvees;
    }

    /**
     * Cherche le nombre d'années d'expérience demandé.
     *
     * @param texte annonce
     * @return plus petit nombre trouvé, 0 si rien
     */
    static int anneesDemandees(String texte) {
        int min = 0;
        Matcher m = EXPERIENCE.matcher(texte);
        while (m.find()) {
            int n = Integer.parseInt(m.group(1));
            if (n > 0 && n <= 15 && (min == 0 || n < min)) {
                min = n;
            }
        }
        return min;
    }

    /**
     * Repère une annonce écrite en allemand ou qui exige l'allemand.
     *
     * @param texte annonce
     * @return vrai si l'allemand semble nécessaire
     */
    static boolean allemand(String texte) {
        if (ALLEMAND_EXIGE.matcher(texte).find()) {
            return true;
        }
        long mots = texte.split("\\s+").length;
        return mots > 30 && MOTS_ALLEMANDS.matcher(texte).results().count() * 100 / mots >= 5;
    }

    /**
     * Détermine si le poste est accessible depuis le pays de résidence.
     *
     * @param lieu        lieu ou zone de l'offre
     * @param teletravail vrai si le poste est en télétravail
     * @return accès au poste
     */
    Acces acces(String lieu, boolean teletravail) {
        String l = lieu == null ? "" : lieu.toLowerCase();
        if (dansLePays(lieu)) {
            return Acces.OUVERT;
        }
        if (!teletravail && !l.contains("remote")) {
            return Acces.AUTORISATION;
        }
        // "Remote - USA" cite un pays : ce n'est pas ouvert au monde entier
        String reste = MONDE.matcher(l).replaceAll("").replaceAll("[^\\p{L}]+", "");
        return reste.isEmpty() ? Acces.OUVERT : Acces.LIMITE;
    }
}
