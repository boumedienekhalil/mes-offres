package com.khalil.offres.controller;

import com.khalil.offres.entity.Candidature;
import com.khalil.offres.entity.EtatCandidature;
import com.khalil.offres.service.CandidatureService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API du suivi des candidatures.
 */
@RestController
@RequestMapping("/api/candidatures")
public class CandidatureController {

    private final CandidatureService candidatures;

    /**
     * Prépare le contrôleur.
     *
     * @param candidatures suivi des candidatures
     */
    public CandidatureController(CandidatureService candidatures) {
        this.candidatures = candidatures;
    }

    /**
     * Changement demandé sur une candidature.
     *
     * @param etat nouvel avancement
     * @param note nouvelle remarque
     */
    public record Modification(EtatCandidature etat, String note) {
    }

    /**
     * Liste les candidatures.
     *
     * @return candidatures
     */
    @GetMapping
    public List<Candidature> lister() {
        return candidatures.lister();
    }

    /**
     * Ajoute une candidature.
     *
     * @param c candidature saisie
     * @return candidature enregistrée
     */
    @PostMapping
    public Candidature ajouter(@RequestBody Candidature c) {
        return candidatures.ajouter(c);
    }

    /**
     * Modifie une candidature.
     *
     * @param id identifiant
     * @param m  changement demandé
     * @return candidature modifiée
     */
    @PutMapping("/{id}")
    public Candidature modifier(@PathVariable("id") Long id, @RequestBody Modification m) {
        return candidatures.modifier(id, m.etat(), m.note());
    }
}
