package com.khalil.offres.service;

import com.khalil.offres.entity.Candidature;
import com.khalil.offres.entity.EtatCandidature;
import com.khalil.offres.entity.Offre;
import com.khalil.offres.entity.StatutOffre;
import com.khalil.offres.repository.CandidatureRepository;
import com.khalil.offres.repository.OffreRepository;
import com.khalil.offres.source.Texte;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Gestion des offres enregistrées.
 */
@Service
public class OffreService {

    /** Au-delà, une annonce sans date de fin est considérée comme périmée. */
    static final int JOURS_MAX = 45;

    private final OffreRepository offres;
    private final CandidatureRepository candidatures;
    private final NotationService notation;

    /**
     * Prépare le service.
     *
     * @param offres       accès aux offres
     * @param candidatures accès aux candidatures
     * @param notation     notation des offres
     */
    public OffreService(OffreRepository offres, CandidatureRepository candidatures, NotationService notation) {
        this.offres = offres;
        this.candidatures = candidatures;
        this.notation = notation;
    }

    /**
     * Liste les offres.
     *
     * @param refusees vrai pour voir seulement les offres écartées
     * @return offres triées par note
     */
    @Transactional(readOnly = true)
    public List<Offre> lister(boolean refusees) {
        return offres.findByStatutInOrderByScoreDescDatePublicationDesc(refusees
                ? List.of(StatutOffre.REFUSEE) : List.of(StatutOffre.NOUVELLE, StatutOffre.VUE));
    }

    /**
     * Ajoute les offres utiles et ignore celles déjà connues.
     *
     * @param lues offres lues sur un site
     * @return nombre d'offres ajoutées
     */
    @Transactional
    public int ajouter(List<Offre> lues) {
        Set<String> references = new HashSet<>();
        Set<String> annonces = new HashSet<>();
        for (Offre o : offres.findAll()) {
            references.add(o.getSource() + "|" + o.getReference());
            annonces.add(cle(o.getTitre(), o.getEntreprise()));
        }
        for (Candidature c : candidatures.findAll()) {
            annonces.add(cle(c.getPoste(), c.getEntreprise()));
        }

        List<Offre> nouvelles = new ArrayList<>();
        for (Offre o : lues) {
            if (o.getTitre() == null || o.getTitre().isBlank() || o.getReference() == null
                    || !Texte.lienValide(o.getUrl()) || o.getUrl().length() > 1000
                    || perimee(o) || !notation.concerneLeProfil(o)) {
                continue;
            }
            if (references.add(o.getSource() + "|" + o.getReference())
                    && annonces.add(cle(o.getTitre(), o.getEntreprise()))) {
                notation.noter(o);
                o.setStatut(StatutOffre.NOUVELLE);
                o.setDateImport(LocalDateTime.now());
                nouvelles.add(o);
            }
        }
        offres.saveAll(nouvelles);
        return nouvelles.size();
    }

    /**
     * Recalcule les notes au démarrage, pour appliquer les dernières règles et le profil actuel.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void renoter() {
        offres.findAll().forEach(notation::noter);
    }

    /**
     * Supprime les annonces périmées, comme les sites le demandent. Les candidatures sont conservées.
     */
    @Transactional
    public void supprimerPerimees() {
        offres.deleteAll(offres.findAll().stream().filter(OffreService::perimee).toList());
    }

    /**
     * Change la situation d'une offre.
     *
     * @param id     identifiant
     * @param statut nouvelle situation
     * @return offre modifiée
     */
    @Transactional
    public Offre changerStatut(Long id, StatutOffre statut) {
        if (statut == StatutOffre.POSTULEE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Utiliser « J'ai postulé »");
        }
        Offre o = trouver(id);
        if (o.getStatut() != StatutOffre.POSTULEE) {
            o.setStatut(statut);
        }
        return o;
    }

    /**
     * Enregistre que la candidature a été envoyée par l'utilisateur.
     *
     * @param id identifiant de l'offre
     * @return candidature créée
     */
    @Transactional
    public Candidature postuler(Long id) {
        Offre o = trouver(id);
        if (candidatures.existsByOffreId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Candidature déjà enregistrée");
        }
        o.setStatut(StatutOffre.POSTULEE);
        Candidature c = new Candidature();
        c.setEntreprise(o.getEntreprise() == null || o.getEntreprise().isBlank()
                ? "Entreprise non précisée" : o.getEntreprise());
        c.setPoste(o.getTitre());
        c.setVille(o.getLieu());
        c.setSite(o.getSource());
        c.setUrl(o.getUrl());
        c.setDateEnvoi(LocalDate.now());
        c.setEtat(EtatCandidature.ENVOYEE);
        c.setOffreId(o.getId());
        return candidatures.save(c);
    }

    /**
     * Cherche une offre.
     *
     * @param id identifiant
     * @return offre trouvée
     */
    private Offre trouver(Long id) {
        return offres.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable"));
    }

    /**
     * Indique si une annonce est terminée ou trop ancienne.
     *
     * @param o offre
     * @return vrai si elle est périmée
     */
    static boolean perimee(Offre o) {
        LocalDate jour = LocalDate.now();
        if (o.getDateExpiration() != null) {
            return o.getDateExpiration().isBefore(jour);
        }
        return o.getDatePublication() != null && o.getDatePublication().isBefore(jour.minusDays(JOURS_MAX));
    }

    /**
     * Fabrique une clé pour repérer la même annonce sur deux sites.
     *
     * @param titre      intitulé
     * @param entreprise entreprise
     * @return clé de comparaison
     */
    private static String cle(String titre, String entreprise) {
        return Texte.cle(titre) + "|" + Texte.cle(entreprise);
    }
}
