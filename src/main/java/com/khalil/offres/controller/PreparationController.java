package com.khalil.offres.controller;

import com.khalil.offres.dto.DemandeLettre;
import com.khalil.offres.dto.Lettre;
import com.khalil.offres.dto.MonProfil;
import com.khalil.offres.dto.Preparation;
import com.khalil.offres.service.LettreService;
import com.khalil.offres.service.MonProfilService;
import com.khalil.offres.source.Texte;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

/**
 * API de préparation d'une candidature. Rien n'est envoyé aux recruteurs.
 */
@RestController
@RequestMapping("/api")
public class PreparationController {

    private final MonProfilService profils;
    private final LettreService lettres;
    /** Une seule candidature est préparée à la fois. */
    private final AtomicReference<Preparation> courante = new AtomicReference<>();

    /**
     * Prépare le contrôleur.
     *
     * @param profils coordonnées
     * @param lettres rédaction des lettres
     */
    public PreparationController(MonProfilService profils, LettreService lettres) {
        this.profils = profils;
        this.lettres = lettres;
    }

    /**
     * Lit les coordonnées.
     *
     * @return profil
     * @throws IOException si le fichier est illisible
     */
    @GetMapping("/mon-profil")
    public MonProfil profil() throws IOException {
        return profils.lire();
    }

    /**
     * Enregistre les coordonnées.
     *
     * @param p profil saisi
     * @return profil enregistré
     * @throws IOException si l'écriture échoue
     */
    @PutMapping("/mon-profil")
    public MonProfil enregistrer(@RequestBody MonProfil p) throws IOException {
        return profils.enregistrer(p);
    }

    /**
     * Propose une lettre pour une offre.
     *
     * @param d offre concernée
     * @return lettre à relire
     * @throws IOException si le modèle est illisible
     */
    @PostMapping("/lettre")
    public Lettre lettre(@RequestBody DemandeLettre d) throws IOException {
        if (d.poste() == null || d.poste().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Poste obligatoire");
        }
        return lettres.rediger(d);
    }

    /**
     * Retient la candidature à remplir avec l'extension.
     *
     * @param p candidature relue
     * @return candidature complétée
     * @throws IOException si le profil est illisible
     */
    @PutMapping("/preparation")
    public Preparation preparer(@RequestBody Preparation p) throws IOException {
        if (p.url() != null && !p.url().isBlank() && !Texte.lienValide(p.url())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le lien doit commencer par https://");
        }
        courante.set(p);
        return completer(p);
    }

    /**
     * Donne à l'extension la candidature en cours.
     *
     * @return candidature avec le profil à jour
     * @throws IOException si le profil est illisible
     */
    @GetMapping("/preparation")
    public Preparation preparation() throws IOException {
        Preparation p = courante.get();
        if (p == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucune candidature préparée");
        }
        return completer(p);
    }

    /**
     * Donne le CV à joindre.
     *
     * @param langue fr ou en
     * @return fichier PDF
     */
    @GetMapping("/cv/{langue}")
    public ResponseEntity<Resource> cv(@PathVariable("langue") String langue) {
        Path cv = profils.cv(langue);
        if (!Files.exists(cv)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(new FileSystemResource(cv));
    }

    /**
     * Ajoute les coordonnées et la présence du CV.
     *
     * @param p candidature
     * @return candidature complétée
     * @throws IOException si le profil est illisible
     */
    private Preparation completer(Preparation p) throws IOException {
        String langue = "en".equals(p.langue()) ? "en" : "fr";
        return new Preparation(p.poste(), p.entreprise(), p.url(), langue, p.lettre(), profils.lire(),
                Files.exists(profils.cv(langue)));
    }
}
