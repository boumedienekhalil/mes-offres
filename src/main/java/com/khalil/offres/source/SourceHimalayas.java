package com.khalil.offres.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khalil.offres.entity.Offre;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Offres de Himalayas (télétravail dans le monde).
 */
@Component
public class SourceHimalayas extends SourceJson {

    private static final List<String> RECHERCHES = List.of(
            "q=java%20spring%20boot", "q=java%20angular", "q=java%20developer&worldwide=true");

    /**
     * Prépare la lecture de Himalayas.
     *
     * @param http   client web
     * @param mapper lecteur JSON
     */
    public SourceHimalayas(ClientHttp http, ObjectMapper mapper) {
        super(http, mapper);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String nom() {
        return "Himalayas";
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
        Map<String, Offre> offres = new LinkedHashMap<>();
        for (String recherche : RECHERCHES) {
            String url = "https://himalayas.app/jobs/api/search?" + recherche + "&sort=recent&page=1";
            for (JsonNode n : liste(url, "jobs")) {
                Offre o = offre(texte(n, "guid"), texte(n, "title"), texte(n, "companyName"),
                        texte(n, "applicationLink"), texte(n, "description"));
                List<String> pays = new ArrayList<>();
                n.path("locationRestrictions").forEach(p -> pays.add(p.asText()));
                o.setLieu(resumer(pays));
                o.setTeletravail(true);
                o.setSalaire(salaire(n.path("minSalary"), n.path("maxSalary"),
                        texte(n, "currency"), texte(n, "salaryPeriod")));
                o.setDatePublication(dateSecondes(n, "pubDate"));
                o.setDateExpiration(dateSecondes(n, "expiryDate"));
                offres.putIfAbsent(o.getReference(), o);
            }
        }
        return new ArrayList<>(offres.values());
    }

    /**
     * Résume une longue liste de pays, en gardant l'Algérie visible.
     *
     * @param pays pays acceptés, vide si aucun filtre
     * @return texte court
     */
    static String resumer(List<String> pays) {
        if (pays.isEmpty()) {
            return "Worldwide";
        }
        if (pays.contains("Algeria")) {
            return pays.size() == 1 ? "Algeria" : "Algeria et " + (pays.size() - 1) + " autres pays";
        }
        if (pays.size() <= 4) {
            return String.join(", ", pays);
        }
        return String.join(", ", pays.subList(0, 3)) + " et " + (pays.size() - 3) + " autres pays";
    }
}
