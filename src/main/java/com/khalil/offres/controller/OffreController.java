package com.khalil.offres.controller;

import com.khalil.offres.dto.ResultatSource;
import com.khalil.offres.entity.Candidature;
import com.khalil.offres.entity.Offre;
import com.khalil.offres.entity.StatutOffre;
import com.khalil.offres.service.OffreService;
import com.khalil.offres.service.SynchronisationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API des offres.
 */
@RestController
@RequestMapping("/api/offres")
public class OffreController {

    private final OffreService offres;
    private final SynchronisationService synchronisation;

    /**
     * Prépare le contrôleur.
     *
     * @param offres          gestion des offres
     * @param synchronisation lecture des sites
     */
    public OffreController(OffreService offres, SynchronisationService synchronisation) {
        this.offres = offres;
        this.synchronisation = synchronisation;
    }

    /**
     * Liste les offres.
     *
     * @param refusees vrai pour voir les offres écartées
     * @return offres
     */
    @GetMapping
    public List<Offre> lister(@RequestParam(defaultValue = "false") boolean refusees) {
        return offres.lister(refusees);
    }

    /**
     * Lit les sites et ajoute les nouvelles offres.
     *
     * @return résultat pour chaque site
     */
    @PostMapping("/actualiser")
    public List<ResultatSource> actualiser() {
        return synchronisation.synchroniser();
    }

    /**
     * Change la situation d'une offre.
     *
     * @param id     identifiant
     * @param statut nouvelle situation
     * @return offre modifiée
     */
    @PutMapping("/{id}/statut/{statut}")
    public Offre changerStatut(@PathVariable("id") Long id, @PathVariable("statut") StatutOffre statut) {
        return offres.changerStatut(id, statut);
    }

    /**
     * Enregistre une candidature envoyée pour cette offre.
     *
     * @param id identifiant de l'offre
     * @return candidature créée
     */
    @PostMapping("/{id}/candidature")
    public Candidature postuler(@PathVariable("id") Long id) {
        return offres.postuler(id);
    }
}
