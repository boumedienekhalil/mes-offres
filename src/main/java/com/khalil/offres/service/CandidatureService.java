package com.khalil.offres.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khalil.offres.entity.Candidature;
import com.khalil.offres.entity.EtatCandidature;
import com.khalil.offres.repository.CandidatureRepository;
import com.khalil.offres.source.Texte;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Suivi des candidatures.
 */
@Service
public class CandidatureService {

    private static final Logger LOG = LoggerFactory.getLogger(CandidatureService.class);

    private final CandidatureRepository candidatures;
    private final ObjectMapper mapper;
    private final Path initiales;

    /**
     * Prépare le service.
     *
     * @param candidatures accès aux candidatures
     * @param mapper       lecteur JSON
     * @param dossier      dossier des données personnelles
     */
    public CandidatureService(CandidatureRepository candidatures, ObjectMapper mapper,
                              @Value("${offres.dossier-donnees}") String dossier) {
        this.candidatures = candidatures;
        this.mapper = mapper;
        this.initiales = Path.of(dossier, "candidatures-initiales.json");
    }

    /**
     * Au tout premier démarrage, charge les candidatures déjà envoyées.
     *
     * @throws IOException si le fichier est illisible
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void chargerInitiales() throws IOException {
        if (candidatures.count() > 0 || !Files.exists(initiales)) {
            return;
        }
        List<Candidature> liste = mapper.readValue(initiales.toFile(), new TypeReference<>() {
        });
        candidatures.saveAll(liste);
        LOG.info("{} candidatures chargées", liste.size());
    }

    /**
     * Liste les candidatures.
     *
     * @return candidatures, les plus récentes d'abord
     */
    @Transactional(readOnly = true)
    public List<Candidature> lister() {
        return candidatures.findAllByOrderByDateEnvoiDescIdDesc();
    }

    /**
     * Ajoute une candidature envoyée sur un autre site.
     *
     * @param c candidature saisie
     * @return candidature enregistrée
     */
    @Transactional
    public Candidature ajouter(Candidature c) {
        c.setId(null);
        c.setOffreId(null);
        if (c.getDateEnvoi() == null) {
            c.setDateEnvoi(LocalDate.now());
        }
        if (c.getEtat() == null) {
            c.setEtat(EtatCandidature.ENVOYEE);
        }
        verifier(c);
        return candidatures.save(c);
    }

    /**
     * Modifie l'avancement et la remarque d'une candidature.
     *
     * @param id   identifiant
     * @param etat nouvel avancement, ou null pour ne pas le changer
     * @param note nouvelle remarque, ou null pour ne pas la changer
     * @return candidature modifiée
     */
    @Transactional
    public Candidature modifier(Long id, EtatCandidature etat, String note) {
        Candidature c = candidatures.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidature introuvable"));
        if (etat != null) {
            c.setEtat(etat);
        }
        if (note != null) {
            c.setNote(Texte.couper(note.strip(), 2000));
        }
        return c;
    }

    /**
     * Vérifie les champs saisis.
     *
     * @param c candidature
     */
    private static void verifier(Candidature c) {
        if (vide(c.getEntreprise()) || vide(c.getPoste())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Entreprise et poste obligatoires");
        }
        if (vide(c.getUrl())) {
            c.setUrl(null);
        } else if (!Texte.lienValide(c.getUrl().strip()) || c.getUrl().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le lien doit commencer par https://");
        } else {
            c.setUrl(c.getUrl().strip());
        }
        c.setEntreprise(Texte.couper(c.getEntreprise().strip(), 200));
        c.setPoste(Texte.couper(c.getPoste().strip(), 300));
        c.setVille(Texte.couper(c.getVille(), 200));
        c.setSite(Texte.couper(c.getSite(), 100));
        c.setNote(Texte.couper(c.getNote(), 2000));
    }

    /**
     * Indique si un texte est absent.
     *
     * @param t texte
     * @return vrai s'il est vide
     */
    private static boolean vide(String t) {
        return t == null || t.isBlank();
    }
}
