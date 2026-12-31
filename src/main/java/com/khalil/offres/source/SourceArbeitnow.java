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
 * Offres d'Arbeitnow (Europe, surtout Allemagne).
 */
@Component
public class SourceArbeitnow extends SourceJson {

    private static final int PAGES = 3;

    /**
     * Prépare la lecture d'Arbeitnow.
     *
     * @param http   client web
     * @param mapper lecteur JSON
     */
    public SourceArbeitnow(ClientHttp http, ObjectMapper mapper) {
        super(http, mapper);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String nom() {
        return "Arbeitnow";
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
        for (int page = 1; page <= PAGES; page++) {
            for (JsonNode n : liste("https://www.arbeitnow.com/api/job-board-api?page=" + page, "data")) {
                Offre o = offre(texte(n, "slug"), texte(n, "title"), texte(n, "company_name"),
                        texte(n, "url"), texte(n, "description"));
                o.setLieu(Texte.couper(texte(n, "location"), 200));
                o.setTeletravail(n.path("remote").asBoolean());
                o.setDatePublication(dateSecondes(n, "created_at"));
                offres.add(o);
            }
        }
        return offres;
    }
}
