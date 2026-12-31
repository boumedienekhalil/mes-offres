package com.khalil.offres.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khalil.offres.entity.Offre;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Offres de Jobicy (télétravail).
 */
@Component
public class SourceJobicy extends SourceJson {

    /**
     * Prépare la lecture de Jobicy.
     *
     * @param http   client web
     * @param mapper lecteur JSON
     */
    public SourceJobicy(ClientHttp http, ObjectMapper mapper) {
        super(http, mapper);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String nom() {
        return "Jobicy";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Duration delaiMinimum() {
        return Duration.ofHours(3);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Offre> lire() throws IOException {
        List<Offre> offres = new ArrayList<>();
        for (JsonNode n : liste("https://jobicy.com/api/jobs?count=50&tag=java", "jobs")) {
            Offre o = offre(texte(n, "id"), texte(n, "jobTitle"), texte(n, "companyName"),
                    texte(n, "url"), texte(n, "jobDescription"));
            String lieu = texte(n, "jobGeo");
            o.setLieu(lieu == null ? null : Texte.couper(lieu.replaceAll("\\s+", " "), 200));
            o.setTeletravail(true);
            o.setSalaire(salaire(n.path("salaryMin"), n.path("salaryMax"),
                    texte(n, "salaryCurrency"), texte(n, "salaryPeriod")));
            o.setDatePublication(dateTexte(n, "pubDate"));
            o.setDateExpiration(dateTexte(n, "expiryDate"));
            offres.add(o);
        }
        return offres;
    }
}
