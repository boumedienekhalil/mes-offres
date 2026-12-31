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
 * Offres de Remotive (télétravail). Le site demande 4 lectures par jour au maximum.
 */
@Component
public class SourceRemotive extends SourceJson {

    /**
     * Prépare la lecture de Remotive.
     *
     * @param http   client web
     * @param mapper lecteur JSON
     */
    public SourceRemotive(ClientHttp http, ObjectMapper mapper) {
        super(http, mapper);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String nom() {
        return "Remotive";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Duration delaiMinimum() {
        return Duration.ofHours(6);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Offre> lire() throws IOException {
        List<Offre> offres = new ArrayList<>();
        for (JsonNode n : liste("https://remotive.com/api/remote-jobs?search=java", "jobs")) {
            Offre o = offre(texte(n, "id"), texte(n, "title"), texte(n, "company_name"),
                    texte(n, "url"), texte(n, "description"));
            o.setLieu(Texte.couper(texte(n, "candidate_required_location"), 200));
            o.setTeletravail(true);
            o.setSalaire(Texte.couper(texte(n, "salary"), 120));
            o.setDatePublication(dateTexte(n, "publication_date"));
            offres.add(o);
        }
        return offres;
    }
}
