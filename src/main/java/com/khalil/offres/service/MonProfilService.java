package com.khalil.offres.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.khalil.offres.dto.MonProfil;
import com.khalil.offres.source.Texte;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

/**
 * Lecture et enregistrement des coordonnées dans le dossier de données.
 */
@Service
public class MonProfilService {

    private final ObjectMapper mapper;
    private final Path dossier;

    /**
     * Prépare le service.
     *
     * @param mapper  lecteur JSON
     * @param dossier dossier des données personnelles
     */
    public MonProfilService(ObjectMapper mapper, @Value("${offres.dossier-donnees}") String dossier) {
        this.mapper = mapper;
        this.dossier = Path.of(dossier);
    }

    /**
     * Lit les coordonnées.
     *
     * @return profil enregistré, ou profil vide
     * @throws IOException si le fichier est illisible
     */
    public MonProfil lire() throws IOException {
        Path fichier = dossier.resolve("mon-profil.json");
        return Files.exists(fichier) ? mapper.readValue(fichier.toFile(), MonProfil.class) : MonProfil.vide();
    }

    /**
     * Enregistre les coordonnées.
     *
     * @param p profil saisi
     * @return profil enregistré
     * @throws IOException si l'écriture échoue
     */
    public synchronized MonProfil enregistrer(MonProfil p) throws IOException {
        boolean liensValides = Stream.of(p.linkedin(), p.github(), p.portfolio())
                .allMatch(l -> l == null || l.isBlank() || Texte.lienValide(l.strip()));
        if (!liensValides) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les liens doivent commencer par https://");
        }
        Files.createDirectories(dossier);
        // Écriture dans un fichier à part, puis remplacement : une coupure ne casse pas l'ancien profil
        Path temporaire = dossier.resolve("mon-profil.json.tmp");
        mapper.writerWithDefaultPrettyPrinter().writeValue(temporaire.toFile(), p);
        Files.move(temporaire, dossier.resolve("mon-profil.json"), StandardCopyOption.REPLACE_EXISTING);
        return p;
    }

    /**
     * Donne le chemin du CV dans une langue.
     *
     * @param langue fr ou en
     * @return chemin du fichier PDF, présent ou non
     */
    public Path cv(String langue) {
        return dossier.resolve("en".equals(langue) ? "cv-en.pdf" : "cv-fr.pdf");
    }
}
