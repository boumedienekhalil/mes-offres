package com.khalil.offres;

import com.fasterxml.jackson.databind.JsonNode;
import com.khalil.offres.source.ClientHttp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Parcours complet avec de faux sites : lecture, tri, refus, candidature.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:test", "offres.dossier-donnees=dossier-inexistant",
        "logging.file.name="})
class ApplicationTest {

    private static final AtomicInteger APPELS = new AtomicInteger();

    @Autowired
    private TestRestTemplate web;

    /** Remplace internet par des réponses de la même forme que les vrais sites. */
    @TestConfiguration
    static class FauxSites {

        /**
         * Fabrique le faux client web.
         *
         * @return client de test
         */
        @Bean
        @Primary
        ClientHttp fauxClient() {
            return FauxSites::repondre;
        }

        /**
         * Répond selon le site demandé.
         *
         * @param url adresse
         * @return JSON du site
         * @throws IOException pour simuler une panne
         */
        private static String repondre(String url) throws IOException {
            APPELS.incrementAndGet();
            long hier = Instant.now().getEpochSecond() - 86400;
            LocalDate jour = LocalDate.now();
            if (url.contains("himalayas")) {
                return """
                        {"jobs":[
                        {"guid":"h1","title":"Java Full Stack Developer","companyName":"Alpha &amp; Co","locationRestrictions":[],
                         "minSalary":50000,"maxSalary":75000,"salaryPeriod":"annual","currency":"EUR",
                         "description":"<p>Spring Boot &amp; Angular</p><ul><li>REST</li></ul><script>alert(1)</script>",
                         "pubDate":%d,"expiryDate":%d,"applicationLink":"https://himalayas.app/x?utm_source=api"},
                        {"guid":"h2","title":"Java Developer","companyName":"Perimee","locationRestrictions":["Spain"],
                         "description":"Java","pubDate":%d,"expiryDate":%d,"applicationLink":"https://himalayas.app/y"},
                        {"guid":"h3","title":"Java Developer","companyName":"Lien","description":"Java",
                         "pubDate":%d,"applicationLink":"javascript:alert(1)"}]}
                        """.formatted(hier, hier + 900000, hier, hier - 900000, hier);
            }
            if (url.contains("jobicy")) {
                return """
                        {"jobs":[
                        {"id":1,"url":"https://jobicy.com/jobs/1","jobTitle":"Java full-stack developer","companyName":"ALPHA & CO",
                         "jobGeo":"USA","jobDescription":"<p>Java</p>","pubDate":"%sT09:16:53+00:00"},
                        {"id":2,"url":"https://jobicy.com/jobs/2","jobTitle":"Backend Engineer","companyName":"Beta",
                         "jobGeo":"Canada,  USA","jobDescription":"<p>Java, Spring</p>","pubDate":"%sT09:16:53+00:00"},
                        {"id":3,"url":"https://jobicy.com/jobs/3","jobTitle":"Sales","companyName":"Gamma",
                         "jobGeo":"USA","jobDescription":"<p>JavaScript</p>","pubDate":"%sT09:16:53+00:00"}]}
                        """.formatted(jour, jour, jour);
            }
            if (url.contains("arbeitnow")) {
                return url.endsWith("page=1") ? """
                        {"data":[{"slug":"a1","title":"Java Entwickler","company_name":"Delta","location":"Berlin","remote":false,
                         "description":"&lt;p&gt;Java &amp;amp; Spring&lt;/p&gt;","url":"https://www.arbeitnow.com/a1","created_at":%d}]}
                        """.formatted(hier) : "{\"data\":[]}";
            }
            throw new IOException("Réponse 503");
        }
    }

    /** Suit le parcours d'un utilisateur. */
    @Test
    void parcours() {
        JsonNode lecture = web.postForObject("/api/offres/actualiser", null, JsonNode.class);
        assertThat(lecture.findValuesAsText("etat")).containsExactlyInAnyOrder("LUE", "LUE", "LUE", "ERREUR");
        assertThat(lecture.toString()).contains("\"source\":\"Remotive\",\"etat\":\"ERREUR\"");

        JsonNode offres = web.getForObject("/api/offres", JsonNode.class);
        assertThat(offres.findValuesAsText("entreprise")).containsExactlyInAnyOrder("Alpha & Co", "Beta", "Delta");
        JsonNode premiere = offres.get(0);
        assertThat(premiere.get("entreprise").asText()).isEqualTo("Alpha & Co");
        assertThat(premiere.get("salaire").asText()).isEqualTo("50 000 à 75 000 EUR par an");
        assertThat(premiere.get("description").asText()).isEqualTo("Spring Boot & Angular\n- REST");
        assertThat(premiere.has("averifier")).isTrue();
        assertThat(offres.toString()).contains("Java & Spring");

        // Relire tout de suite n'appelle aucun site
        int appels = APPELS.get();
        web.postForObject("/api/offres/actualiser", null, JsonNode.class);
        assertThat(APPELS.get()).isEqualTo(appels);

        long id = premiere.get("id").asLong();
        JsonNode c = web.postForObject("/api/offres/" + id + "/candidature", null, JsonNode.class);
        assertThat(c.get("etat").asText()).isEqualTo("ENVOYEE");
        assertThat(web.postForEntity("/api/offres/" + id + "/candidature", null, String.class)
                .getStatusCode().value()).isEqualTo(409);

        long autre = offres.get(1).get("id").asLong();
        web.put("/api/offres/" + autre + "/statut/REFUSEE", null);
        assertThat(web.getForObject("/api/offres", JsonNode.class)).hasSize(1);
        assertThat(web.getForObject("/api/offres?refusees=true", JsonNode.class)).hasSize(1);

        ResponseEntity<JsonNode> m = web.exchange("/api/candidatures/" + c.get("id").asLong(), HttpMethod.PUT,
                new HttpEntity<>(Map.of("etat", "ENTRETIEN", "note", "Lundi 10h")), JsonNode.class);
        assertThat(m.getBody().get("etat").asText()).isEqualTo("ENTRETIEN");
        assertThat(m.getBody().get("note").asText()).isEqualTo("Lundi 10h");

        assertThat(web.postForEntity("/api/candidatures",
                Map.of("entreprise", "X", "poste", "Y", "url", "javascript:alert(1)"), String.class)
                .getStatusCode().value()).isEqualTo(400);
        assertThat(web.postForEntity("/api/candidatures", Map.of("entreprise", "X", "poste", "Y"), String.class)
                .getStatusCode().value()).isEqualTo(200);
        assertThat(web.getForObject("/api/candidatures", JsonNode.class)).hasSize(2);
    }
}
