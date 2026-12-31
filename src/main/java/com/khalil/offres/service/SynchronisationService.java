package com.khalil.offres.service;

import com.khalil.offres.dto.ResultatSource;
import com.khalil.offres.entity.Offre;
import com.khalil.offres.entity.Synchronisation;
import com.khalil.offres.repository.SynchronisationRepository;
import com.khalil.offres.source.SourceOffres;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Lit les sites, un par un, en respectant le délai de chacun.
 */
@Service
public class SynchronisationService {

    private static final Logger LOG = LoggerFactory.getLogger(SynchronisationService.class);
    /** Après une erreur, on peut réessayer plus vite, sans insister. */
    private static final Duration DELAI_ERREUR = Duration.ofMinutes(30);

    private final List<SourceOffres> sources;
    private final SynchronisationRepository dates;
    private final OffreService offres;

    /**
     * Prépare le service.
     *
     * @param sources sites disponibles
     * @param dates   dates de lecture
     * @param offres  gestion des offres
     */
    public SynchronisationService(List<SourceOffres> sources, SynchronisationRepository dates, OffreService offres) {
        this.sources = sources;
        this.dates = dates;
        this.offres = offres;
    }

    /**
     * Lit chaque site dont le délai est passé. Un site en panne ne bloque pas les autres.
     *
     * @return résultat pour chaque site
     */
    public synchronized List<ResultatSource> synchroniser() {
        offres.supprimerPerimees();
        List<ResultatSource> resultats = new ArrayList<>();
        for (SourceOffres source : sources) {
            resultats.add(lire(source));
        }
        return resultats;
    }

    /**
     * Lit un site si son délai est passé.
     *
     * @param source site à lire
     * @return résultat de la lecture
     */
    private ResultatSource lire(SourceOffres source) {
        LocalDateTime maintenant = LocalDateTime.now();
        Synchronisation s = dates.findById(source.nom()).orElse(null);
        if (s != null) {
            LocalDateTime prochaine = prochaine(source, s.getDerniereTentative(), s.isReussie());
            if (prochaine.isAfter(maintenant)) {
                return new ResultatSource(source.nom(), s.isReussie() ? "ATTENTE" : "ERREUR", 0, prochaine);
            }
        }
        boolean reussie = true;
        int ajoutees = 0;
        try {
            List<Offre> lues = source.lire();
            ajoutees = offres.ajouter(lues);
            LOG.info("{} : {} annonces lues, {} ajoutées", source.nom(), lues.size(), ajoutees);
        } catch (Exception e) {
            LOG.warn("Lecture de {} impossible : {}", source.nom(), e.toString());
            reussie = false;
        }
        Synchronisation trace = new Synchronisation();
        trace.setSource(source.nom());
        trace.setDerniereTentative(maintenant);
        trace.setReussie(reussie);
        dates.save(trace);
        return new ResultatSource(source.nom(), reussie ? "LUE" : "ERREUR", ajoutees,
                prochaine(source, maintenant, reussie));
    }

    /**
     * Calcule la prochaine lecture possible.
     *
     * @param source   site
     * @param derniere dernière lecture
     * @param reussie  vrai si elle a réussi
     * @return date de la prochaine lecture
     */
    private static LocalDateTime prochaine(SourceOffres source, LocalDateTime derniere, boolean reussie) {
        // Remotive limite le nombre de lectures par jour : son délai vaut aussi après une erreur
        boolean strict = source.delaiMinimum().compareTo(Duration.ofHours(6)) >= 0;
        return derniere.plus(reussie || strict ? source.delaiMinimum() : DELAI_ERREUR);
    }
}
